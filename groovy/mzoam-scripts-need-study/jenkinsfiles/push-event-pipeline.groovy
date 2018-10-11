@Library('mzoam-library@v1.25') _

import groovy.xml.*
import groovy.json.*

// TODO: Move this into workflow libs?
@NonCPS
Boolean equalElementsInTwoLists(List list1, List list2){
    if(list1.size() != list2.size()){
        return false
    }
    List sortedList1 = list1.sort()
    List sortedList2 = list2.sort()
    return sortedList1.equals(sortedList2)
}

@NonCPS
def validateBaselineComponentsAndFailBuildIfNotValid(List expectedBaselineComponents, List currentBaselineComponents, String eclUrl){
    echo "Components we looked for in the ECL: ${expectedBaselineComponents.join(',')}"
    echo "Components we found from the ECL: ${currentBaselineComponents.join(',')}"

    // Fail the build if not all of the components in the baselineComponents list
    // were found from the ECL.
    if(!equalElementsInTwoLists(expectedBaselineComponents, currentBaselineComponents)){
        echo "Not all of the required baselinecomponents were found from the ECL: ${eclUrl}"
        error "Not all of the required baselinecomponents were found from the ECL: ${eclUrl}"
    }
}

def publishCiBuildResultsToCoop(String buildResult, String tag, String currentBuildStartTime, String eclUrl,
                                String providerEmail, String coopUrl, Map oamModules, coopResources) {
    String releasenoteUrl = "${params.RELEASENOTE_SVN_URL}${params.RELEASENOTE_XML_FILE_NAME}"
    String fileName = "build_components.json"

    Map buildComponentData = [:]
    for (def module in jenkinsUtil.mapToList(oamModules)) {
        buildComponentData[module.key] = module.value.hash
    }

    Map coopCiBuildData = [
            "result" : buildResult,
            "buildId" : tag,
            "buildUrl" : env.BUILD_URL,
            "releasenoteUrl" : releasenoteUrl,
            "eclUrl" : eclUrl,
            "buildComponentData" : buildComponentData,
            "buildComponentFileName" : fileName,
            "buildStartTime" : currentBuildStartTime,
            "buildEndTime" : jenkinsUtil.getCurrentTimestampInSeconds(),
            "providerEmail": providerEmail,
            "coopUrl" : coopUrl,
            "targetBranch" : params.TARGET_BRANCH]

    coopResources.postCiBuildDataToCoop(coopCiBuildData)
}

Map initCoopTestDataMap(build, String testType, String testEndTime, String coopUrl) {
    Map coopTestData = ["testType" : testType,
                       "testEndTime" : testEndTime,
                       "testStartTime" : build.getStartTimeInMillis().toString()[0..-4],
                       "coopUrl" : coopUrl,
                       "testUrl" : build.getAbsoluteUrl(),
                       "buildResult" : build.getResult()]
    return coopTestData
}

// Function Updates the new releasenote to the svn repository
def publishReleaseNoteToSvn(String releaseNoteStashName, String releaseNoteSvnUrl, Boolean isTriggeredByMergeRequest){
    dir ('publish-release-note-to-svn-workdir') {
        svnUtil.checkoutSvnRepository(releaseNoteSvnUrl)
        sh "svn upgrade"
        withCredentials([[$class: 'UsernamePasswordMultiBinding', credentialsId: 'mzoam_ci_svn',
        usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD']]) {
            sh "svn update --trust-server-cert --non-interactive --username $USERNAME --password $PASSWORD"
        }
        sh "svn delete * || echo No files found"
        unstash releaseNoteStashName
        sh "svn add *"
        if (isTriggeredByMergeRequest) {
            echo "Triggered by mzoam-scripts merge request. Skipping svn commit. Local changes"
            sh 'svn diff'
        } else {
            withCredentials([[$class: 'UsernamePasswordMultiBinding', credentialsId: 'mzoam_ci_svn',
            usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD']]) {
                sh "svn commit -m 'New MZOAM releasenote' --trust-server-cert --non-interactive --username $USERNAME --password $PASSWORD"
            }
        }
        deleteDir()
    }
}

// Basic utility function to clone a git repo using Jenkins credentials.
def cloneGitRepo(repoUrl, credentials, branch){
    jenkinsUtil.retryWithDelay(3, 30){
        git url: repoUrl,
        credentialsId: credentials,
        branch: branch
    }
}

def unstashBuildBinaries(Map oamModules, def buildResources) {
    dir('C_Application/SC_MZ/FSMr4') {
        for (def module in jenkinsUtil.mapToList(oamModules)) {
            if ( 'fsm4' in buildResources.getModuleTargets(module.key)) {
                unstash "${module.key}-fsm4"
            }
        }
    }
    dir('C_Application/SC_MZ/FSMr3') {
        for (def module in jenkinsUtil.mapToList(oamModules)) {
            if ( 'fsm3' in buildResources.getModuleTargets(module.key)) {
                unstash "${module.key}-fsm3"
            }
        }
    }
    dir('C_Application/SC_MZ/VM') {
        for (def module in jenkinsUtil.mapToList(oamModules)) {
            if ( 'rcp' in buildResources.getModuleTargets(module.key)) {
                unstash "${module.key}-rcp"
            }
        }
    }
}

def publishNewBuild(Map oamModules, def buildResources, String releaseNoteStashName, String repoUrl, String targetBranch, String tag, Map mrOpts){
    dir('build-publish-workdir'){
        String credentials = gitlabBaseRepo.getCredentials('mzoam')
        cloneGitRepo(repoUrl, credentials, targetBranch)
        sh "git lfs install"
        sh "git rm -r --ignore-unmatch C_Application/SC_MZ/* doc"
        if(!mrOpts['runBuildAllOamPackages']){
            echo "Binaries are not build skipping unstashing binaries..."
        }
        else{
            unstashBuildBinaries(oamModules, buildResources)
            sh "git add *.tgz"
        }
        String docDirectory = "C_Application/SC_MZ/Doc/"
        dir (docDirectory) {
            unstash releaseNoteStashName
        }

        // TODO: Remove this when the new C_Application/SC_MZ/Doc directory is in use and updated.
        dir("doc/") {
            unstash releaseNoteStashName
        }
        sh "git add $docDirectory doc/"
        sh "git commit -m 'Release number $tag' -m 'Job that created this build: $BUILD_URL'"
        if(mrOpts['triggeredByMergeRequest']){
            echo "Triggered by mzoam-scripts merge request. Skipping pushing binaries of $targetBranch to origin. Locally committed changes:"
            sh "git show"
        }
        else{
            jenkinsUtil.retryWithDelay(3, 30){
                sh "git push origin $targetBranch"
            }
        }
        tagNewVersion(tag, mrOpts['triggeredByMergeRequest'])
        deleteDir()
    }
}

// This tags the new releaseNote with the new version tag.
def tagNewVersion(String tag, Boolean isTriggeredByMergeRequest){
    hashCode = sh (
        script: "git rev-parse HEAD",
        returnStdout: true
    ).trim()

    sh "git tag -a $tag $hashCode -m 'Release number: $tag'"

    if (isTriggeredByMergeRequest) {
        echo "Triggered by mzoam-scripts merge request. Skipping pushing $tag to origin."
    } else {
        sh "git push origin $tag"
    }
}

// This function clones the git repo that has the previous releasenote in it
// and parses the last release tag from the file and returns it.
Integer getLastVersionNumber(String releasenoteXmlFileName, String repoUrl, String targetBranch){
    cloneGitRepo(repoUrl, 'ca-5gci', targetBranch)
    String oldReleaseNote = readFile "doc/${releasenoteXmlFileName}"
    String lastVersion = jenkinsUtil.getXmlElementText(oldReleaseNote, 'name')

    // The name is in format CBTS18_MZOAM_00001 so we split the string to get the releaseNumber.
    Integer versionNumber = lastVersion.tokenize("_")[-1].toInteger()
    return versionNumber
}

@NonCPS
def addModuleProntoDataToReleaseNote(nodes, String moduleName, Map prontoData) {
    def correctedFaults = nodes.find { it -> it.name() == 'correctedFaults' }
    def revertedCorrectedFaults = nodes.find { it -> it.name() == 'revertedCorrectedFaults' }

    if (prontoData.fixedProntos || prontoData.partialProntos) {
        def correctedModule = new groovy.util.Node(correctedFaults, 'module', [name:moduleName])
        for (fixedPronto in prontoData.fixedProntos) {
            def fault = new groovy.util.Node(correctedModule, 'fault', [id:fixedPronto.prontoId],
                                fixedPronto.prontoTitle)
        }
    }
    if (prontoData.revertedProntos) {
        def revertedModule = new groovy.util.Node(revertedCorrectedFaults, 'module', [name:moduleName])
        for (revertedPronto in prontoData.revertedProntos) {
            def fault = new groovy.util.Node(revertedModule, 'fault', [id:revertedPronto.prontoId],
                                revertedPronto.prontoTitle)
        }
    }

}

@NonCPS
def addModuleInfoToReleaseNote(nodes, Map oamModules) {
    def download = nodes.find { it -> it.name() == 'download' }
    // Create all download component nodes
    for (def module in jenkinsUtil.mapToList(oamModules)) {
        def localModule = module.key
        if (localModule.equals('node-js')) {
            localModule = 'nodejs' // TODO: check if CBTS CB could change their scripts to use node-js
        }
        def downloadItem = new groovy.util.Node(download, 'downloadItem', [name:localModule, storage:'git'],
                                "git@gitlabe1.ext.net.nokia.com:mzoam/${module.key}.git $module.value.hash")
        if (module.value.prontoData) {
            addModuleProntoDataToReleaseNote(nodes, localModule, module.value.prontoData)
        }
    }
}

@NonCPS
def addBaselineInfoToReleaseNote(nodes, Map eclProps, String eclUrl) {
    def baselines = nodes.find { it -> it.name() == 'baselines'}
    List eclKeys = eclProps.keySet() as String[]

    // This specifies the baseline components that we care about in our build.
    List baselineComponents = ["RCP", "PS_REL", "NIDD_CBTS", "FDD_BASELINE"]

    // We add all the components that we find from ECL to this list. Then we check that we found all the
    // components specified in baselineComponents list.
    List checkupList = []
    eclKeys.each { String eclKey ->
        String keyWithoutPrefix = eclKey.replace("ECL_", "")
        if(baselineComponents.any {it -> it == keyWithoutPrefix }){
            def baselineItem = new groovy.util.Node(baselines, 'baseline', [name:keyWithoutPrefix], eclProps[eclKey].trim())
            checkupList.add(keyWithoutPrefix)
        }
    }

    // Throws error if lists don't match otherwise does nothing.
    validateBaselineComponentsAndFailBuildIfNotValid(baselineComponents, checkupList, eclUrl)
}

@NonCPS
String createNewReleaseNoteXml(String packageName, Map eclProps, String eclUrl, Integer lastVersionNumber, Integer currentVersionNumber, Map oamModules, String targetBranch){
    String releaseNoteXmlTemplate = """
    <releasenote xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" version="11" xsi:noNamespaceSchemaLocation="http://lteomci.inside.nsn.com:8080/userContent/releasenote_v11.xsd">
      <name></name>
      <system>MZOAM_SW</system>
      <releaseDate></releaseDate>
      <releaseTime></releaseTime>
      <authorEmail>I_EXT_CBTS_MZOAM_CI@internal.nsn.com</authorEmail>
      <basedOn></basedOn>
      <repositoryUrl>git@gitlabe1.ext.net.nokia.com:mzoam/mzoam.git</repositoryUrl>
      <repositoryBranch></repositoryBranch>
      <repositoryRevision>xxxxxxxx</repositoryRevision>
      <repositoryType>GIT</repositoryType>
      <correctedFaults></correctedFaults>
      <revertedCorrectedFaults></revertedCorrectedFaults>
      <features></features>
      <baselines></baselines>
      <notes></notes>
      <changenotes></changenotes>
      <download></download>
      <externals></externals>
    </releasenote>
    """
    def xml = new XmlSlurper().parseText(releaseNoteXmlTemplate)
    lastVersion = lastVersionNumber.toString().padLeft(8, '0')
    currentVersion = currentVersionNumber.toString().padLeft(8, '0')
    xml.basedOn = "${packageName}_${lastVersion}"
    xml.name = "${packageName}_${currentVersion}"
    Date date = new Date()
    xml.releaseDate = date.format("dd.MM.yyyy")
    xml.releaseTime = date.format("HH:mm:ss")
    xml.repositoryBranch = targetBranch
    xml.repositoryRevision = "XXXXX"
    def writer = new StringWriter()
    def outputBuilder = new groovy.xml.StreamingMarkupBuilder().bind { out << xml }
    writer << outputBuilder
    String resultXml = groovy.xml.XmlUtil.serialize(writer.toString())

    // Use XmlParser for adding new nodes since couldnt find a way to do it easily with Slurper.
    def releaseNoteXml  = new XmlParser().parseText(resultXml)
    def nodes = releaseNoteXml.children()

    addModuleInfoToReleaseNote(nodes, oamModules)

    addBaselineInfoToReleaseNote(nodes, eclProps, eclUrl)

    String releaseNoteAsText = XmlUtil.serialize(releaseNoteXml)
    return releaseNoteAsText
}

def createReleaseNoteFilesStash(String stashName, Map oamModules, String releaseNoteXmlFileName, String releaseNoteText, Boolean areOamModulesBuilt) {
    dir('release-note-file-workdir') {
        if (areOamModulesBuilt) {
            String releaseNoteTgzName = 'release_note_files.tgz'
            // There are no release note file stashes if moduels are not built
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                if (module.value.collectReleaseNoteFiles) {
                    unstash "$module.key-release-note-files"
                    sh 'ls -la'
                    if (fileExists(releaseNoteTgzName)) {
                        sh "tar xzvf $releaseNoteTgzName && rm $releaseNoteTgzName"
                    }
                }
            }
        }
        writeFile file: releaseNoteXmlFileName, text: releaseNoteText
        stash includes: "**", name: stashName
        archiveArtifacts artifacts: releaseNoteXmlFileName
        deleteDir()
    }
}


def updateBuildDescriptionModuleAndMR(String tagName, String moduleName, String commitIdentifier){
  String mergeRequest = sh (
    script: "git log --merges ${tagName}..${commitIdentifier} --pretty=format:'%b'|grep -m1 'See merge request' | cut -d' ' -f4",
    returnStdout: true
    )
  currentBuild.description = "$moduleName $mergeRequest - $currentBuild.description"
}

def createMergeRequestCommitsLogJsonFile(String tagName, String moduleName, String commitIdentifier){
    echo "Create merge request commit log file for module ${moduleName}."
    sh "gitlog2json.sh $tagName..$commitIdentifier > ${moduleName}_merge_request_commits_log.json"
    archiveArtifacts artifacts: "${moduleName}_merge_request_commits_log.json"
}

Boolean isModulePromotionNeeded(String tagName, String moduleName, String commitIdentifier){
    Boolean isPromotionNeeded = false

    if (moduleName.equals('mzoam-scripts')) {
        jenkinsUtil.retryWithDelay(3, 10) {
            // If the merge request has been created from a fork, then jenkinsBuildStep.checkoutGitBranch
            // fails to check it out. Also it is better to use checkout scm as it does merge.
            checkout scm
        }
    } else {
        jenkinsBuildStep.checkoutGitBranch(moduleName, null, moduleName, commitIdentifier)
    }
    echo "isModulePromotionNeeded: moduleName=${moduleName}, commitIdentifier=${commitIdentifier}"
    dir(moduleName){
        echo "Check if tag ${tagName} exist for module ${moduleName}."
        if(gitUtil.doesTagExist(tagName)){
            echo "Tag ${tagName} exist, next check if tag exists for commit identifier."
            if(!gitUtil.doesTagExistForCommitIdentifier(tagName, commitIdentifier)){
                echo "Tag ${tagName} does not exists for commit identifier, promotion is needed."
                isPromotionNeeded = true
            } else {
                echo "Tag ${tagName} exists for commit identifier, promotion is not needed."
            }
        } else {
            echo "Tag ${tagName} does not exist, promotion is needed."
            isPromotionNeeded = true
        }
    }
    return isPromotionNeeded
}

def setTagToModuleCommitIdentifier(String tagName, String moduleName, String commitIdentifier){
    echo "setTagToModuleCommitIdentifier: tagName=${tagName}, moduleName=${moduleName}, commitIdentifier=${commitIdentifier}"
    sh """
    git config --global user.email "docker@nowhere.com"
    git config --global user.name "Mr Docker"
    """
    dir(moduleName){
        echo "Tag ${tagName} does not exists for commit identifier, next delete and create add tag."
        gitUtil.deleteTagFromLocalAndRemoteRepository(tagName)
        gitUtil.createAnnotedTagAndPushToRemoteRepository(tagName, "Module ${moduleName} commit promoted, id ${commitIdentifier}.")
        sh 'git tag'
    }
}

Boolean handleModulePromotion(String tagName, String moduleName, String commitIdentifier){
    Boolean isModulePromoted = false

    if(isModulePromotionNeeded(tagName, moduleName, commitIdentifier)){
        dir(moduleName){
            createMergeRequestCommitsLogJsonFile(tagName, moduleName, commitIdentifier)
            updateBuildDescriptionModuleAndMR(tagName, moduleName, commitIdentifier)
            setTagToModuleCommitIdentifier(tagName, moduleName, commitIdentifier)
            isModulePromoted = true
        }
    }
    return isModulePromoted
}

List getProntosFromMatch(prontos){
    List prontoList = []
    for (group in prontos) {
        echo "group: $group"
        String prontoTitle = ""
        // 5G commit message template does not have pronto title
        if (group.size()>2) {
            prontoTitle=group[2]
        }
        Map pronto = ['prontoId': group[1], 'prontoTitle': prontoTitle]
        echo "Adding $pronto"
        prontoList.add(pronto)
    }
    return prontoList
}

Map getProntoDataFromCommitBody(commitBody) {
    def fixedProntoMatcher = commitBody =~ /(?m)^%PR=?(PR[0-9]+|NA[0-9]+|CAS\-[\-\dA-Z]+)/
    def partialProntoMatcher = commitBody =~ /(?m)^%TBC %PR=?(PR[0-9]+|NA[0-9]+|CAS\-[\-\dA-Z]+)/
    def revertedProntoMatcher = commitBody =~ /(?m)^%BCK %PR=?(PR[0-9]+|NA[0-9]+|CAS\-[\-\dA-Z]+)/
    return ["fixedProntos": getProntosFromMatch(fixedProntoMatcher),
            "partialProntos": getProntosFromMatch(partialProntoMatcher),
            "revertedProntos": getProntosFromMatch(revertedProntoMatcher)]
}

Map getProntoDataFromModule(String moduleName) {
    List fixedProntos = []
    List partialProntos = []
    List revertedProntos = []
    dir(moduleName) {
        def mrCommitJsonData = readJSON file: "${moduleName}_merge_request_commits_log.json"
        for (mr in mrCommitJsonData) {
            Map pronto = getProntoDataFromCommitBody(mr.body)
            fixedProntos += pronto.fixedProntos
            partialProntos += pronto.partialProntos
            revertedProntos += pronto.revertedProntos
        }
    }
    return ["fixedProntos": fixedProntos,
            "partialProntos": partialProntos,
            "revertedProntos": revertedProntos]
}

@NonCPS
Boolean successBuildWithSameParametersExists(String jobName, Map parameters) {
    Boolean buildExists = false
    String folderName = env.JOB_NAME.split('/').first()
    def job = Jenkins.instance.getItemByFullName("${folderName}/${jobName}")
    if (!job) {
        error "Job named ${folderName}/${jobName} does not exist!"
    }
    for (build in job.builds) {
        if (build.isBuilding()) { continue }
        thatEnv=build.getEnvironment()
        Boolean sameParams = true
        for (def param in jenkinsUtil.mapToList(parameters)) {
            if (thatEnv[param.key] != param.value) {
                sameParams = false
                break
            }
        }
        if (sameParams) {
            echo "Found ${jobName} build ${build.getNumber()} with parameters ${parameters} with status ${build.getResult()}"
            if (build.getResult().equals(hudson.model.Result.SUCCESS)) {
                buildExists = true
            }
            break
        }
    }
    return buildExists
}

def buildPushEventUtJob(String moduleName, String commitHashId, coopUrl, coopResources, Map mrOpts){
    if (!successBuildWithSameParametersExists("${moduleName}.push-event-UT", ["COMMIT_HASHID": commitHashId])) {
        def utBuild = build job: "${moduleName}.push-event-UT",
            parameters: [string(name:'gitlabSourceRepoURL', value: "git@gitlabe1.ext.net.nokia.com:mzoam/${moduleName}.git"),
                        string(name:'COMMIT_HASHID', value: commitHashId)],
                        propagate: false

        String utBuildResult = utBuild.getResult()
        if (mrOpts.postCoopData) {
            String utTestEndTime = jenkinsUtil.getCurrentTimestampInSeconds()
            String utTestType = "UT"
            node('node-js-docker-reuse'){
                deleteDir()
                Map utTestData = initCoopTestDataMap(utBuild, utTestType, utTestEndTime, coopUrl)
                coopResources.postTestDataToCoop(utTestData, commitHashId, moduleName)
            }
        }
        // Fail the build manually after sending Ut test data to Coop.
        if(!utBuildResult.equals("SUCCESS")){
            echo "UT failed with status $utBuildResult for $moduleName $commitHashId, check details from ${utBuild.getAbsoluteUrl()}"
            error "UT tests for $moduleName failed"
        }
    } else {
        echo "Skipping UT as successful build with same commit hash id was already found"
    }
}

def buildPushEventSctJob(Map sctJobParameters, coopUrl, coopResources, Map mrOpts) {
    if (!successBuildWithSameParametersExists("push-event-sct", sctJobParameters)) {
        gitlabCommitStatus('SCT') {
            def buildParameters = []
            for (def param in jenkinsUtil.mapToList(sctJobParameters)) {
                buildParameters.add(string(name: param.key, value: param.value))
            }
            def sctBuild = build job: 'push-event-sct',
                parameters: buildParameters,
                propagate: false

            String sctBuildResult = sctBuild.getResult()
             // Post SCT results to all the components that were  involved
            if (mrOpts.postCoopData) {
                String sctTestEndTime = jenkinsUtil.getCurrentTimestampInSeconds()
                String sctTestType = "SW_SCT"
                node('node-js-docker-reuse'){
                    deleteDir()
                    Map sctTestData = initCoopTestDataMap(sctBuild, sctTestType, sctTestEndTime, coopUrl)
                    coopResources.postTestDataToCoop(sctTestData, sctJobParameters["RACOAM_HASHID"], "racoam")
                    coopResources.postTestDataToCoop(sctTestData, sctJobParameters["NODEOAM_HASHID"], "nodeoam")
                    coopResources.postTestDataToCoop(sctTestData, sctJobParameters["SITEOAM_HASHID"], "siteoam")
                    coopResources.postTestDataToCoop(sctTestData, sctJobParameters["OAMAGENTJS_HASHID"], "oamagentjs")
                }
            }

            if(!sctBuildResult.equals("SUCCESS")){
                echo "Endeavour SCT failed with status $sctBuildResult, check details from ${sctBuild.getAbsoluteUrl()}"
                error "Endeavour SCT tests failed!"
            }
        }
    }
}

def buildPushEventHwSctJob(String pushEventHwSctJobName,
                           Boolean useBinaryCache,
                           String buildBranch,
                           String fsmVersion,
                           String rfModuleType,
                           String coopUrl,
                           Boolean ueRequired,
                           Map oamModules,
                           coopResources,
                           Map mrOpts){
    List parameters = [ booleanParam(name: 'USE_BINARY_CACHE', value: useBinaryCache),
                        string(name: 'HW_SCT_BUILD_BRANCH', value: buildBranch),
                        string(name: 'HW_SCT_FSM_VERSION', value: fsmVersion),
                        string(name: 'HW_SCT_RF_MODULE_TYPE', value: rfModuleType),
                        booleanParam(name: 'HW_SCT_UE_REQUIRED', value: ueRequired),
                        string(name: 'UPSTREAM_JOB_NAME', value: env.JOB_NAME) ]
    for (def module in jenkinsUtil.mapToList(oamModules)) {
        String paramName = "${module.key.replace('-','').toUpperCase()}_HASHID"
        parameters.add(string(name: paramName, value: module.value.hash))
    }
    def hwSctBuild = build job: pushEventHwSctJobName,
                           parameters: parameters,
                           propagate: false

    String hwSctbuildResult = hwSctBuild.getResult()
    if (mrOpts.postCoopData) {
        String hwSctTestEndTime = jenkinsUtil.getCurrentTimestampInSeconds()
        String testType = "HW_SCT_${fsmVersion}"
        Map hwSctTestData = initCoopTestDataMap(hwSctBuild, testType, hwSctTestEndTime, coopUrl)
        node('node-js-docker-reuse'){
            deleteDir()
            // TODO: Add sending env and nodejs hw/sct results too, when these Issues are fixed:
            // https://gitlabe1.ext.net.nokia.com/mzoam/mzoam-scripts/issues/37
            // https://gitlabe1.ext.net.nokia.com/mzoam/mzoam-scripts/issues/40
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                coopResources.postTestDataToCoop(hwSctTestData, module.value['hash'], module.key)
            }
        }
    }
    if(!hwSctbuildResult.equals('SUCCESS')){
        echo "HW SCT failed with status $hwSctbuildResult. HW SCT is executed in buildBranch=$buildBranch, fsmVersion=$fsmVersion, rfModuleType=$rfModuleType and UeRequired:$ueRequired. Check details from ${hwSctBuild.getAbsoluteUrl()}"
        if(!currentBuild.currentResult.equals('ABORTED') && !currentBuild.currentResult.equals('FAILURE')){
            currentBuild.result = hwSctbuildResult
        }
        if(!currentBuild.result.equals('UNSTABLE')){
            error "HW SCT tests failed for buildBranch=$buildBranch, fsmVersion=$fsmVersion, rfModuleType=$rfModuleType and ueRequired=$ueRequired!"
        }
    }
}

String getPushEventHwSctJobName(triggeredByMzoamScriptsMergeRequest){
    String jobName = 'push-event-hw-sct'
    if(triggeredByMzoamScriptsMergeRequest){
        jobName = 'push-event-hw-sct-stub'
    }
    return jobName
}

Map getConfigurationMap(String configuration){
    Map configurationMap = [:]
    String[] configurationItems = configuration.split('_')
    configurationMap.fsmVersion = configurationItems[0].trim()
    configurationMap.rfModuleType = configurationItems[1].trim()
    configurationMap.ueRequired = false
    if(configurationItems.size() == 3 && configurationItems[2].equals('UE')){
        configurationMap.ueRequired = true
    }
    return configurationMap
}

def triggerPushEventHwSct(Boolean useBinaryCache,
                          String configurationSets,
                          String targetBranch,
                          String coopUrl,
                          Map mrOpts,
                          Map oamModules,
                          coopResources){
    String pushEventHwSctJobName = getPushEventHwSctJobName(mrOpts.triggeredByMergeRequest)
    Map hwSctTasks = [:]
    for (String configuration in configurationSets.split(',')){
        String localConfiguration = configuration.trim()
        Map configurationMap = getConfigurationMap(localConfiguration)
        hwSctTasks[localConfiguration] = {
            buildPushEventHwSctJob(pushEventHwSctJobName,
                                   useBinaryCache,
                                   targetBranch,
                                   configurationMap.fsmVersion,
                                   configurationMap.rfModuleType,
                                   coopUrl,
                                   configurationMap.ueRequired,
                                   oamModules,
                                   coopResources,
                                   mrOpts)
        }
    }
    parallel hwSctTasks
}

Map getMergeRequestOptions() {
    Map mrOpts = ['triggeredByMergeRequest': false,
                  'runUt': true,
                  'runEndeavourSct': true,
                  'runBuildAllOamPackages': true,
                  'postCoopData': true]
    if (params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
        // Notify gitlab about pending build
        gitlabBuilds(builds: ['push-event-pipeline']) {
            mrOpts.triggeredByMergeRequest = true
            mrOpts.runUt = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, 'RUN_UT')
            mrOpts.runEndeavourSct = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, 'RUN_ENDEAVOUR_SCT')
            mrOpts.runBuildAllOamPackages = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, 'RUN_BUILD_ALL_OAM_PACKAGES')
            mrOpts.postCoopData = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, 'POST_COOP_DATA')
        }
    }
    echo "Using mrOpts=${mrOpts}"
    return mrOpts
}

String changesIntroducedcurrentBuild () {
    def changeLogSets = currentBuild.changeSets
    String changedLines=""
    for (int i = 0; i < changeLogSets.size(); i++) {
        def entries = changeLogSets[i].items
        for (int j = 0; j < entries.length; j++) {
            def entry = entries[j]
            changedLines += "\n\t- ${entry.commitId} by ${entry.author} on ${new Date(entry.timestamp)}: ${entry.msg}\n\n"
            def files = new ArrayList(entry.affectedFiles)
            for (int k = 0; k < files.size(); k++) {
                def file = files[k]
                changedLines += "\t\t* ${file.editType.name} ${file.path}\n"
            }
        }
    }
    if (!changedLines) {
       changedLines = " - No new changes"
    }
    return changedLines
}

def sendMailToBuildFailureCulprits (String defaultRecipient) {
    def mailReceiver = emailextrecipients([[$class: 'CulpritsRecipientProvider']])
    if (defaultRecipient) {
        mailReceiver += " cc:${defaultRecipient}"
    }
    emailext (
        to: mailReceiver,
        subject: "MZOAM CI: ${env.JOB_NAME} (${env.BUILD_NUMBER}) failed",
        body: "It appears that ${env.BUILD_URL} is failing, could you take a look:\n\n" + changesIntroducedcurrentBuild () + "\n"
    )
}

def handleStopAndFix(Boolean isStopAndFixPeriodActive,
                     String tagName,
                     Map oamModules){
    if (isStopAndFixPeriodActive) {
        String promotedString = "Following modules are promoted:\n"
        node(selectJenkinsSlaveNode()){
            deleteDir()
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                // TODO: Following check is done also in handleModulePromotion, but
                // input needs to be asked before handleModulePromotion tags modules
                // Refactor this.
                if (isModulePromotionNeeded(tagName, module.key, module.value.hash)) {
                    promotedString += "$module.key ($module.value.hash)\n"
                }
            }
        }
        input message: "STOP&FIX is ON.\n${promotedString}\n\nPublish these changed modules?", ok: 'Publish'
    } else {
        echo "STOP&FIX is OFF"
    }
}

def publishLogsToInfluxDb(Map idbCustomData=null, Map idbCustomDataMap=null, String idbCustomPrefix=null) {
    node('node-js-docker-reuse') {
        step([$class: 'InfluxDbPublisher',
            customData: idbCustomData,
            customDataMap: idbCustomDataMap,
            customPrefix: idbCustomPrefix,
            target: 'Grafana-InfluxDB'])
    }
}

def buildResources
def hwSctResources
def coopResources
Map mrOpts
String shortErrorText = ''

timestamps{
    try {
        mrOpts = getMergeRequestOptions()
        Map oamModules = [
            'racoam': [ 'hash': params.RACOAM_HASHID, 'UT': true, 'promoted': false, 'collectReleaseNoteFiles': true],
            'nodeoam': [ 'hash': params.NODEOAM_HASHID, 'UT': true, 'promoted': false, 'collectReleaseNoteFiles': true],
            'alumag': [ 'hash': params.ALUMAG_HASHID, 'UT': false, 'promoted': false, 'collectReleaseNoteFiles': false],
            'siteoam': [ 'hash': params.SITEOAM_HASHID, 'UT': true, 'promoted': false, 'collectReleaseNoteFiles': true],
            'pdl-validator': [ 'hash': params.PDLVALIDATOR_HASHID, 'UT': false, 'promoted': false, 'collectReleaseNoteFiles': false],
            'oamagentjs': [ 'hash': params.OAMAGENTJS_HASHID, 'UT': true, 'promoted': false, 'collectReleaseNoteFiles': true],
            'node-js': [ 'hash': params.NODEJS_HASHID, 'UT': false, 'promoted': false, 'collectReleaseNoteFiles': false],
            'migration-rule': [ 'hash': params.MIGRATIONRULE_HASHID, 'UT': false, 'promoted': false, 'collectReleaseNoteFiles': false],
            'env': [ 'hash': params.ENV_HASHID, 'UT': false, 'promoted': false, 'collectReleaseNoteFiles': false]
        ]

        // coopUrl defines where to send the Coop data and is used by the python coop scripts.
        String coopUrl
        String providerEmail
        String eclUrl

        if (mrOpts['triggeredByMergeRequest']) {
            coopUrl = "http://testcoop.china.nsn-net.net:3000"
            providerEmail = "joonas.maanonen@nokia.com"
        }
        else {
            coopUrl = "http://coop.int.net.nokia.com:3001"
            providerEmail = "I_MBB_HRAN_SW1_SCM_CI_WTF@internal.nsn.com"
        }

        String currentBuildStartTime = jenkinsUtil.getCurrentTimestampInSeconds()
        String pushEventTriggeredModuleName = params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST ? env.gitlabSourceRepoName : params.gitlabSourceRepoName
        stage ('Init'){
            if (mrOpts['triggeredByMergeRequest']) {
                updateGitlabCommitStatus name: 'push-event-pipeline', state: 'running'
                oamModules << ['mzoam-scripts': [ 'hash': env.gitlabMergeRequestLastCommit, 'UT': false, 'promoted': false]]
            }
            echo "Push event triggered by ${params.gitlabSourceRepoName} from branch ${params.gitlabSourceBranch}."
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                echo "${module.key}CommitIdentifier=${module.value['hash']}"
            }
            currentBuild.result = 'SUCCESS'
            node(selectJenkinsSlaveNode()){
                jenkinsUtil.retryWithDelay(3, 10) {
                    checkout scm
                }
                buildResources = load 'jenkinsfiles/build-oam-packages.groovy'
                hwSctResources = load 'jenkinsfiles/hw-sct.groovy'
                coopResources = load 'jenkinsfiles/coop.groovy'
                stash includes: "scripts/*", name: "scripts"
                buildResources.init()
                eclUrl = buildResources.stashEnvFromHashAndReturnEclUrl(oamModules.env.hash)
                echo "ECL URL: $eclUrl"
                buildResources.buildAndStashNodeJsForDocker(params.USE_CACHED_BINARIES, oamModules['node-js'].hash)
                coopResources.stashCoopScripts()

                buildInfoXml = jenkinsUtil.getDataViaRestXmlApi(env.BUILD_URL)
                userName = jenkinsUtil.getXmlElementText(buildInfoXml, "userName")
                if(userName != null){
                    currentBuild.description = "Started by ${userName}"
                }
                else{
                    upstreamProject = jenkinsUtil.getXmlElementText(buildInfoXml, "upstreamProject")
                    upstreamBuildNumber = jenkinsUtil.getXmlElementText(buildInfoXml, "upstreamBuild")
                    if(upstreamProject != null && upstreamBuildNumber != null){
                        currentBuild.description = "Triggered by ${upstreamProject} #${upstreamBuildNumber}"
                    } else if(mrOpts['triggeredByMergeRequest']){
                       /* Triggered by mzoam-scripts merge request. Build description is set by gitlab plugin. */
                    } else {
                        echo "Didn't find upstream build info. Something might be wrong."
                    }
                }
                sh 'env'
            }
            if(!oamModules.containsKey(pushEventTriggeredModuleName)){
                error "FAILURE: Unknown pushEventTriggeredModuleName=${pushEventTriggeredModuleName}"
            }
        }
        stage ('UT / BUILD / SCT'){
            def tasks = [:]
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                if (mrOpts['runUt'] && module.value['UT']) {
                    def localModule = module.key
                    def localHashId = module.value['hash']
                    tasks["${module.key}-push-event-UT"]={
                        if(pushEventTriggeredModuleName.equals(localModule)){
                            gitlabCommitStatus('UT') {
                                buildPushEventUtJob(localModule, localHashId, coopUrl, coopResources, mrOpts)
                            }
                        } else {
                            buildPushEventUtJob(localModule, localHashId, coopUrl, coopResources, mrOpts)

                        }
                    }
                }
            }
            if (mrOpts['runEndeavourSct']) {
                tasks["push-event-SCT"]={
                    buildPushEventSctJob(['TARGET_BRANCH': params.TARGET_BRANCH,
                                          'RACOAM_HASHID': params.RACOAM_HASHID,
                                          'NODEOAM_HASHID': params.NODEOAM_HASHID,
                                          'ALUMAG_HASHID': params.ALUMAG_HASHID,
                                          'SITEOAM_HASHID': params.SITEOAM_HASHID,
                                          'OAMAGENTJS_HASHID': params.OAMAGENTJS_HASHID,
                                          'PDLVALIDATOR_HASHID': params.PDLVALIDATOR_HASHID],
                                          coopUrl, coopResources, mrOpts)
                }
            }
            if (mrOpts['runBuildAllOamPackages']) {
                tasks << buildResources.getBuildAllOamPackageTasks(params.USE_CACHED_BINARIES, oamModules, oamModules.env.hash, oamModules['node-js'].hash)
            }
            parallel tasks
        }
        stage ('HW SCT') {
            if(params.IS_HW_SCT_PHASE_EXECUTED){
                triggerPushEventHwSct(params.USE_CACHED_BINARIES,
                                      params.HW_SCT_CONFIGURATION_SETS,
                                      params.TARGET_BRANCH,
                                      coopUrl,
                                      mrOpts,
                                      oamModules,
                                      coopResources)
            }
        }
        Boolean published = false
        String tag = ''
        String lockName = "do_promotion_and_publish_releasenote_for_$params.TARGET_BRANCH"
        if (mrOpts['triggeredByMergeRequest']) {
            /* @TODO: Here could be added also gitlabMergeRequestIid value but 'Lockable Resource'
             * plugin lacks currently (https://issues.jenkins-ci.org/browse/JENKINS-38906)
             * possibility remove global lock names. So dynamical lock names would flood
             * the global lockable resource. */
            lockName += "_merge_request"
        }
        lock(lockName){
            stage('Promotion'){
                if(currentBuild.resultIsBetterOrEqualTo('SUCCESS')){
                    String  tagName = params.PROMOTION_TAG_NAME
                    handleStopAndFix(params.STOP_AND_FIX,
                                    tagName,
                                    oamModules)
                    if(!mrOpts['triggeredByMergeRequest']) {
                        milestone label: 'Promotion'
                    }
                    node(selectJenkinsSlaveNode()){
                        deleteDir()
                        unstash 'scripts'
                        withEnv(["PATH+MZOAMSCRIPTS=$env.WORKSPACE/scripts"]) {
                            for (def module in jenkinsUtil.mapToList(oamModules)) {
                                if (mrOpts['triggeredByMergeRequest'] && !module.key.equals('mzoam-scripts')) {
                                    continue
                                }
                                module.value.promoted = handleModulePromotion(tagName, module.key, module.value.hash)
                                if(module.value.promoted) {
                                    module.value.prontoData = getProntoDataFromModule(module.key)
                                }
                            }
                        }
                        deleteDir()
                    }
                }
            }
            Boolean promotionNeeded = false

            stage('Publish releasenote'){
                if(currentBuild.resultIsBetterOrEqualTo('SUCCESS')){
                    echo "Check if promotion needed to publish releasenote."
                    for (def module in jenkinsUtil.mapToList(oamModules)) {
                        echo "$module.key promoted: $module.value.promoted"
                        if (module.value.promoted) {
                            promotionNeeded = true
                        }
                    }
                    if(promotionNeeded){
                        node(selectJenkinsSlaveNode()){
                            deleteDir()
                            // This git repository contains all the different release notes and tags for them.
                            String storageRepoUrl = gitlabBaseRepo.getBaseRepo('mzoam')
                            // Gets the last version number from the old releasenote, which is in git
                            Integer lastVersionNumber =  getLastVersionNumber(params.RELEASENOTE_XML_FILE_NAME, storageRepoUrl, params.TARGET_BRANCH)
                            Integer currentVersionNumber = lastVersionNumber + 1
                            tag = "${params.MZOAM_PACKAGE_NAME}_${currentVersionNumber.toString().padLeft(8, '0')}"

                            releaseNoteStashName= 'release-note-files'
                            svnUtil.checkoutSvnRepository(eclUrl)
                            Map eclProps = readProperties file: 'ECL'

                            String newReleaseNote = createNewReleaseNoteXml(params.MZOAM_PACKAGE_NAME, eclProps, eclUrl, lastVersionNumber, currentVersionNumber, oamModules, params.TARGET_BRANCH)
                            createReleaseNoteFilesStash(releaseNoteStashName, oamModules, params.RELEASENOTE_XML_FILE_NAME, newReleaseNote, mrOpts['runBuildAllOamPackages'])

                            publishNewBuild(oamModules, buildResources, releaseNoteStashName, storageRepoUrl, params.TARGET_BRANCH, tag, mrOpts)
                            publishReleaseNoteToSvn(releaseNoteStashName, params.RELEASENOTE_SVN_URL, mrOpts['triggeredByMergeRequest'])

                            for (def module in jenkinsUtil.mapToList(oamModules)) {
                                if (module.value['promoted']) {
                                    build job: "${module.key}_promotion_status", wait: false //TODO: need to change nodejs_promotion_status -> node-js_promotion_status
                                    if (mrOpts.postCoopData) {
                                        coopResources.promoteComponentToCoop(module.key, module.value['hash'], coopUrl)
                                    }
                                }
                            }
                            published = true
                            deleteDir()
                        }
                    }
                }
            }
        }
        stage('Publish to Coop'){
            if(published && mrOpts.postCoopData){
                node('node-js-docker-reuse') {
                    deleteDir()
                    String buildResult = "PASS"
                    publishCiBuildResultsToCoop(buildResult, tag, currentBuildStartTime, eclUrl, providerEmail, coopUrl, oamModules, coopResources)
                }
            }
        }
    } catch(Exception | Error exception) {
        if (params.SEND_ERROR_MAIL) {
            sendMailToBuildFailureCulprits (params.MAIL_DEFAULT_RECIPIENTS)
        }
        echo "push-event-pipeline - exception occurred: $exception"
        shortErrorText = "$exception"
        /* Set build result to FAILURE for gitlab commit status as build result is not set to FAILURE automatically when exception thrown. */
        jenkinsUtil.setCurrentBuildResultToFailureIfResultIsNotAborted()
        throw exception
    } finally {
        if (mrOpts['triggeredByMergeRequest']) {
            updateGitlabCommitStatus name: 'push-event-pipeline', state: currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
        }
        publishLogsToInfluxDb(['error_text' : shortErrorText])
    }
}

