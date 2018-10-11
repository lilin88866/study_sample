#!/usr/bin/env groovy
// This file is used by Jenkins to execute tests with the pipeline plugin for merge-requests
// https://github.com/jenkinsci/pipeline-plugin/blob/master/TUTORIAL.md
import hudson.model.Action

import org.jenkinsci.plugins.workflow.support.steps.build.RunWrapper
import hudson.model.Run
import hudson.model.Executor
import org.jenkinsci.plugins.workflow.graph.FlowNode
import org.jenkinsci.plugins.workflow.cps.nodes.StepStartNode
import org.jenkinsci.plugins.workflow.actions.LabelAction
import org.jenkinsci.plugins.workflow.flow.FlowExecution

import java.util.regex.*

import groovy.transform.Field

@Library('mzoam-library@v1.21') _

// Merge request description parameter keyword constants with column for keyword value pairs
@Field final String CBTS_HW_SCT_TARGET_BRANCH    = 'CBTS_HW_SCT_TARGET_BRANCH:'
@Field final String CBTS_HW_SCT_BTS_ID           = 'CBTS_HW_SCT_BTS_ID:'
@Field final String CBTS_HW_SCT_FSM_VERSION      = 'CBTS_HW_SCT_FSM_VERSION:'
@Field final String CBTS_HW_SCT_RF_MODULE_TYPE   = 'CBTS_HW_SCT_RF_MODULE_TYPE:'

// Merge request description parameter keyword constants for boolean values (true if keyword exists)
@Field final String CBTS_HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS = 'CBTS_HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS'
@Field final String CBTS_HW_SCT_UE_REQUIRED      = 'CBTS_HW_SCT_UE_REQUIRED'
@Field final String SKIP_CBTS_HW_SCT             = 'SKIP_CBTS_HW_SCT'
@Field final String CBTS_HW_SCT_COLLECT_SNAPSHOT = 'CBTS_HW_SCT_COLLECT_SNAPSHOT'

def checkoutMr(params) {
    retry (3) {
        checkout changelog: false, poll: false, scm: [
            $class: 'GitSCM',
            branches: [[name: "${params.gitlabSourceRepoName}/${params.gitlabSourceBranch}"]],
            doGenerateSubmoduleConfigurations: false,
            extensions: [
                [$class: 'RelativeTargetDirectory', relativeTargetDir: params.gitlabTargetRepoName],
                [$class: 'PreBuildMerge', options: [mergeRemote: 'origin', mergeTarget: "${params.gitlabTargetBranch}"]]
            ],
            submoduleCfg: [],
            userRemoteConfigs: [
                [credentialsId: "${params.credentialsId}", name: 'origin', url: "${params.gitlabTargetRepoSshUrl}"],
                [credentialsId: "${params.credentialsId}", name: "${params.gitlabSourceRepoName}", url: "${params.gitlabSourceRepoURL}"]
            ]
        ]
    }
}

@NonCPS
def parseDependentMrs() {
    List dependMrs = []
    def matcher = env.gitlabMergeRequestDescription =~ /DEPENDS ([a-zA-Z0-9\.\-\:\/_]+)\/(.*)\/(.*)\/merge_requests\/(\d+)/
    matcher.each { match, url, group, repo, id -> dependMrs << [repo: "${group}/${repo}", id: id, gitApiUrl: "${url}/api/v3", privateToken: gitlabCredentialsMap.getPrivateToken(url), credentialsId: gitlabCredentialsMap.getCredentials(url) ] }
    return dependMrs
}

@NonCPS
def getGitlabMrJson(repo, mrIid, thisGitApiUrl, thisPrivateToken) {
    def mrUrl = new URL("${thisGitApiUrl}/projects/${repo.replaceAll('/', '%2F')}/merge_requests?iid=${mrIid}&private_token=${thisPrivateToken}")
    new groovy.json.JsonSlurper().parse(mrUrl.newReader())[0]
}

@NonCPS
def getGitlabProjectJson(projectId, thisGitApiUrl, thisPrivateToken) {
    def url = new URL("${thisGitApiUrl}/projects/${projectId}?private_token=${thisPrivateToken}")
    new groovy.json.JsonSlurper().parse(url.newReader())
}

@NonCPS
def getGitlabMrLastCommitJson(projectId, mrId, thisGitApiUrl, thisPrivateToken) {
    def url = new URL("${thisGitApiUrl}/projects/${projectId}/merge_requests/${mrId}/commits?private_token=${thisPrivateToken}")
    new groovy.json.JsonSlurper().parse(url.newReader())[0]
}

@NonCPS
def getGitlabCommitStatuses(projectId, commit, thisGitApiUrl, thisPrivateToken) {
    def url = new URL("${thisGitApiUrl}/projects/${projectId}/repository/commits/${commit}/statuses?private_token=${thisPrivateToken}")
    new groovy.json.JsonSlurper().parse(url.newReader())
}

@NonCPS
List getDependentMrs() {
    List dependMrs = parseDependentMrs()
    echo "Got dependencies: ${dependMrs}"
    List dependModules = []
    dependMrs.each { it ->
        echo "Fetching dependent MR ${it.gitApiUrl}/${it.repo}/${it.id}"
        def mrJson = getGitlabMrJson(it.repo, it.id, it.gitApiUrl, it.privateToken)
        if (mrJson) {
            def targetProjectJson = getGitlabProjectJson(mrJson.target_project_id, it.gitApiUrl, it.privateToken)
            def sourceProjectJson = getGitlabProjectJson(mrJson.source_project_id, it.gitApiUrl, it.privateToken)
            def commitsJson = getGitlabMrLastCommitJson(mrJson.target_project_id, mrJson.id, it.gitApiUrl, it.privateToken)
            def statusesJson = getGitlabCommitStatuses(mrJson.source_project_id, commitsJson.id, it.gitApiUrl, it.privateToken)
            echo "statusesJson: ${statusesJson}"
            def mrParams = [
                gitlabTargetRepoName: targetProjectJson.name,
                mrIid: mrJson.iid,
                gitlabTargetBranch: mrJson.target_branch,
                gitlabSourceBranch: mrJson.source_branch,
                gitlabSourceRepoName: sourceProjectJson.name,
                gitlabTargetRepoSshUrl: targetProjectJson.ssh_url_to_repo,
                gitlabSourceRepoURL: sourceProjectJson.ssh_url_to_repo,
                lastCommitId: commitsJson.id,
                sourceProjectId: mrJson.source_project_id,
                credentialsId: it.credentialsId,
                privateToken: it.privateToken,
                gitApiUrl: it.gitApiUrl
            ]
            dependModules << mrParams
        } else {
            error 'Could not find MR ${it.gitApiUrl}/${it.repo}/${it.id}'
        }
    }
    echo "getDependentMrs returning: ${dependModules}"
    return dependModules
}

def isTopLevelModule(thisRepo) {
    def topLevelModules = ['nodeoam', 'siteoam', 'racoam', 'pdl-validator', 'oamagentjs', 'alumag', 'endeavour-tests', 'endeavour-server', 'node-js', 'env', 'SCTEITests', 'migration-rule']

    return thisRepo in topLevelModules
}

Boolean isModuleInMergeRequest(String moduleName, List topLevelModules) {
    for (int i = 0; i < topLevelModules.size(); i++) {
        if (topLevelModules[i].gitlabTargetRepoName.equals(moduleName)) {
            return true
        }
    }
    return false
}

List getTopAndLowLevelModules(String thisRepo, List dependencies) {
    List topLevelModules = []
    List lowLevelModules = []

    if (!params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
        if(isTopLevelModule(thisRepo)) {
            topLevelModules.add(env)
        } else {
            lowLevelModules.add(env)
        }
    }
    for(int i = 0; i < dependencies.size(); i++) {
        if("${dependencies[i].gitlabTargetRepoName}" == 'mzoam-scripts') {
            currentBuild.result = 'ABORTED'
            addGitLabMRComment comment: "mzoam-scripts MR is currently not supported as target dependency, please mark the tested component as dependency in the mzoam-scripts MR itself and remove it from this MR. If tests are known not to pass without changes in mzoam-scripts consider marking this MR SKIP_HW_SCT"
            error 'mzoam-scripts MR is currently not supported as target dependency.'
        }
        // Reorder DEPENDENT MR's so subcomponents get patched to modules that use it
        if(isTopLevelModule(dependencies[i].gitlabTargetRepoName)) {
            topLevelModules.add(dependencies[i])
        } else {
            lowLevelModules.add(dependencies[i])
        }
    }
    return [topLevelModules, lowLevelModules]
}

Map getTopLevelModulesNotInMergeRequests(List topLevelModules, String targetBranch) {
    Map oamModulesNotInMr = [
        'racoam':        ['hash': targetBranch],
        'nodeoam':       ['hash': targetBranch],
        'alumag':        ['hash': targetBranch],
        'siteoam':       ['hash': targetBranch],
        'pdl-validator': ['hash': targetBranch],
        'oamagentjs':    ['hash': targetBranch],
        'node-js':       ['hash': targetBranch],
        'env':           ['hash': targetBranch],
        'migration-rule': ['hash': targetBranch],
        'SCTEITests':    ['hash': targetBranch]
    ]
    for (int i = 0; i < topLevelModules.size(); i++) {
        oamModulesNotInMr.remove(topLevelModules[i].gitlabTargetRepoName)
    }
    return oamModulesNotInMr
}

def buildAndStashNodeJsFromMr(buildResources) {
    echo "Building node.js for docker"
    def directoryName = "node-js-docker"
    unstash 'node-js'
    sh "mv node-js $directoryName"
    buildResources.buildNodeJsBinaryForDocker(directoryName)
    buildResources.stashNodeJsBinaryForDocker(directoryName)
}

Map getMrTopLevelModuleBuildTasks(List topLevelModules, buildResources) {
    Map tasks = [:]
    for (int i = 0; i < topLevelModules.size(); i++) {
        String moduleName = topLevelModules[i].gitlabTargetRepoName
        def targetsToBuild = buildResources.getModuleTargets(moduleName)
        for (target in targetsToBuild) {
            def directoryName = "$moduleName-$target"
            def localTarget = target
            tasks[directoryName] = {
                node(selectJenkinsSlaveNode()){
                    deleteDir()
                    echo "Building topLevelModule $moduleName"
                    buildResources.installNodeJsBinaryToDocker(moduleName)
                    unstash moduleName
                    sh "mv $moduleName $directoryName"
                    buildResources.buildOamModule(moduleName, directoryName, localTarget)
                    dir(directoryName) {
                        stash includes: "*.tgz", excludes: 'release_note_files.tgz', name: directoryName
                    }
                }
            }
        }
    }
    return tasks
}

def buildLowLevelModules(List lowLevelModules) {
    for (int i = 0; i < lowLevelModules.size(); i++) {
        error "Patching lowLevelModule ${lowLevelModules[i].gitlabTargetRepoName} is not yet supported!"
        echo "patching lowLevelModule ${lowLevelModules[i].gitlabTargetRepoName}"
        pipeline = load "${lowLevelModules[i].gitlabTargetRepoName}/SCTEITest.groovy"
        pipeline.patchModule()
    }
}

List getHwSctPostChecks(List topLevelModules) {
    List postChecks = []
    echo "Getting HW SCT post checks for $topLevelModules"
    node('node-js-docker-reuse'){
        for (int i = 0; i < topLevelModules.size(); i++) {
            String moduleName = topLevelModules[i].gitlabTargetRepoName
            unstash moduleName
            dir (moduleName) {
                if (fileExists('hwSctPost.groovy')) {
                    echo "Found hwSctPost.groovy for $moduleName"
                    def hwSctPostResources = load 'hwSctPost.groovy'
                    postChecks << [
                        'module': moduleName,
                        'resource': hwSctPostResources
                    ]
                }
            }
        }
    }
    return postChecks
}

Boolean handleEnvAndNodeJsAndReturnCacheUsage(Boolean useCachedBinaries,
                                              List topLevelModules,
                                              String envHashId,
                                              String nodeJsHashId,
                                              buildResources) {
    node(selectJenkinsSlaveNode()){
        if(!isModuleInMergeRequest('SCTEITests', topLevelModules)) {
            echo "Module not part of MR -> Get it down and stash it"
            getSCTEITestsRobotTestsFromGitlabAndStash()
        }
        if (isModuleInMergeRequest('env', topLevelModules)) {
            // Since env module is part of the merge requests, do not use cached binaries
            // env is already stashed
            useCachedBinaries = false
        } else {
            buildResources.stashEnvFromHash(envHashId)
        }
        if (isModuleInMergeRequest('node-js', topLevelModules)) {
            // Node-js is part of the merge requests. Install it to docker
            buildAndStashNodeJsFromMr(buildResources)
            // Since node-js is part of the MR dependencies, do not use cached binaries
            useCachedBinaries = false
        } else {
            buildResources.buildAndStashNodeJsForDocker(useCachedBinaries, nodeJsHashId)
        }
    }
    return useCachedBinaries
}

def takeNeededSCTEITestsFilesAndStash(String folderName) {

    dir(folderName) {
        sh """#!/bin/bash -e
            ls -l
            mkdir SCTEITests
            cp -R python ./SCTEITests
            cp -R resources ./SCTEITests
            cp -R testCases ./SCTEITests
            echo 'SCTEITests folder content'
            tar cvzf SCTEITests.tgz ./SCTEITests
        """
        stash includes: "*.tgz",
                name: folderName,
                useDefaultExcludes: false

        /* Remove SCTEITests robot test content */
        deleteDir()
    }
}

def getSCTEITestsRobotTestsFromGitlabAndStash() {
    echo" Get SCTEITests Robot test cases from IT Gitlab"

    String moduleName = 'SCTEITests'
    String branch = gitlabBaseRepo.getDefaultBranch(moduleName)

    jenkinsBuildStep.checkoutGitBranch(moduleName, null, moduleName, branch)

    takeNeededSCTEITestsFilesAndStash(moduleName)
}

List buildPackagesAndGetPostChecks(Boolean useCachedBinaries, String thisRepo, String targetBranch, List dependencies, buildResources) {
    def pipeline
    List topLevelModules = []
    List lowLevelModules = []
    List hwSctPostChecks = []
    (topLevelModules, lowLevelModules) = getTopAndLowLevelModules(thisRepo, dependencies)
    Map oamModulesNotInMr = getTopLevelModulesNotInMergeRequests(topLevelModules, targetBranch)
    String nodeJsHashId = targetBranch
    String envHashId = targetBranch

    useCachedBinaries = handleEnvAndNodeJsAndReturnCacheUsage(useCachedBinaries, topLevelModules, envHashId, nodeJsHashId, buildResources)

    /* Build tasks for Oam modules in merge request. */
    Map tasks = getMrTopLevelModuleBuildTasks(topLevelModules, buildResources)
    /* Build tasks for other Oam modules which are not related to merge request. */
    tasks << buildResources.getBuildAllOamPackageTasks(useCachedBinaries, oamModulesNotInMr, envHashId, nodeJsHashId)
    tasks << ['getPostChecks': {hwSctPostChecks = getHwSctPostChecks(topLevelModules)}]
    parallel tasks

    buildLowLevelModules(lowLevelModules)
    return hwSctPostChecks
}

def checkoutMrModuleCodeAndStash(String targetRepoName){
    if (!params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
        dir('mrModuleCode'){
            checkoutMr(env)
            if(targetRepoName.equals('SCTEITests')) {
                takeNeededSCTEITestsFilesAndStash(targetRepoName)
            } else {
                stash includes: "$targetRepoName/**",
                    name: targetRepoName,
                    useDefaultExcludes: false
            }
        }
    }
}

def checkoutMrDependenciesModuleCodeAndStash(dependencies){
    dir('mrDependenciesModuleCode'){
        for (int i = 0; i < dependencies.size(); i++) {
            checkoutMr(dependencies[i])
            if(dependencies[i].gitlabTargetRepoName.equals('SCTEITests')) {
                takeNeededSCTEITestsFilesAndStash(dependencies[i].gitlabTargetRepoName)
            } else {
                stash includes: "${dependencies[i].gitlabTargetRepoName}/**",
                    name: dependencies[i].gitlabTargetRepoName,
                    useDefaultExcludes: false
            }
        }
    }
}

String mapBaltigBranchToItGitlab(String targetBranch){
    /* @TODO: Remove this when all mz oam code is moved to IT gitlab. */
    /* Baltig target branch is be mapped into IT gitlab target branch in following two use cases:
     * -If merge request is triggered from baltig side, supported merge request module and dependencies
     *  modules target branch is either 5G_PoC_OAM_1 or master(in case of racoam and oamagentjs). In this
     *  env module and modules not in dependencies are checked out from IT gitlab module's master branch
     *  so for this reason targetBranch value needs to be mapped to master.
     * -HW-SCT target build environment is selected based on merge request target branch.
     *  If merge request is triggered from baltig side, merge request target branch can
     *  be 5G_PoC_OAM_1 which is mapped to master build environment. */
    if (targetBranch.equals('5G_PoC_OAM_1')) {
        targetBranch = 'master'
    }
    return targetBranch
}

List checkoutAndBuildModulesAndGetHwSctPostChecks(Boolean useCachedBinaries, String targetRepoName, String targetBranch, List dependencies, buildResources) {
    List hwSctPostChecks = []
    stage('Checkout') {
        node('node-js-docker-reuse') {
            deleteDir()
            Map tasks = [:]
            tasks['checkoutMrModuleCodeAndStash'] = {checkoutMrModuleCodeAndStash(targetRepoName)}
            tasks['checkoutMrDependenciesModuleCodeAndStash'] = {checkoutMrDependenciesModuleCodeAndStash(dependencies)}
            parallel tasks
        }
    }
    stage('Build image') {
        hwSctPostChecks = buildPackagesAndGetPostChecks(useCachedBinaries, targetRepoName, targetBranch, dependencies, buildResources)
        buildResources.getVmTgzsStashes()
    }
    return hwSctPostChecks
}

String runTests(Map hwSctEnvParameters, Map resources, List hwSctPostChecks, Boolean collectSnapshot) {

    resources.hwSct.validateRobotParameters(params.ROBOT_TC_TAGS, params.ROBOT_TEST_TIMEOUT)

    String errorText = resources.hwSct.execute envParameters: hwSctEnvParameters,
                                               oamModuleTargets: resources.build.getModuleTargetsMap(),
                                               postChecks: hwSctPostChecks,
                                               collectSnapshot: collectSnapshot,
                                               robotTestTimeout: params.ROBOT_TEST_TIMEOUT.toInteger(),
                                               robotTestTags: params.ROBOT_TC_TAGS
    return errorText
}

def reportCommitStatusToAllDependendMrs(dependencies, status) {
    for (d in dependencies) {
        try {
            retry (2) {
                httpRequest customHeaders: [[name: 'PRIVATE-TOKEN', value: "${d.privateToken}"]], httpMode: 'POST', url: "${d.gitApiUrl}/projects/${d.sourceProjectId}/statuses/${d.lastCommitId}?state=${status}&name=CBTS%20HW%20SCT&target_url=${env.BUILD_URL}"
            }
        } catch (Exception | Error exception) {
            //catch error and keep on handling dependencies
            echo "error handling ${d.gitApiUrl}/projects/${d.sourceProjectId}/statuses/${d.lastCommitId}?state=${status}&name=CBTS%20HW%20SCT&target_url=${env.BUILD_URL}"
        }
    }
}

Map getResourcesAndStashScripts() {
    Map resources = [:]
    node('master') {
        retry(3){
            checkout scm
        }
        dir('mzoam-scripts') {
            sh 'git clean -fdx' // Faster than deleteDir, removes all files not in git
            resources.build = load 'jenkinsfiles/build-oam-packages.groovy'
            resources.build.init()
            resources.hwSct = load 'jenkinsfiles/hw-sct.groovy'
            resources.hwSct.init()
        }
    }
    return resources
}

Boolean isHwSctEnvSpecifiedInMergeRequestDescription(String gitlabMergeRequestDescription){
    Boolean hwSctEnvSpecifiedInMergeRequest = false
    if(jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_FSM_VERSION) ||
       jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_RF_MODULE_TYPE) ||
       jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_UE_REQUIRED) ||
       jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_BTS_ID)) {
        hwSctEnvSpecifiedInMergeRequest = true
    }
    return hwSctEnvSpecifiedInMergeRequest
}

List getSupportedFsmVersions(){
    List supportedFsmVersions = ['FSM3','FSM4']
    return supportedFsmVersions
}

Boolean isFsmVersionValid(String fsmVersion){
    List supportedFsmVersions = getSupportedFsmVersions()
    return supportedFsmVersions.contains(fsmVersion)
}

def informInvalidFsmVersionToMergeRequest(String fsmVersion){
    List supportedFsmVersions = getSupportedFsmVersions()
    String commentStr = "CBTS HW SCT specified fsm version is not valid ($fsmVersion). Supported fsm versions are ${supportedFsmVersions().join(',')}."
    echo "$commentStr"
    addGitLabMRComment comment: commentStr
}

String getValidatedFsmVersionFromMergeRequestDescription(String gitlabMergeRequestDescription){
    String fsmVersion = jenkinsUtil.getKeywordValueFromDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_FSM_VERSION)
    if(!isFsmVersionValid(fsmVersion)){
        informInvalidFsmVersionToMergeRequest(fsmVersion)
        error("Invalid $CBTS_HW_SCT_FSM_VERSION ($fsmVersion) value in merge request description!")
    }
    return fsmVersion
}

List getSupportedRfModuleTypes(){
    List supportedRfModuleTypes = ['FHFB','FHEB','FXEB','FXED','FXFC','UHFA']
    return supportedRfModuleTypes
}

Boolean isRfModuleTypeValid(String rfModuleType){
    List supportedRfModuleTypes = getSupportedRfModuleTypes()
    return supportedRfModuleTypes.contains(rfModuleType)
}

def informInvalidRfModuleTypeToMergeRequest(String rfModuleType){
    List supportedRfModuleTypes = getSupportedRfModuleTypes()
    String commentStr = "CBTS HW SCT specified rf module type is not valid ($rfModuleType). Supported rf module types are ${supportedRfModuleTypes.join(',')}."
    echo "$commentStr"
    addGitLabMRComment comment: commentStr
}

String getValidatedRfModuleTypeFromMergeRequestDescription(String gitlabMergeRequestDescription){
    String rfModuleType = jenkinsUtil.getKeywordValueFromDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_RF_MODULE_TYPE)
    if(!isRfModuleTypeValid(rfModuleType)){
        informInvalidRfModuleTypeToMergeRequest(rfModuleType)
        error("Invalid $CBTS_HW_SCT_RF_MODULE_TYPE ($rfModuleType) value in merge request description!")
    }
    return rfModuleType
}

List getSupportedBtsIds(){
    List supportedBtsIds = ['3401','3402','3403','3404','3405','3406','3407','3408', '3409', '3430', '3432', 'UHFA']
    return supportedBtsIds
}

Boolean isBtsIdValid(String btsId){
    /* @TODO check if json file exist instead of hard coded string comparation
     * this needs to be inside node block to checkout json files first. */
    List supportedBtsIds = getSupportedBtsIds()
    return supportedBtsIds.contains(btsId)
}

def informInvalidBtsIdToMergeRequest(String btsId){
    List supportedBtsIds = getSupportedBtsIds()
    String strComment = "CBTS HW SCT specified bts id is not valid ($btsId). Supported bts ids are ${supportedBtsIds.join(',')}."
    echo "$strComment"
    addGitLabMRComment comment: strComment
}

String getValidatedBtsIdFromMergeRequestDescription(String gitlabMergeRequestDescription){
    String btsId = jenkinsUtil.getKeywordValueFromDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_BTS_ID)
    if(!isBtsIdValid(btsId)){
        informInvalidBtsIdToMergeRequest(btsId)
        error("Invalid $CBTS_HW_SCT_BTS_ID ($btsId) value in merge request description!")
    }
    return btsId
}

Map getHwSctEnvParametersFromMergeRequestDescription(def resources,
                                                     String gitlabMergeRequestDescription,
                                                     String targetBranch,
                                                     String hwSctFsmVersion,
                                                     String hwSctRfModuleType,
                                                     Boolean hwSctUeRequired,
                                                     String hwSctBtsId,
                                                     Boolean hwSctIgnoreBrokenAndLockedLabels){
    if(isHwSctEnvSpecifiedInMergeRequestDescription(gitlabMergeRequestDescription)){
        hwSctFsmVersion = ''
        hwSctRfModuleType = ''
        hwSctUeRequired = false
        hwSctBtsId = ''
        hwSctIgnoreBrokenAndLockedLabels = jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS)
        if(jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_BTS_ID)){
            hwSctBtsId = getValidatedBtsIdFromMergeRequestDescription(gitlabMergeRequestDescription)
        } else {
            /* If not all of hw sct environment defining parameters are given in merge
             * request then other parameters should be empty and values should not come
             * from job parameter.
             */
            if(jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_FSM_VERSION)){
                hwSctFsmVersion = getValidatedFsmVersionFromMergeRequestDescription(gitlabMergeRequestDescription)
            }
            if(jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_RF_MODULE_TYPE)){
                hwSctRfModuleType = getValidatedRfModuleTypeFromMergeRequestDescription(gitlabMergeRequestDescription)
            }
            hwSctUeRequired = jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_UE_REQUIRED)
        }
    }
    return resources.hwSct.getEnvParametersMap(targetBranch, /* HW_SCT_BUILD_BRANCH */
                                               hwSctFsmVersion,
                                               hwSctRfModuleType,
                                               hwSctUeRequired,
                                               hwSctBtsId,
                                               hwSctIgnoreBrokenAndLockedLabels)
}

@NonCPS
Boolean hasLabelAction(FlowNode flowNode){
    Boolean isLabelAction = false
    List actions = flowNode.getActions()

    for (action in actions){
        if (action instanceof LabelAction) {
            isLabelAction = true
            break
        }
    }
    return isLabelAction
}

@NonCPS
Boolean isStage(StepStartNode startNode){
    return startNode.getTypeDisplayName().contains("Stage")
}

@NonCPS
FlowNode getStageStartNode(List<FlowNode> flowNodes){
    FlowNode currentFlowNode = null
    Boolean stageStartNode = false

    for (flowNode in flowNodes){
        currentFlowNode = flowNode

        if ((flowNode instanceof StepStartNode) && hasLabelAction(flowNode) && isStage(flowNode)) {
            stageStartNode = true
            break
        }
    }

    if (!stageStartNode && currentFlowNode != null) {
        currentFlowNode = getStageStartNode(currentFlowNode.getParents())
    }

    return currentFlowNode
}

@NonCPS
String getBuildCurrentStageName(Run<?,?> build){
    FlowExecution execution = build.getExecution()
    List executionHeads = execution.getCurrentHeads()
    FlowNode stageStartNode = getStageStartNode(executionHeads)

    return stageStartNode ? stageStartNode.getDisplayName() : ""
}

@NonCPS
Boolean isBuildTriggeredFromMergeRequest(RunWrapper build, String gitlabMergeRequestId) {
    def thatEnv = build.getRawBuild().getEnvironment()
    return gitlabMergeRequestId.equals(thatEnv.gitlabMergeRequestId)
}

@NonCPS
Boolean isBuildInRunningState(RunWrapper build) {
    return build.getRawBuild().isBuilding()
}

RunWrapper getFormerRunningBuildFromSameMergeRequest(RunWrapper build, String gitlabMergeRequestId) {
    RunWrapper formerBuild = build.getPreviousBuild()
    while (formerBuild) {
        if (isBuildInRunningState(formerBuild) && isBuildTriggeredFromMergeRequest(formerBuild, gitlabMergeRequestId)) {
            break
        }
        formerBuild = formerBuild.getPreviousBuild()
    }
    return formerBuild
}

@NonCPS
Boolean isProtectedStage(String currentStage, List<Pattern> protectedStageList) {
    Boolean protectedStage = false
    if (currentStage != null) {
        for (stagePattern in protectedStageList) {
            if (currentStage.matches(stagePattern)) {
                protectedStage = true
                break
            }
        }
    }
    return protectedStage
}

@NonCPS
def reportBuildCanceling(RunWrapper buildForReport, Run<?,?> canceledBuild) {
    String jobName = buildForReport.getFullProjectName()
    String currentBuildUrl = buildForReport.getAbsoluteUrl()
    String currentBuildNumber = buildForReport.getNumber()
    String buildDescription = "<a href=\"$currentBuildUrl\">Canceled by new commit in build #$currentBuildNumber</a>. ${canceledBuild.getDescription()}"
    canceledBuild.setDescription(buildDescription)
    String currentBuildRef = "[Jenkins [$jobName#$currentBuildNumber]]($currentBuildUrl)"
    String formerBuildRef  = "[Jenkins [$jobName#${canceledBuild.getNumber()}]](${canceledBuild.getAbsoluteUrl()})"
    addGitLabMRComment comment: "Former build $formerBuildRef is canceled by new commit in build $currentBuildRef"
}

@NonCPS
Boolean stopFormerBuildIfNotInProtectedStage(RunWrapper buildForReport, RunWrapper formerBuild, List<Pattern> protectedStages) {
    Boolean isFormerBuildStopped = false
    Run<?,?> formerRawBuild = formerBuild.getRawBuild()
    if (formerRawBuild.isBuilding()) {
        String formerBuildCurrentStageName = getBuildCurrentStageName(formerRawBuild)
        echo "Build ${formerBuild.getNumber()} on stage '$formerBuildCurrentStageName'"
        if (!isProtectedStage(formerBuildCurrentStageName, protectedStages)) {
            reportBuildCanceling(buildForReport, formerRawBuild)
            formerRawBuild.getExecutor().doStop()
            echo "Canceled former build ${formerBuild.getNumber()} from same merge request"
            isFormerBuildStopped = true
        }
    } else {
        isFormerBuildStopped = true
    }
    return isFormerBuildStopped
}

def stopFormerBuild(RunWrapper build, RunWrapper formerBuild, List<Pattern> protectedStages) {
    final Integer MAX_PROTECTED_STAGE_WAIT_COUNT = 60
    Integer protectedStageWaitCount = 0
    while (!stopFormerBuildIfNotInProtectedStage(build, formerBuild, protectedStages) &&
           protectedStageWaitCount < MAX_PROTECTED_STAGE_WAIT_COUNT) {
        protectedStageWaitCount++
        echo "waiting for the end of protected stage ($protectedStageWaitCount) ..."
        sleep(30)
    }
    if (protectedStageWaitCount < MAX_PROTECTED_STAGE_WAIT_COUNT) {
        echo "... not in protected stage."
    } else {
        echo "... ended waiting for the end of protected stage."
        // TODO idication to Jenkins or MR or with e-mail
    }
}

def waitBuildStopping(RunWrapper build) {
    final Integer MAX_STOPPING_WAIT_COUNT = 180
    Integer stoppingWaitCount = 0
    while (isBuildInRunningState(build) && stoppingWaitCount < MAX_STOPPING_WAIT_COUNT) {
        stoppingWaitCount++
        echo "waiting for stopping ($stoppingWaitCount) ..."
        sleep(10)
    }
    if (stoppingWaitCount < MAX_STOPPING_WAIT_COUNT) {
        echo "... stopped."
    } else {
        echo "... ended waiting for stopping."
        // TODO idication to Jenkins or MR or with e-mail
    }
}

def stopRunningBuildTriggeredFromSameMergeRequest(RunWrapper build, String gitlabMergeRequestId, List<Pattern> protectedStages) {
    RunWrapper formerBuild = getFormerRunningBuildFromSameMergeRequest(build, gitlabMergeRequestId)
    if (formerBuild) {
        echo "Former running build ${formerBuild.getFullProjectName()}#${formerBuild.getNumber()} from same merge request."
        stopFormerBuild(build, formerBuild, protectedStages)
        waitBuildStopping(formerBuild)
    } else {
        echo "No former running build from same merge request."
    }
}

timestamps {
    def gitUrl = extractServerFromURL(env.gitlabTargetRepoHttpUrl)
    env.credentialsId = gitlabCredentialsMap.getCredentials(gitUrl)
    currentBuild.description = currentBuild.description.replaceFirst("${gitlabSourceNamespace}/${gitlabSourceBranch}","${gitlabSourceNamespace}/${env.gitlabSourceRepoName}/${gitlabSourceBranch}")
    currentBuild.description = "<a href=\"${gitUrl}/${env.gitlabTargetNamespace}/${env.gitlabTargetRepoName}/merge_requests/${env.gitlabMergeRequestIid}\">${currentBuild.description}</a>"

    List<Pattern> protectedStages = [~/.*Patch.*/,~/.*Collect.*logs.*/,~""]
    stopRunningBuildTriggeredFromSameMergeRequest(currentBuild, env.gitlabMergeRequestId, protectedStages)

    List dependencies = getDependentMrs()
    if (jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, SKIP_CBTS_HW_SCT)) {
        echo "$SKIP_CBTS_HW_SCT is set, skipping CBTS_HW_SCT tests"
        /* In case of mzoam script merge request then gitlab comment adding is skipped
         * so that merge request discussion is not filled with these. */
        if (!params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
            addGitLabMRComment comment: "CBTS HW SCT Build skipped."
        }
        updateGitlabCommitStatus name: 'CBTS HW SCT', state: 'success'
        reportCommitStatusToAllDependendMrs(dependencies, 'success')
        currentBuild.result = 'ABORTED'
    } else {
        updateGitlabCommitStatus name: 'CBTS HW SCT', state: 'running'
        String errorText = ''
        Map resources = [:]
        try{
            jenkinsUtil.tryCatchClosure {
                resources = getResourcesAndStashScripts()
                reportCommitStatusToAllDependendMrs(dependencies, 'running')
                String itGitlabBranch = mapBaltigBranchToItGitlab(env.gitlabTargetBranch)
                String targetBranch = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH) ?
                                      jenkinsUtil.getKeywordValueFromDescription(env.gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH) :
                                      itGitlabBranch

                if (itGitlabBranch.equals('master')) {
                    // TODO: Due to limited CBTS HW SCT environments for trunk, skip merge request events from code changes.
                    // Only execute MR CBTS HW SCT if it has been triggered with a keyword from the comments
                    if (env.gitlabActionType && env.gitlabActionType.equals("NOTE")) {
                        echo "Trunk CBTS HW SCT triggered from commit note. Proceed"
                    } else {
                        addGitLabMRComment comment: "Automatic triggering of merge request CBTS HW SCT from code changes is disabled due to the lack of test environments.<br>" +
                         "For more information see [discussion of long trunk CBTS HW SCT queueing times](https://www.yammer.com/nokia.com/threads/1123128112)<br>" +
                         "When your merge request is ready for CBTS HW SCT please trigger CBTS HW SCT manually by writing following comment: `Jenkins rebuild CBTS HW SCT`."
                        currentBuild.result = 'ABORTED'
                        error "Trunk CBTS HW SCT triggered automatically from new commit with change in the code. Abort"
                    }
                }
                List hwSctPostChecks = checkoutAndBuildModulesAndGetHwSctPostChecks(params.USE_CACHED_BINARIES, env.gitlabTargetRepoName, targetBranch, dependencies, resources.build)
                resources.hwSct.stopIfBuildCancelled() // checking needed to get lost stopping during retry on checkout stage

                Map hwSctEnvParameters = getHwSctEnvParametersFromMergeRequestDescription(resources,
                                                                                          env.gitlabMergeRequestDescription,
                                                                                          targetBranch, /* HW_SCT_BUILD_BRANCH */
                                                                                          params.HW_SCT_FSM_VERSION,
                                                                                          params.HW_SCT_RF_MODULE_TYPE,
                                                                                          params.HW_SCT_UE_REQUIRED,
                                                                                          params.HW_SCT_BTS_ID,
                                                                                          params.HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS)
                Boolean collectSnapshot = jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, CBTS_HW_SCT_COLLECT_SNAPSHOT)
                errorText = runTests(hwSctEnvParameters, resources, hwSctPostChecks, collectSnapshot)
            }
        } catch(Exception | Error exception){
            if(!currentBuild.currentResult.equals('ABORTED')) {
                currentBuild.result = 'FAILURE'
            }
            throw exception
        } finally {
            if (resources && resources.hwSct.isCurrentBuildCanceled()) {
                currentBuild.result = 'ABORTED'
            }

            String commitState = currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
            String resultIcon = currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? ':white_check_mark:' : ':anguished:'

            if(currentBuild.currentResult.equals('ABORTED')) {
                resultIcon = ':x:'
                commitState = 'canceled'
            }

            echo "currentResult = $currentBuild.currentResult, result = $currentBuild.result, commitState = $commitState"

            updateGitlabCommitStatus name: 'CBTS HW SCT', state: commitState
            /* In case of mzoam script merge request then gitlab comment adding is skipped
             * so that merge request discussion is not filled with these. */
            if (!params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
                addGitLabMRComment comment: "$resultIcon CBTS HW SCT Build $currentBuild.currentResult\n\nResults available at: [Jenkins [$env.JOB_NAME#$env.BUILD_NUMBER]]($env.BUILD_URL)  \n$errorText"
            }
            reportCommitStatusToAllDependendMrs(dependencies, commitState)
        }
    }
}
