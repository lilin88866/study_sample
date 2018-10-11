@Library('mzoam-library@v1.25') _

import groovy.transform.Field

@Field final String CBTS_HW_SCT_TARGET_BRANCH = 'CBTS_HW_SCT_TARGET_BRANCH:'

def getBaseLineStashesFromUpstream(String target, String tgzFilter, String upstreamJob, Boolean isMrJob) {
    copyArtifacts filter: tgzFilter, projectName: upstreamJob,
                  selector: upstream(allowUpstreamDependencies: false, fallbackToLastSuccessful: isMrJob, upstreamFilterStrategy: 'UseNewest'),
                  target: target
    dir (target) {
        def modulesWithTarget = sh(returnStdout: true, script: "ls -d *").trim().split(System.getProperty("line.separator"))
        for (String moduleWithTarget in modulesWithTarget) {
            dir(moduleWithTarget) {
                echo "Stashing baseline for $moduleWithTarget"
                stash includes: '*.tgz', excludes: 'release_note_files.tgz', name: moduleWithTarget
                deleteDir()
            }
        }
    }
}

def getBaseLineStashesFromS3(Map oamModules, Map resources) {
    String realEnvHashId = gitUtil.getHashIdForRemoteBranch('env', oamModules.env.hash)
    String realNodeJsHashId = gitUtil.getHashIdForRemoteBranch('node-js', oamModules['node-js'].hash)

    for (String module in jenkinsUtil.mapToList(oamModules)) {
        String moduleHashId = gitUtil.getHashIdForRemoteBranch(module.key, module.value.hash)
        for (String target in resources.build.getModuleTargets(module.key)) {
            String directoryName = "$module.key-$target"
            if(!resources.s3.getModuleFromS3Cache(target, directoryName, module.key, moduleHashId, realEnvHashId, realNodeJsHashId)) {
                String s3Path = resources.s3.getModuleS3Path(module.key, target, moduleHashId, realEnvHashId, realNodeJsHashId)
                String errorText = "$s3Path not found from cache!"
                echo errorText
                error errorText
            }
            dir(directoryName) {
                echo "Stashing baseline for $directoryName"
                stash includes: '*.tgz', excludes: 'release_note_files.tgz', name: directoryName
                deleteDir()
            }
        }
    }
}

Map getResourcesAndStashes(Boolean useBinaryCache, Map oamModules, String upstreamJobName, Boolean isMrJob) {
    Map resources = [:]
    node(selectJenkinsSlaveNode()) {
        retry(3){
            checkout scm
        }
        dir ('mzoam-scripts') {
            resources.build = load 'jenkinsfiles/build-oam-packages.groovy'
            resources.hwSct = load 'jenkinsfiles/hw-sct.groovy'
            resources.hwSct.init()
            resources.s3 = load 'jenkinsfiles/s3.groovy'
        }
        if(useBinaryCache) {
            getBaseLineStashesFromS3(oamModules, resources)
        } else {
            getBaseLineStashesFromUpstream('rcp', '*-rcp/*.tgz', upstreamJobName, isMrJob)
            getBaseLineStashesFromUpstream('fsm3', '*-fsm3/*.tgz', upstreamJobName, isMrJob)
            getBaseLineStashesFromUpstream('fsm4', '*-fsm4/*.tgz', upstreamJobName, isMrJob)
        }
    }
    resources.build.getVmTgzsStashes()
    return resources
}

def handleMr(body) {
    if (params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
        jenkinsUtil.tryCatchFinallyClosure ({
            gitlabCommitStatus(name: 'push-event-hw-sct') {
                if (jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, 'RUN_HW_SCT')) {
                    body()
                } else {
                    echo "HW SCT skipped because RUN_HW_SCT is not set in the merge request description."
                }
            }
        }, {
            /* Update current build result to gitlab commit status which may have changed during exception handling. */
            updateGitlabCommitStatus name: 'push-event-hw-sct', state: currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
        })
    } else {
        body()
    }
}

def getSCTEITestsRobotTestsFromGitlabAndStash() {
    echo" Get SCTEITests Robot test cases from IT Gitlab"

    String moduleName = 'SCTEITests'
    String branch = gitlabBaseRepo.getDefaultBranch(moduleName)

    node(selectJenkinsSlaveNode()) {
        jenkinsBuildStep.checkoutGitBranch(moduleName, null, moduleName, branch)

        dir(moduleName) {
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
                name: moduleName,
                useDefaultExcludes: false

            /* Remove SCTEITests robot test content */
            deleteDir()
        }
    }
}

String getTargetBranch(String hwSctBuildBranchParam,
                       Boolean triggeredByMzoamScriptsMergeRequest,
                       String gitlabMergeRequestDescription) {
    String targetBanch = hwSctBuildBranchParam
    if(triggeredByMzoamScriptsMergeRequest &&
       jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH)) {
        targetBanch = jenkinsUtil.getKeywordValueFromDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH)
    }
    return targetBanch
}

def modifyOamModulesHashMapAfterDescriptionParameters(Map oamModules,
                                                      Boolean triggeredByMzoamScriptsMergeRequest,
                                                      String gitlabMergeRequestDescription) {
    if(triggeredByMzoamScriptsMergeRequest &&
       jenkinsUtil.isKeywordInDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH)) {
        String targetBanch = jenkinsUtil.getKeywordValueFromDescription(gitlabMergeRequestDescription, CBTS_HW_SCT_TARGET_BRANCH)
        for (module in oamModules) {
            module.value.hash = targetBanch
        }
    }
}

Map getOamModulesHashMap(Map hashParams) {
    Map oamModules = [
        'racoam': [ 'hash': hashParams.RACOAM_HASHID],
        'nodeoam': [ 'hash': hashParams.NODEOAM_HASHID],
        'siteoam': [ 'hash': hashParams.SITEOAM_HASHID],
        'pdl-validator': [ 'hash': hashParams.PDLVALIDATOR_HASHID],
        'oamagentjs': [ 'hash': hashParams.OAMAGENTJS_HASHID],
        'alumag':  [ 'hash': hashParams.ALUMAG_HASHID],
        'node-js': [ 'hash': hashParams.NODEJS_HASHID],
        'env': [ 'hash': hashParams.ENV_HASHID],
        'migration-rule': [ 'hash': hashParams.MIGRATIONRULE_HASHID]

    ]
    return oamModules
}


timestamps{
    handleMr {
        String targetBranch = getTargetBranch(params.HW_SCT_BUILD_BRANCH,
                                              params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST,
                                              env.gitlabMergeRequestDescription)
        def oamModules = getOamModulesHashMap(params)

        /* ok if not set. need this in now */
        Boolean collectSnapshot = params.CBTS_HW_SCT_COLLECT_SNAPSHOT ? true : false

        modifyOamModulesHashMapAfterDescriptionParameters(oamModules,
                                                          params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST,
                                                          env.gitlabMergeRequestDescription)
        echo "OAM modules: $oamModules"
        Map resources = [:]
        stage('Get SW') {
            resources = getResourcesAndStashes(params.USE_BINARY_CACHE, oamModules, params.UPSTREAM_JOB_NAME, params.IS_MR_JOB)
            getSCTEITestsRobotTestsFromGitlabAndStash()
        }
        Map hwSctEnvParameters = resources.hwSct.getEnvParametersMap(targetBranch,
                                                                     params.HW_SCT_FSM_VERSION,
                                                                     params.HW_SCT_RF_MODULE_TYPE,
                                                                     params.HW_SCT_UE_REQUIRED,
                                                                     params.HW_SCT_BTS_ID,
                                                                     params.HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS)

        resources.hwSct.validateRobotParameters(params.ROBOT_TC_TAGS, params.ROBOT_TEST_TIMEOUT)

        resources.hwSct.execute envParameters: hwSctEnvParameters,
                                oamModuleTargets: resources.build.getModuleTargetsMap(),
                                waitForManualHwSctAnalyze: params.WAIT_FOR_HW_SCT_TEST_MANUAL_ANALYZE,
                                collectSnapshot: collectSnapshot,
                                robotTestTimeout: params.ROBOT_TEST_TIMEOUT.toInteger(),
                                robotTestTags: params.ROBOT_TC_TAGS
    }
}
