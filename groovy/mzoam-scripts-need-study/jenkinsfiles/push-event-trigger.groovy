@Library('mzoam-library@v1.25') _

String getJobInfoXml(String jobUrl){
    sh "wget ${jobUrl}/api/xml"
    String jobInfoXml = readFile "xml"
    return jobInfoXml
}

Integer findLastExistingBuildNumber(){
    String jobInfoText = getJobInfoXml(env.JOB_URL)
    def jobInfoXml = new XmlSlurper().parseText(jobInfoText)
    return jobInfoXml.firstBuild.number.text().toInteger()
}

Boolean copyArtifactsFromBuild(String projectNameToCopyFrom,
                               String buildNumberValue,
                               String artifactsToCopy,
                               String targetDirectory=".",
                               Boolean isDirectoriesFlattened=true){
    try{
        step([$class: 'CopyArtifact',
              filter: artifactsToCopy,
              flatten: isDirectoriesFlattened,
              projectName: projectNameToCopyFrom,
              selector: [$class: 'SpecificBuildSelector', buildNumber: buildNumberValue],
              target: targetDirectory])
        return true
    } catch(Exception | Error exception){
        echo "Function copyArtifactsFromBuild failed, projectNameToCopyFrom=${projectNameToCopyFrom}, buildNumberValue=${buildNumberValue}, artifactsToCopy=${artifactsToCopy}, targetDirectory=${targetDirectory}, isDirectoriesFlattened=${isDirectoriesFlattened}, exception=${exception}."
        return false
    }
}

Boolean getCommitIdentifiersFileFromPreviousBuildsArtifact(){
    Boolean isCommitIdentifiersFileFound = false
    if(jenkinsBuildStep.copyArtifactsFromLastCompletedBuild(env.JOB_NAME, 'hashids.txt')){
        echo "Artifacts found from last completed build."
        isCommitIdentifiersFileFound = true
    } else {
        Integer currentBuildNumber = env.BUILD_NUMBER.toInteger()
        Integer previousBuildNumber = currentBuildNumber - 1
        echo "Last completed build was not found, try to copy artifacts from previous build #${previousBuildNumber} (current build number is ${currentBuildNumber})."
        Integer lastExistingBuildNumber = findLastExistingBuildNumber()
        while (previousBuildNumber >= lastExistingBuildNumber) {
            if(copyArtifactsFromBuild(env.JOB_NAME, previousBuildNumber.toString(), 'hashids.txt')){
                echo "Artifacts found from build number ${previousBuildNumber}."
                isCommitIdentifiersFileFound = true
                break
            } else {
                echo "Artifacts not found from previous build number ${previousBuildNumber}."
            }
            previousBuildNumber = previousBuildNumber - 1
        }
    }
    return isCommitIdentifiersFileFound
}

String getModuleBranchCommitIdentifierAccordingToGitEnvParameters(String moduleName, String branchName){
    String commitIdentifier = ''
    if(env.gitlabSourceRepoName.equals(moduleName)){
        echo "Using push event commit identifier for ${moduleName} module."
        commitIdentifier = env.gitlabMergeRequestLastCommit
    } else {
        echo "Using latest commit identifier for ${moduleName} module in branch ${branchName}."
        commitIdentifier = gitUtil.getModuleBranchLastCommitIdentifier(moduleName, branchName)
    }
    return commitIdentifier
}

def buildPushEventPipelineJob(String jobName,
                              Map oamModules,
                              String gitlabSourceRepoURL,
                              String gitlabSourceBranch,
                              String gitlabTargetBranch,
                              String gitlabSourceRepoName){
    build job: jobName,
          parameters: [string(name:'RACOAM_HASHID', value: oamModules.racoam.hash),
                       string(name:'NODEOAM_HASHID', value: oamModules.nodeoam.hash),
                       string(name:'ALUMAG_HASHID', value: oamModules.alumag.hash),
                       string(name:'SITEOAM_HASHID', value: oamModules.siteoam.hash),
                       string(name:'PDLVALIDATOR_HASHID', value: oamModules['pdl-validator'].hash),
                       string(name:'OAMAGENTJS_HASHID', value: oamModules.oamagentjs.hash),
                       string(name:'ENV_HASHID', value: oamModules.env.hash),
                       string(name:'MIGRATIONRULE_HASHID', value: oamModules['migration-rule'].hash),
                       string(name:'NODEJS_HASHID', value: oamModules['node-js'].hash),
                       string(name:'gitlabSourceRepoURL', value: gitlabSourceRepoURL),
                       string(name:'gitlabSourceBranch', value: gitlabSourceBranch),
                       string(name:'gitlabTargetBranch', value: gitlabTargetBranch),
                       string(name:'gitlabSourceRepoName', value: gitlabSourceRepoName)],
                       wait: false
}

String getPushEventPipelineJobName(triggeredByMzoamScriptsMergeRequest){
    String jobName = 'push-event-pipeline'
    if(triggeredByMzoamScriptsMergeRequest){
        jobName = 'push-event-pipeline-stub'
    }
    return jobName
}

def triggerPushEventPipeline(Boolean triggeredByMzoamScriptsMergeRequest,
                             oamModules,
                             String gitlabSourceRepoURL,
                             String gitlabSourceBranch,
                             String gitlabTargetBranch,
                             String gitlabSourceRepoName){
    String pushEventPipelineJobName = getPushEventPipelineJobName(triggeredByMzoamScriptsMergeRequest)
    buildPushEventPipelineJob(pushEventPipelineJobName,
                              oamModules,
                              gitlabSourceRepoURL,
                              gitlabSourceBranch,
                              gitlabTargetBranch,
                              gitlabSourceRepoName)
}

String getPreviousTriggeredCommitIdentifier(String moduleName){
    return propertyUtil.readPropertyFromFile('hashids.txt', "${moduleName.replaceAll('-','')}HashId")
}

Boolean isCommitIdentifierAncestor(String moduleName,
                                   String currentCommitIdentifier,
                                   String previousCommitIdentifier){
    Boolean isCommitIdentifierAncestor = false
    echo "Check if current commit identifier ($currentCommitIdentifier) is ancestor of previous triggered commit identifier ($previousCommitIdentifier)."
    dir(moduleName){
        checkoutModule(moduleName, currentCommitIdentifier)
        String command = "git merge-base --is-ancestor $currentCommitIdentifier $previousCommitIdentifier"
        Integer returnStatus = sh returnStatus: true, script: command
        if(returnStatus==0){
            echo "Current commit identifier is ancestor of previous triggered commit identifier."
            isCommitIdentifierAncestor = true
        } else {
            echo "Current commit identifier is not ancestor of previous triggered commit identifier."
        }
    }
    return isCommitIdentifierAncestor
}

def checkoutModule(String moduleName, String currentCommitIdentifier) {
    if(moduleName.equals('mzoam-scripts')){
        jenkinsUtil.retryWithDelay(3, 10) {
            // If the merge request has been created from a fork, then jenkinsBuildStep.checkoutGitBranch
            // fails to check it out. Also it is better to use checkout scm as it does merge.
            checkout scm
        }
    } else {
        jenkinsBuildStep.checkoutGitBranch(moduleName, '', '', currentCommitIdentifier)
    }
}

String getMergeRequestIdsFromLog(String moduleName,
                                 String currentCommitIdentifier,
                                 String previousCommitIdentifier = ''){
    String mergeRequests = ""
    dir(moduleName){
        if (!fileExists(".git")) {
            checkoutModule(moduleName, currentCommitIdentifier)
        }
        String commitRange = previousCommitIdentifier ? "${previousCommitIdentifier}..${currentCommitIdentifier}" : ""
        mergeRequests = sh (
            script: "git log --merges ${commitRange} --pretty=format:'%b' --reverse |grep 'See merge request' | cut -d' ' -f4",
            returnStdout: true
            )
    }
    return mergeRequests
}

def addMergeRequestInformationToBuildDescription(String previousTriggeredCommitIdentifier = '') {
    if (env.gitlabActionType && env.gitlabActionType.equals("PUSH")) {
        String commitRef = "<a href=\"${env.gitlabSourceRepoHomepage}/commit/${env.gitlabMergeRequestLastCommit}\">" +
                           "Last commit ${env.gitlabMergeRequestLastCommit.substring(0,8)}</a>"
        String mergeRequests = getMergeRequestIdsFromLog(env.gitlabSourceRepoName,
                                                         env.gitlabMergeRequestLastCommit,
                                                         previousTriggeredCommitIdentifier)
        currentBuild.description = "$currentBuild.description - $env.gitlabSourceRepoName $mergeRequests ($commitRef) => $env.gitlabTargetBranch"
    }
}

def coopResources

timestamps{
    Boolean triggeredByMzoamScriptsMergeRequest = params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST

    try {
         jenkinsUtil.tryCatchClosure {
         /* @TODO: Implement getOamModules function to be used also in build-oam-package.groovy module. */
            def oamModules = [
                'racoam':        ['hash': ''],
                'nodeoam':       ['hash': ''],
                'alumag':        ['hash': ''],
                'siteoam':       ['hash': ''],
                'pdl-validator': ['hash': ''],
                'oamagentjs':    ['hash': ''],
                'node-js':       ['hash': ''],
                'migration-rule': ['hash': ''],
                'env':           ['hash': '']
            ]

            if(triggeredByMzoamScriptsMergeRequest){
                oamModules << ['mzoam-scripts': ['hash': '']]
            }
            stage ('Init'){
                if(triggeredByMzoamScriptsMergeRequest){
                    updateGitlabCommitStatus name: 'push-event-trigger', state: 'running'
                }
                currentBuild.result = 'SUCCESS'
                if(params.TRIGGER_WITH_LATEST_MODULE_REVISION.equals('NOT_CHOSEN') &&
                  !params.TRIGGER_WITH_TARGET_BRANCH_LATEST_MODULES_REVISION){
                    // TODO: Branch parameter should come from Jenkins job configuration
                    if(!env.gitlabTargetBranch.equals(params.TARGET_BRANCH)){
                        currentBuild.result = 'FAILURE'
                        error "FAILURE: Only push event to ${params.TARGET_BRANCH} branch is allowed. Push triggered to gitlabTargetBranch=${env.gitlabTargetBranch}"
                    }
                }
                node(selectJenkinsSlaveNode()){
                    deleteDir()
                    jenkinsUtil.retryWithDelay(3, 10) {
                        checkout scm
                    }
                    coopResources = load 'jenkinsfiles/coop.groovy'
                    coopResources.stashCoopScripts()
                    sh 'env'
                    echo env.JOB_NAME
                    if(params.TRIGGER_WITH_TARGET_BRANCH_LATEST_MODULES_REVISION){
                        echo "Job triggered using target branch ($params.TARGET_BRANCH) latest modules revision."
                        for(def module in jenkinsUtil.mapToList(oamModules)){
                            module.value.hash = gitUtil.getModuleBranchLastCommitIdentifier(module.key, params.TARGET_BRANCH)
                            propertyUtil.setPropertyToFile('hashids.txt', "${module.key.replaceAll('-','')}HashId", module.value.hash)
                        }
                        /* As this build is triggered manually and not by gitlab push event,
                        * env module chosen here to simulate push event to module. */
                        env.gitlabSourceRepoURL = 'git@gitlabe1.ext.net.nokia.com:mzoam/env.git'
                        env.gitlabSourceRepoName = 'env'
                        // TODO: Check source branch parameter
                        env.gitlabSourceBranch = params.TARGET_BRANCH
                        env.gitlabTargetBranch = params.TARGET_BRANCH
                        currentBuild.description = "Latest modules revision => $env.gitlabTargetBranch"
                    }
                    else if(!params.TRIGGER_WITH_LATEST_MODULE_REVISION.equals('NOT_CHOSEN')){
                        echo "Job triggered using latest module ${params.TRIGGER_WITH_LATEST_MODULE_REVISION} revision."
                        getCommitIdentifiersFileFromPreviousBuildsArtifact()
                        String moduleCommitIdentifier = gitUtil.getModuleBranchLastCommitIdentifier(params.TRIGGER_WITH_LATEST_MODULE_REVISION.toLowerCase(), params.TARGET_BRANCH)
                        propertyUtil.setPropertyToFile('hashids.txt', params.TRIGGER_WITH_LATEST_MODULE_REVISION.toLowerCase().replaceAll("-","")+'HashId', moduleCommitIdentifier)
                        for(def module in jenkinsUtil.mapToList(oamModules)){
                            module.value.hash = propertyUtil.readPropertyFromFile('hashids.txt', "${module.key.replaceAll('-','')}HashId")
                        }
                        env.gitlabSourceRepoURL = "git@gitlabe1.ext.net.nokia.com:mzoam/${params.TRIGGER_WITH_LATEST_MODULE_REVISION.toLowerCase()}.git"
                        // TODO: Check source branch parameter
                        env.gitlabSourceBranch = params.TARGET_BRANCH
                        env.gitlabTargetBranch = params.TARGET_BRANCH
                        env.gitlabSourceRepoName = params.TRIGGER_WITH_LATEST_MODULE_REVISION.toLowerCase()
                        currentBuild.description = "Latest $env.gitlabSourceRepoName $moduleCommitIdentifier => $env.gitlabTargetBranch"
                    }
                    else if(getCommitIdentifiersFileFromPreviousBuildsArtifact()){
                        echo "Artifacts found from previous build!"
                        echo "Push event triggered by $env.gitlabSourceRepoName from branch $env.gitlabBranch, commit identifier $env.gitlabMergeRequestLastCommit."
                        String previousTriggeredCommitIdentifier = getPreviousTriggeredCommitIdentifier(env.gitlabSourceRepoName)
                        if(!isCommitIdentifierAncestor(env.gitlabSourceRepoName,
                                                       env.gitlabMergeRequestLastCommit,
                                                       previousTriggeredCommitIdentifier)){
                            addMergeRequestInformationToBuildDescription(previousTriggeredCommitIdentifier)
                            for(def module in jenkinsUtil.mapToList(oamModules)){
                                if(env.gitlabSourceRepoName.equals(module.key)){
                                    propertyUtil.setPropertyToFile('hashids.txt', "${module.key.replaceAll('-','')}HashId", env.gitlabMergeRequestLastCommit)
                                }
                                module.value.hash = getPreviousTriggeredCommitIdentifier(module.key)
                            }
                        } else {
                            currentBuild.result = 'ABORTED'
                            currentBuild.description = "$currentBuild.description - Build aborted due to $env.gitlabSourceRepoName triggered commit identifier ($env.gitlabMergeRequestLastCommit) is ancestor of previous triggered commit identifier ($previousTriggeredCommitIdentifier)."
                            error "Build triggered commit identifier is ancestor commit identifier. This build is aborted."
                        }
                    } else {
                        addMergeRequestInformationToBuildDescription()
                        echo "Artifacts not found from previous build, next find ${params.TARGET_BRANCH} branch latest commit identifier!"
                        for(def module in jenkinsUtil.mapToList(oamModules)){
                            module.value.hash = getModuleBranchCommitIdentifierAccordingToGitEnvParameters(module.key, params.TARGET_BRANCH)
                            propertyUtil.setPropertyToFile('hashids.txt', "${module.key.replaceAll('-','')}HashId", module.value.hash)
                        }
                    }
                    for(def module in jenkinsUtil.mapToList(oamModules)){
                        echo "${module.key}=${module.value.hash}"
                    }
                    archiveArtifacts 'hashids.txt'
                    deleteDir()
                }
            }
            stage ('Send commit data to Coop'){
                node('node-js-docker-reuse'){
                    deleteDir()
                    if(triggeredByMzoamScriptsMergeRequest){
                        coopResources.postCommitDataToCoop('http://testcoop.china.nsn-net.net:3000', env.gitlabSourceRepoName, env.gitlabSourceRepoUrl, env.gitlabSourceBranch)
                    } else {
                        coopResources.postCommitDataToCoop('http://coop.int.net.nokia.com:3001', env.gitlabSourceRepoName, env.gitlabSourceRepoUrl, env.gitlabSourceBranch)
                    }
                }
            }
            stage ('Trigger push event pipeline'){
                triggerPushEventPipeline(triggeredByMzoamScriptsMergeRequest,
                                         oamModules,
                                         env.gitlabSourceRepoURL,
                                         env.gitlabSourceBranch,
                                         env.gitlabTargetBranch,
                                         env.gitlabSourceRepoName)
            }
        }
    } finally {
        if(triggeredByMzoamScriptsMergeRequest){
            updateGitlabCommitStatus name: 'push-event-trigger', state: currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
        }
    }
}
