@Library('mzoam-library@v1.25') _

def failBuildIfTestcaseFailed(String robotOutputXmlFile){
    jenkinsUtil.tryCatchClosure {
        sh "grep 'stat fail=\"0\" pass=\".*\">All Tests' $robotOutputXmlFile"
    }
}

def executeRobotTestCaseFromSuite(Map openstackProjectParameters,
                                  Map robotTestParameters,
                                  String cbtsBuildsRepositoryBaseUrl,
                                  String robotTestSuitePath,
                                  String robotTestSuiteName,
                                  String robotTestCaseName,
                                  String robotLogsDirectory,
                                  String robotTestExecutionTimeOut){
    jenkinsUtil.tryCatchClosure({
        sh """
        robot -L TRACE \
              --exitonfailure \
              --outputdir $robotLogsDirectory \
              --output ${robotTestSuiteName}-output.xml \
              --report ${robotTestSuiteName}-report.html \
              --log ${robotTestSuiteName}-log.html \
              -v CBTS_NAME:${robotTestParameters.cbtsName.replaceAll('-','_')} \
              -v CBTS_NUMBER:${robotTestParameters.cbtsName.split('-')[1]} \
              -v CBTS_RELEASE:$robotTestParameters.cbtsRelease \
              -v FSM_VERSION:$robotTestParameters.fsmVersion \
              -v BUILD_TYPE:$robotTestParameters.buildType \
              -v BUILD_NUMBER:$robotTestParameters.buildNumber \
              -v KNIFE_NUMBER:$robotTestParameters.knifeNumber \
              -v CBTS_BRANCH:$robotTestParameters.cbtsBranch \
              -v Controller.username:$openstackProjectParameters.account.username \
              -v Controller.password:$openstackProjectParameters.account.password \
              -v Controller.ip:$openstackProjectParameters.address \
              -v Controller.project_id:$openstackProjectParameters.account.projectId \
              -v CBTS_BUILDS_REPOSITORY_BASE_URL:$cbtsBuildsRepositoryBaseUrl \
              -v TEST_EXECUTION_TIME_OUT_IN_MINUTES:$robotTestExecutionTimeOut \
              -t $robotTestCaseName \
              $robotTestSuitePath${robotTestSuiteName}.robot
        """
    }, 'Robot execution aborted with error.')
}

def executeRobotTestCase(Map openstackProjectParameters,
                         Map robotTestParameters,
                         String cbtsBuildsRepositoryBaseUrl,
                         String robotTestSuiteName,
                         String robotTestCaseName,
                         String robotTestExecutionTimeOut){
    node('docker_ubuntu_cbts_robot'){
        deleteDir()
        retry(3) {
            checkout scm
        }
        String robotTestSuitePath = 'utils/'
        String robotLogsDirectory = 'robot_logs'
        String directory = 'robot'
        if (fileExists('mzoam-scripts')) {
            directory = 'mzoam-scripts/robot'
        }
        dir(directory) {
            try {
                executeRobotTestCaseFromSuite(openstackProjectParameters,
                                              robotTestParameters,
                                              cbtsBuildsRepositoryBaseUrl,
                                              robotTestSuitePath,
                                              robotTestSuiteName,
                                              robotTestCaseName,
                                              robotLogsDirectory,
                                              robotTestExecutionTimeOut)
            } finally {
                archiveArtifacts allowEmptyArchive: true, artifacts: "$robotLogsDirectory/*.xml,\
                                                                      $robotLogsDirectory/*.html,\
                                                                      $robotLogsDirectory/*.png, \
                                                                      CloudBTS_heat_Admin_${robotTestParameters.cbtsName.replaceAll('-','_')}.env"
                jenkinsBuildStep.publishRobotFrameworkTestResult("$robotLogsDirectory/",
                                                                 "${robotTestSuiteName}-output.xml",
                                                                 "${robotTestSuiteName}-report.html",
                                                                 "${robotTestSuiteName}-log.html")
                failBuildIfTestcaseFailed("$robotLogsDirectory/${robotTestSuiteName}-output.xml")
            }
        }
    }
}

Map getCbtsHwSctEnvironmentParameters(String cbtsEnvironmentNumber){
    return readJSON(file: "site_conf/cbts${cbtsEnvironmentNumber}HwSctEnvironmentParameters.json")
}

def stashSiteConf() {
    node('master') {
        /* Bts servers in RDNet don't have gitlab access. */
        retry(3){
            checkout scm
        }
        String directory='.'
        if (fileExists('mzoam-scripts')) {
            directory = 'mzoam-scripts'
        }
        dir(directory) {
            sh 'git clean -fdx' // Faster than deleteDir, removes all files not in git
            stash includes: 'site_conf/**', name: 'mzoam-site_conf'
        }
    }
}

def unstashSiteConf(){
    unstash 'mzoam-site_conf'
}

Map getBuildNameParametersMapFromBuildName(String buildName){
    Map buildNameParametersMap = [:]
    String[] buildItems = buildName.split('_')
    echo "Build parameters - buildItems=$buildItems"
    /* Parsing hw-sct build name e.g. CBTS00_FSM4_MZ_9999_000678_000000 */
    buildNameParametersMap.cbtsRelease = buildItems[0] /* CBTS00, CBTS18 */
    buildNameParametersMap.fsmVersion  = buildItems[1] /* FSM4, FSM3 */
    buildNameParametersMap.buildType   = buildItems[2] /* 9999, 9000, 0200, 0700 */
    buildNameParametersMap.knifeNumber = '000000'
    if(buildNameParametersMap.buildType.equals('MZ')){
        buildNameParametersMap.buildType = buildNameParametersMap.buildType + '_' + buildItems[3]
        buildNameParametersMap.buildNumber = buildItems[4] /* 000369 */
        /* Hw sct build name does not need to contain knife number. */
        if(buildItems.length == 6){
            buildNameParametersMap.knifeNumber = buildItems[5] /* 000000 */
        }
    } else {
        buildNameParametersMap.buildNumber = buildItems[3] /* 000369 */
        /* Hw sct build name does not need to contain knife number. */
        if(buildItems.length == 5){
            buildNameParametersMap.knifeNumber = buildItems[4] /* 000000 */
        }
    }
    echo "Build parameters - buildNameParametersMap=$buildNameParametersMap"
    return buildNameParametersMap
}

def validateBuildNameAndFailBuildIfNotValid(String buildName){
    String[] buildItems = buildName.split('_')
    /* Validating hw sct build name parameter. */
    if(buildItems.length < 4 || buildItems.length > 6){
        error "validateBuildNameAndFailBuildIfNotValid - buildName=$BuildName"
    }
}

def addBuildParametersToRobotTestParameters(Map cbtsHwSctEnvironmentParameters,
                                            String cbtsBranch,
                                            Map buildNameParametersMap){
    cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsBranch  = cbtsBranch
    cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsRelease = buildNameParametersMap.cbtsRelease
    cbtsHwSctEnvironmentParameters.robotTestParameters.fsmVersion  = buildNameParametersMap.fsmVersion
    cbtsHwSctEnvironmentParameters.robotTestParameters.buildType   = buildNameParametersMap.buildType
    cbtsHwSctEnvironmentParameters.robotTestParameters.buildNumber = buildNameParametersMap.buildNumber
    cbtsHwSctEnvironmentParameters.robotTestParameters.knifeNumber = buildNameParametersMap.knifeNumber
}

def addBuildDescription(Map cbtsHwSctEnvironmentParameters){
    String cbtsName    = cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsName
    String cbtsBranch  = cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsBranch
    String cbtsRelease = cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsRelease
    String fsmVersion  = cbtsHwSctEnvironmentParameters.robotTestParameters.fsmVersion
    String buildType   = cbtsHwSctEnvironmentParameters.robotTestParameters.buildType
    String buildNumber = cbtsHwSctEnvironmentParameters.robotTestParameters.buildNumber
    String knifeNumber = cbtsHwSctEnvironmentParameters.robotTestParameters.knifeNumber
    String description   = "$cbtsName: $cbtsBranch [${cbtsRelease}_${fsmVersion}_${buildType}_${buildNumber}_${knifeNumber}]"
    currentBuild.description = currentBuild.description ? currentBuild.description + " - " + description : description
}

def addBuildShortText(String btsId){
    String cbtsName = 'MZBTS-'+btsId
    manager.addShortText(cbtsName)
}

boolean isUrlValid(String httpUrlStr){
    boolean isUrlValid = false
    timeout(time: 30, unit: 'SECONDS'){
        URL url = new URL(httpUrlStr)
        HttpURLConnection connection = (HttpURLConnection) url.openConnection()
        connection.setRequestMethod("HEAD")
        connection.connect()
        int responseCode = connection.getResponseCode()
        if (responseCode == 200 || responseCode == 201) {
            isUrlValid = true
            echo "isUrlValid - Url ($httpUrlStr) is valid error code = $responseCode"
        } else{
            echo "isUrlValid - Url ($httpUrlStr) is not valid error code = $responseCode"
        }
    }
    return isUrlValid
}

String getBuildNameFromBuildNameParametersMap(Map buildNameParametersMap){
    String cbtsRelease = buildNameParametersMap.cbtsRelease
    String fsmVersion  = buildNameParametersMap.fsmVersion
    String buildType   = buildNameParametersMap.buildType
    String buildNumber = buildNameParametersMap.buildNumber
    String knifeNumber = buildNameParametersMap.knifeNumber
    return "${cbtsRelease}_${fsmVersion}_${buildType}_${buildNumber}_${knifeNumber}"
}

def validateCbtsBuildRepositoryUrlAndFailBuildIfNotValid(String cbtsBuildsRepositoryBaseUrl,
                                                         String cbtsBranch,
                                                         Map buildNameParametersMap){
    node('docker_ubuntu_cbts_robot') {
        String buildName = getBuildNameFromBuildNameParametersMap(buildNameParametersMap)
        String fsmVersion = buildNameParametersMap.fsmVersion
        String url = "$cbtsBuildsRepositoryBaseUrl/$cbtsBranch/$fsmVersion/$buildName/Internal_Use/${buildName}_Cell.qcow2"
        if(!isUrlValid(url)){
            error "Validating parameters failed - url does not respond - url=$url"
        }
    }
}

def validateEnvironmentParametersAndFailBuildIfNotValid(Map cbtsHwSctEnvironmentParameters,
                                                        Map buildNameParametersMap){
    /* Validate that build fsm version matches to environment fsm version. */
    if(!cbtsHwSctEnvironmentParameters.fsmVersion.equals(buildNameParametersMap.fsmVersion.toLowerCase())){
        error "Validating parameters failed - fsmversion does not match - cbtsHwSctEnvironmentParameters.fsmVersion=$cbtsHwSctEnvironmentParameters.fsmVersion, buildNameParametersMap.fsmVersion=${buildNameParametersMap.fsmVersion.toLowerCase()}"
    }
    /* Validate that heat template env parameters exist in hw-sct environment parameters. */
    if(!cbtsHwSctEnvironmentParameters.containsKey('heatTemplateEnvParameters')){
        error "Validating parameters failed - environments parameters lacks heat template env parameters, cbtsName=$cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsName"
    }
}

timestamps{
    Map buildNameParametersMap = [:]
    stage('Validate parameters') {
        addBuildShortText(params.HW_SCT_BTS_ID)
        validateBuildNameAndFailBuildIfNotValid(params.HW_SCT_BUILD_NAME)
        buildNameParametersMap = getBuildNameParametersMapFromBuildName(params.HW_SCT_BUILD_NAME)
        validateCbtsBuildRepositoryUrlAndFailBuildIfNotValid(params.CBTS_BUILDS_REPOSITORY_BASE_URL,
                                                             params.CBTS_BRANCH,
                                                             buildNameParametersMap)
    }
    stage('Create Images/Stack') {
        stashSiteConf()
        node(params.HW_SCT_BTS_ID) {
            Integer timeOutInMinutes = params.TEST_EXECUTION_TIME_OUT_IN_MINUTES.toInteger() + 15
            timeout(time: timeOutInMinutes, unit: 'MINUTES'){
                deleteDir()
                unstashSiteConf()
                Map cbtsHwSctEnvironmentParameters = getCbtsHwSctEnvironmentParameters(env.CBTS_ENVIRONMENT_NAME)
                validateEnvironmentParametersAndFailBuildIfNotValid(cbtsHwSctEnvironmentParameters,
                                                                    buildNameParametersMap)
                addBuildParametersToRobotTestParameters(cbtsHwSctEnvironmentParameters,
                                                        params.CBTS_BRANCH,
                                                        buildNameParametersMap)
                addBuildDescription(cbtsHwSctEnvironmentParameters)
                try{
                    jenkinsUtil.tryCatchClosure {
                        echo "Environment $env.NODE_NAME is LOCKED."
                        jenkinsUtil.addLabelToNode('LOCKED', env.NODE_NAME)
                        String robotTestSuiteName = 'cbts_hw_sct_create_images_and_stack'
                        executeRobotTestCase(cbtsHwSctEnvironmentParameters.openstackParameters.project,
                                            cbtsHwSctEnvironmentParameters.robotTestParameters,
                                            params.CBTS_BUILDS_REPOSITORY_BASE_URL,
                                            robotTestSuiteName,
                                            params.TEST_CASE_NAME,
                                            params.TEST_EXECUTION_TIME_OUT_IN_MINUTES)
                    }
                } finally {
                    if(!currentBuild.currentResult.equals('SUCCESS')) {
                        echo "Environment $env.NODE_NAME is set BROKEN."
                        jenkinsUtil.addLabelToNode('BROKEN', env.NODE_NAME)
                    }
                    if(params.WAIT_FOR_HW_SCT_ENVIRONMENT_MANUAL_ANALYZE) {
                        try{
                            input message: "Release $env.NODE_NAME environment!", ok: 'Release'
                            echo "Environment $env.NODE_NAME is UNLOCKED."
                            jenkinsUtil.removeLabelFromNode('LOCKED', env.NODE_NAME)
                        } catch (Exception | Error exception) {
                            echo "Environment $env.NODE_NAME remained LOCKED."
                        }
                    } else if(!params.LEAVE_ENVIRONMENT_LOCKED) {
                        echo "Environment $env.NODE_NAME is UNLOCKED."
                        jenkinsUtil.removeLabelFromNode('LOCKED', env.NODE_NAME)
                    }
                }
            }
        }
    }
}
