import java.io.FileNotFoundException

String getSshOptions(){
    return '-o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o ServerAliveInterval=30 -o ConnectTimeout=30'
}

String printTestFailureIndicationIfTestcaseFailed(String robotOutputXmlFile){
    String errorText = ''
    try{
        sh "grep 'stat fail=\"0\" pass=\".*\">All Tests' $robotOutputXmlFile"
    } catch(Exception | Error exception){
        echo "printTestFailureIndicationIfTestcaseFailed Exception = ${exception}."
        errorText = "CBTS HW SCT failing robot test cases found.  "
        echo errorText
    }
    return errorText
}

def executeRobotTestCaseFromSuite(Map openstackProjectParameters,
                                  Map vmsConnectionParameters,
                                  Map robotTestParameters,
                                  String robotTestSuiteName,
                                  String robotLogsDirectory,
                                  String fsmVersion,
                                  Map ueTestParameters){
    String displayNumber = '99'
    String excludeParams = ''

    if(!ueTestParameters.testType.equals('UltraCaller')) {
        echo "UltraCaller not used -> exclude UltraCaller tests"
        excludeParams = '-e UltraCaller'
    }

    jenkinsUtil.tryCatchClosure({
        timeout(time: robotTestParameters.testTimeout, unit: 'MINUTES'){
            // TODO: Send list of addresses from groovy instead to avoid hardcoding VM names?
            sh """
            Xvfb :$displayNumber -ac &
            export DISPLAY=:$displayNumber
            robot -L TRACE \
                  --outputdir $robotLogsDirectory \
                  --output ${robotTestSuiteName}-output.xml \
                  --report ${robotTestSuiteName}-report.html \
                  --log ${robotTestSuiteName}-log.html \
                  -v CBTS_NAME:$robotTestParameters.cbtsName \
                  -v Controller.username:$openstackProjectParameters.account.username \
                  -v Controller.password:$openstackProjectParameters.account.password \
                  -v Controller.ip:$openstackProjectParameters.address \
                  -v Controller.project_id:$openstackProjectParameters.account.projectId \
                  -v OAM.addr:$vmsConnectionParameters.managementIp \
                  -v OAM.user:$vmsConnectionParameters.account.username \
                  -v OAM.pw:$vmsConnectionParameters.account.password \
                  -v CCP.addr:${vmsConnectionParameters.vms['ccp-0'].address} \
                  -v CES.addr:${vmsConnectionParameters.vms['ces-0'].address} \
                  -v UES.addr:${vmsConnectionParameters.vms['ues-0'].address} \
                  -v CELL_ON_AIR_TIMEOUT:$robotTestParameters.cellOnAirTimeout \
                  -v FSM_VERSION:$fsmVersion \
                  -v ULTRACALLER_IP:$ueTestParameters.ultracallerIp \
                  -v IMEI:$ueTestParameters.imei \
                  -v API_TOKEN:$ueTestParameters.token \
                  --name CBTS_HW-SCT \
                  $excludeParams \
                  --exitonerror \
                  --pythonpath './resources' \
                  --pythonpath './libraries' \
                  --pythonpath './SCTEITests/resources' \
                  $robotTestParameters.testTags \
                  -A './testSuiteOrder.txt'
            """
        }
    }, 'Robot execution aborted with error.')
}

def stopIfBuildCancelled() {
    if (isCurrentBuildCanceled()) {
        echo "Stoping this build due the build is cancelled by new commit from same merge request."
        error "Build is cancelled by new commit from same merge request"
    }
}

String runCommandInRemoteViaSsh(Map account, String address, String command, String expectedOutput = null) {
    String sshPassCommand = "sshpass -p $account.password"
    String sshCommand = "ssh ${getSshOptions()} -n $account.username@$address"
    String scriptOutput = sh returnStdout: true, script:"$sshPassCommand $sshCommand $command"
    echo "Command output: $scriptOutput"
    if (expectedOutput && !scriptOutput.contains(expectedOutput)) {
        error "Expected output to contain:\n$expectedOutput"
    }
    return scriptOutput.trim()
}

String runCommandInRemoteViaSshWithRetry(Map account, String address, String command, String expectedOutput = null,
                                         Integer maxRetryAttempt = 15, Integer retryDelayInSeconds = 30) {
    jenkinsUtil.tryCatchClosure({
        jenkinsUtil.retryWithDelay(maxRetryAttempt, retryDelayInSeconds) {
            stopIfBuildCancelled() // checking needed to get lost stopping during retry
            scriptOutput = runCommandInRemoteViaSsh(account, address, command, expectedOutput)
        }
    }, "Failure: remote command '$command' on $address failed!")
    return scriptOutput
}

def pushFileWithScp(Map account, String address, String fileName, String toDirectoryName = ''){
    String sshPassCommand = "sshpass -p $account.password"
    String directoryPath = toDirectoryName ? "$toDirectoryName/" : ''
    jenkinsUtil.tryCatchClosure({
        jenkinsUtil.retryWithDelay(3, 30) {
            stopIfBuildCancelled() // checking needed to get lost stopping during retry
            sh "$sshPassCommand scp ${getSshOptions()} $fileName $account.username@$address:$directoryPath"
        }
    }, "Failure: file $fileName pushing to $address failed!")
}

def pullFileWithScp(Map account, String address, String fileName, String options=''){
    String sshPassCommand = "sshpass -p $account.password"
    jenkinsUtil.tryCatchClosure({
        jenkinsUtil.retryWithDelay(3, 30) {
            sh "$sshPassCommand scp ${getSshOptions()} $options $account.username@$address:$fileName ."
        }
    }, "Failure: file $fileName pulling from $address failed!")
}

def enableRootLoginToOamVms(Map vmsConnectionParameters) {
    String enableRootSshCommand = "sed -i 's/PermitRootLogin no/PermitRootLogin yes/g' /etc/ssh/external_sshd_config && systemctl reload external-sshd.service"
    jenkinsUtil.retryWithDelay(15, 30) {
        sh "scripts/nokfsoperator_ssh.exp $vmsConnectionParameters.managementIp \"$enableRootSshCommand\""
    }
    def standbyManagementNode = getStandbyManagementNodeItem(vmsConnectionParameters)
    if (standbyManagementNode) {
        Integer maxRetryAttempts = 30
        Integer retryDelayInSeconds = 30
        runCommandInVmViaSshWithRetry(standbyManagementNode,
                                      vmsConnectionParameters.account,
                                      vmsConnectionParameters.managementIp,
                                      enableRootSshCommand,
                                      "Error - Failed to enable root login on standby node $standbyManagementNode.key",
                                      maxRetryAttempts,
                                      retryDelayInSeconds)
    }
}

def copyScriptsToManagementNodes(Map vmsConnectionParameters){
    Map account = vmsConnectionParameters.account
    String managementIp = vmsConnectionParameters.managementIp
    for (vm in getManagementNodeItems(vmsConnectionParameters)){
        pushFileToVm(vm, account, managementIp, 'scripts/*.sh', 'CBTS_CI')
        runCommandInVmViaSshWithRetry(vm,
                                      account,
                                      managementIp,
                                      'chmod 755 CBTS_CI/*.sh',
                                      'Error - chmod 755 CCBTS_CI/*.sh on VM $vm.key failed.')
    }
    runCommandInRemoteViaSshWithRetry(account, managementIp, 'chmod 755 CBTS_CI/*.sh')
    for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
        if (vm.value.patch) {
            pushFileToVm(vm, account, managementIp, 'scripts/modifyMzOamConfiguration.sh', 'CBTS_CI')
            runCommandInVmViaSshWithRetry(vm,
                                          account,
                                          managementIp,
                                          'chmod 755 CBTS_CI/modifyMzOamConfiguration.sh',
                                          'Error - chmod 755 CBTS_CI/modifyMzOamConfiguration.sh on VM $vm.key failed.')
        }
    }
}

def stashHwSctScfFiles() {
    String robotDir = 'opt/nokia/SS_MzOam/cloud-siteoam/siteoam/site_conf/CBTS_HW_SCT'
    try {
        sh "tar xzvf oam-vm-package.tgz ./$robotDir"
        dir(robotDir) {
            stash includes: '*.xml', name: 'hw-sct-scfs'
        }
    } catch (Exception | Error exception) {
        echo "Stashing SCF file failed with exception $exception"
        throw new FileNotFoundException("scf file not found")
    }
    sh "rm -fr $robotDir"
}

def unstashHwSctScfFiles(String scfDirectory) {
    dir(scfDirectory) {
        unstash 'hw-sct-scfs'
    }
}

def stashHwSctScfFilesAndCopyVmPackagesToManagementNode(Map vmsConnectionParameters) {
    unstash 'vm-packages'
    stashHwSctScfFiles()
    // Only OAM VM has scp capability, so all VM packages are sent there first
    // and then distributed to the other VMs by the patch script
    String vmPackageNames = '*-vm-package.tgz'
    for (vm in getManagementNodeItems(vmsConnectionParameters)){
        pushFileToVm(vm, vmsConnectionParameters.account, vmsConnectionParameters.managementIp, vmPackageNames, 'CBTS_CI')
    }
}

def getPatchOamSwToVmTasks(Map vmsConnectionParameters){
    //@TODO: Read test environment specific parameters from own test environment specific resource file.
    for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
        if (vm.value.patch) {
            def localVm = vm
            String vmName = vm.key.split('-')[0]
            String address = vm.value.address
            String patchSshCommand = "./CBTS_CI/patchVm.sh $address $vmName-vm-package.tgz"
            runCommandInRemoteViaSshWithRetry(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, patchSshCommand)
            runCommandInVmViaSshWithRetry(localVm,
                                          vmsConnectionParameters.account,
                                          vmsConnectionParameters.managementIp,
                                          './CBTS_CI/modifyMzOamConfiguration.sh',
                                          'Error - ./CBTS_CI/modifyMzOamConfiguration.sh on VM $vm.key failed.')
        }
    }
}

def clearConfigAndRebootVms(Map vmsConnectionParameters){
    String sshCommand = "./CBTS_CI/clearConfigAndRebootVmCluster.sh"
    String expectedOutput = 'Command executed'
    runCommandInRemoteViaSshWithRetry(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, sshCommand, expectedOutput)
}

String executeLogPostCheck(postCheck, String target) {
    String postCheckResult = postCheck.resource.checkLogs(target)
    if (postCheckResult) {
        echo "Post check failed: $postCheckResult"
        if(currentBuild.resultIsBetterOrEqualTo('SUCCESS')) {
            currentBuild.result = 'UNSTABLE'
        }
    }
    return postCheckResult
}

String executeLogPostChecks(List postChecks, String target, String logTgzName) {
    String checkResult = ''
    if (postChecks) {
        dir ('post-check-workdir') {
            sh "tar xzvf ../$logTgzName"
            for (postCheck in postChecks) {
                echo "Executing post check for $postCheck.module"
                if (postCheck.resource) {
                    checkResult += executeLogPostCheck(postCheck, target)
                } else {
                    error "Did not find postCheck.resource for $postCheck.module"
                }
            }
            deleteDir()
        }
    } else {
        echo "No post checks defined."
    }
    return checkResult
}

def collectBlackboxFromManagementNode(Map vmsConnectionParameters) {
    String backboxFiles = "~/CBTS_CI/blackboxes/"
    String sshCommand = "\"mkdir -p CBTS_CI/blackboxes && find /mnt/log/blackboxes/ -name 'blackbox*' -exec cp {} CBTS_CI/blackboxes \\;\""
    try {
        runCommandInRemoteViaSshWithRetry(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, sshCommand)
        pullFileWithScp(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, backboxFiles, '-r')
        archiveArtifacts allowEmptyArchive:true, artifacts:"blackboxes/**"
    } catch (Exception | Error exception) {
        echo "Collecting blackbox from $backboxFiles failed with: $exception"
    }
}

def collectSnapshotFromManagementNode(Map vmsConnectionParameters) {
    String snapshotFile = "/opt/nokia/SS_MzOam/cloud-siteoam/siteoam/logs/Snapshot_env*.zip"
    try {
        pullFileWithScp(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, snapshotFile)
        archiveArtifacts 'Snapshot_env*.zip'
    } catch (Exception | Error exception) {
        echo "Collecting snapshot from $snapshotFile failed with: $exception"
    }
}

def copyLogCollectScriptToManagementNode(Map account, String address){
    unstashScripts()
    pushFileWithScp(account, address, 'scripts/collectVmLogs.sh', 'CBTS_CI')
    runCommandInRemoteViaSshWithRetry(account, address, 'chmod 755 CBTS_CI/collectVmLogs.sh')
}

String collectVmLogsAndDoPostCheck(Map vmsConnectionParameters, String timeStamp, List postChecks, Boolean collectSnapshot){
    String checkResult = ''
    dir('vm-log-collect') {
        deleteDir()
        copyLogCollectScriptToManagementNode(vmsConnectionParameters.account, vmsConnectionParameters.managementIp)
        if (collectSnapshot) {
            collectSnapshotFromManagementNode(vmsConnectionParameters)
        }
        for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
            String vmAddress = vm.value.address
            String sshCommand = "./CBTS_CI/collectVmLogs.sh $vmAddress $vm.key $timeStamp"
            try {
                runCommandInRemoteViaSshWithRetry(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, sshCommand)
                dir("$vm.key-logs") {
                    pullFileWithScp(vmsConnectionParameters.account, vmsConnectionParameters.managementIp, "CBTS_CI/$vm.key-vm-logs.tgz")
                    String vmName = vm.key.split('-')[0]
                    checkResult += executeLogPostChecks(postChecks, vmName, "$vm.key-vm-logs.tgz")
                    if(currentBuild.resultIsWorseOrEqualTo('UNSTABLE')) {
                        // For failed builds extract logs for easier debuggability
                        sh "tar xzvf $vm.key-vm-logs.tgz && rm -f $vm.key-vm-logs.tgz"
                        if(fileExists('*.pcap')) {
                            sh "tar czvf $vm.key-wireshark.tgz *.pcap && rm *.pcap"
                        }
                    }
                }
            } catch (Exception | Error exception) {
                echo "Collecting logs from $vm.key VM ($vm.value.address) failed with $exception"
            } finally {
                archiveArtifacts "$vm.key-logs/**"
            }
        }
        collectBlackboxFromManagementNode(vmsConnectionParameters)
        deleteDir()
    }
    return checkResult
}

def patchOamSwToRap(Map oamModuleTargets, String fsmVersion){
    dir('patch') {
        for (def module in jenkinsUtil.mapToList(oamModuleTargets)) {
            if (fsmVersion in module.value) {
                unstash "$module.key-$fsmVersion"
            }
        }
    }
    jenkinsUtil.retryWithDelay(3, 60) {
        sh "scripts/patchRap.sh $fsmVersion patch/*.tgz"
    }
    archiveArtifacts 'TargetBD*'
}

def triggerRecoveryHwSctForBrokenEnv(Map oamModuleTargets, String environmentName) {
    String labelString = jenkinsUtil.getLabelStringFromNode(env.NODE_NAME)
    def envMatcher = labelString =~ /BUILD_ENVIRONMENT_([A-Z0-9_]+)/
    String targetBranch = envMatcher[0][1].toLowerCase()
    List parameters = [string(name: 'HW_SCT_BUILD_BRANCH', value: targetBranch),
                       string(name: 'HW_SCT_BTS_ID', value: environmentName),
                       booleanParam(name: 'HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS', value: true),
                       booleanParam(name: 'USE_BINARY_CACHE', value: true)]
    for (def module in jenkinsUtil.mapToList(oamModuleTargets)) {
        String paramName = "${module.key.replace('-','').toUpperCase()}_HASHID"
        parameters.add(string(name: paramName, value: targetBranch))
    }
    build job: 'MZOAM/Execute-push-event-hw-sct-by-ignoring-broken-label',
          parameters: parameters,
          wait: false
}

def patchOamSwToTarget(Map oamModuleTargets, Map cbtsHwSctEnvironmentParameters, String environmentName){
    try{
        Map tasks = [:]
        tasks["Patch OAM SW to RAP"] = {patchOamSwToRap(oamModuleTargets, cbtsHwSctEnvironmentParameters.fsmVersion)}
        tasks["Patch OAM SW to VMs"] = {getPatchOamSwToVmTasks(cbtsHwSctEnvironmentParameters.vmsConnectionParameters)}
        parallel tasks
    } catch (FileNotFoundException scfFileNotFound){
        echo "patchOamSwToTarget - exception occurred: $scfFileNotFound"
        echo "env is not BROKEN"
        throw scfFileNotFound
    } catch(Exception | Error exception){
        echo "patchOamSwToTarget - exception occurred: $exception"
        echo "env is BROKEN"
        jenkinsUtil.addLabelToNode('BROKEN', env.NODE_NAME)
        triggerRecoveryHwSctForBrokenEnv(oamModuleTargets, environmentName)
        throw exception
    }
    // Remove possible BROKEN labels since patching passed
    jenkinsUtil.removeLabelFromNode('BROKEN', env.NODE_NAME)
}

def rebootRap(Map rapConnectionParameters){
    String rebootCommand = "reboot 2>&1 | tee"
    String rebootResult = ""

    jenkinsUtil.tryCatchClosure({
        jenkinsUtil.retryWithDelay(3, 60) {
            stopIfBuildCancelled()
            rebootResult = runCommandInRemoteViaSsh(rapConnectionParameters.account, rapConnectionParameters.address, rebootCommand)

            if(rebootResult.contains("No route to host") ||
               rebootResult.contains("Connection refused") ||
               rebootResult.contains("Connection timed out") ||
               !rebootResult.contains("You are about to access a private system.")) {
                echo "rebootResult: $rebootResult"
                error 'RAP reboot failed!'
            }
        }
    }, "RAP reboot failed several times: $rapConnectionParameters.address!")
}

def copyLogCollectScriptToRap(Map account, String address){
    unstashScripts()
    pushFileWithScp(account, address, 'scripts/collectRapLogs.sh', 'CBTS_CI')
    runCommandInRemoteViaSshWithRetry(account, address, 'chmod 755 CBTS_CI/collectRapLogs.sh')
}

String collectRapLogsAndDoPostCheck(Map rapConnectionParameters, List postChecks){
    String checkResult = ''
    copyLogCollectScriptToRap(rapConnectionParameters.account, rapConnectionParameters.address)
    String sshCommand = './CBTS_CI/collectRapLogs.sh'
    runCommandInRemoteViaSshWithRetry(rapConnectionParameters.account, rapConnectionParameters.address, sshCommand)
    try {
        dir("RAP-logs") {
            pullFileWithScp(rapConnectionParameters.account, rapConnectionParameters.address, "CBTS_CI/RAP-hw-sct-logs.tgz")
            checkResult = executeLogPostChecks(postChecks, 'rap', 'RAP-hw-sct-logs.tgz')
            if(currentBuild.resultIsWorseOrEqualTo('UNSTABLE')) {
                // For failed builds include logs as plain text files for easier debuggability
                sh "tar xzvf RAP-hw-sct-logs.tgz && rm RAP-hw-sct-logs.tgz"
            }
        }
    } finally {
        archiveArtifacts "RAP-logs/**"
    }
    return checkResult
}

String executeHwSctRobotTestCase(Map openstackProjectParameters, Map vmsConnectionParameters, Map robotTestParameters, String fsmVersion, Map ueParams){
    String errorText = ''
    node('docker_ubuntu_dev'){
        deleteDir()

        dir('mzoam-scripts') {
            unstashRobot()
        }

        String robotTestSuiteName = 'cbts_mz_oam_hw_sct'
        String robotLogsDirectory = 'robot_logs'
        String directory = 'robot'
        if (fileExists('mzoam-scripts')) {
            directory = 'mzoam-scripts/robot'
        }
        dir(directory) {
            try {
                unstashHwSctScfFiles('configurations')
                unstashSCTEITestsRobotTests()
                executeRobotTestCaseFromSuite(openstackProjectParameters,
                                              vmsConnectionParameters,
                                              robotTestParameters,
                                              robotTestSuiteName,
                                              robotLogsDirectory,
                                              fsmVersion,
                                              ueParams)

            } finally {
                archiveArtifacts allowEmptyArchive: true, artifacts: "$robotLogsDirectory/*.xml,\
                                                                      $robotLogsDirectory/*.html,\
                                                                      $robotLogsDirectory/*.png"

                jenkinsBuildStep.publishRobotFrameworkTestResult("$robotLogsDirectory/",
                                                                 "${robotTestSuiteName}-output.xml",
                                                                 "${robotTestSuiteName}-report.html",
                                                                 "${robotTestSuiteName}-log.html")

                errorText = printTestFailureIndicationIfTestcaseFailed("$robotLogsDirectory/${robotTestSuiteName}-output.xml")
            }
        }
    }
    return errorText
}

Map getCbtsHwSctEnvironmentParameters(String cbtsEnvironmentNumber){
    return readJSON(file: "site_conf/cbts${cbtsEnvironmentNumber}HwSctEnvironmentParameters.json")
}

Map getEnvParametersMap(String buildBranch, String fsmVersion, String rfModuleType, Boolean ueRequired, String btsId='', Boolean ignoreBrokenAndLockedLabels){
    Map envParameters = [:]
    envParameters.buildBranch = "BUILD_ENVIRONMENT_${buildBranch.toUpperCase()}"
    envParameters.fsmVersion = fsmVersion
    envParameters.rfModuleType = rfModuleType
    envParameters.ueRequired = ueRequired
    envParameters.btsId = btsId
    envParameters.ignoreBrokenAndLockedLabels = ignoreBrokenAndLockedLabels
    return envParameters
}

def init() {
    String directory='.'
    if (fileExists('mzoam-scripts')) {
        directory = 'mzoam-scripts'
    }
    dir(directory) {
        stash includes: 'scripts/**', name: 'mzoam-scripts'
        stash includes: 'site_conf/**', name: 'mzoam-site_conf'
        stash includes: 'robot/**', name: 'mzoam-robot'
    }
}

def unstashSCTEITestsRobotTests() {
    echo "UnstashSCTEITestsRobotTests"

    unstash 'SCTEITests'

    sh """#!/bin/bash -e
        ls -l
        tar -xvf SCTEITests.tgz
        cp ./resources/heatKeywords.robot ./SCTEITests/resources
        rm SCTEITests.tgz
        ls -l
    """
}

def unstashRobot() {
    unstash 'mzoam-robot'
}

def unstashScripts() {
    unstash 'mzoam-scripts'
}

def unstashSiteConf(){
    unstash 'mzoam-site_conf'
}

def unstashScriptsAndSiteConf(){
    unstashSiteConf()
    unstashScripts()
}

String executeUeHttpTest(String deviceId, String httpUrl)  {
    String errorText = ''
    try{
        withEnv(["g_ST_ROOT_DIR=${pwd()}", "g_LOGCAT_RESULT_DIR=${pwd()}/UE-tests",
                 "g_SMOKETEST_PATH_TO_UE_LOGGER=${pwd()}/UE-tests/logfile.log", "g_SCREENSHOT_DIR=${pwd()}/UE-tests"]) {
            sh """#!/bin/bash -e
                mkdir -p UE-tests
                source scripts/adb.sh
                source scripts/ue_calls.bash
                execute_http LTE ${deviceId} ${httpUrl}
            """
        }
    } catch (Exception | Error exception) {
        errorText = "Failed UE test: UE $deviceId getting http url $httpUrl failed!  "
        echo errorText
        echo "executeUeHttpTest - exception occurred: $exception. Set build to unstable state and do not throw exception."
        currentBuild.result = 'UNSTABLE'
    }
    return errorText
}

String executeUePingTest(String deviceId, String ipAddress)  {
    String errorText = ''
    jenkinsUtil.tryCatchClosure({
        pingOutput = sh returnStdout: true, script: "adb -s ${deviceId} shell 'ping -c10 ${ipAddress} ; echo status: \$?'"
        echo pingOutput
        if (!pingOutput.contains('status: 0')) {
            errorText = "Failed UE test: UE $deviceId: ping $ipAddress failed!  "
            echo errorText
            echo "Set build to unstable state and do not throw exception."
            currentBuild.result = 'UNSTABLE'
        }
    }, "Failed UE test: UE $deviceId, $ipAddress")
    return errorText
}

String executeUeTest(Map ueTestParameters) {
    String errorText = ''
    if (ueTestParameters.testType.equals('SKIPPED') || ueTestParameters.testType.equals('UltraCaller')) {
        try {
            echo "UE tests marked as $ueTestParameters.testType"
            error 'UE tests marked as skipped!'
        } catch (err) {
            echo 'Continuing'
        }
    } else {
        try {
            if (ueTestParameters.testType.equals('http_download')) {
                errorText = executeUeHttpTest(ueTestParameters.deviceId, ueTestParameters.urlToLoad)
            } else if (ueTestParameters.testType.equals('ping')) {
                errorText = executeUePingTest(ueTestParameters.deviceId, ueTestParameters.pingTarget)
            } else {
                errorText = "Failed UE test: UE $ueTestParameters.deviceId unknown test type $ueTestParameters.testType  "
                echo errorText
                error "Unknown UE test type: $ueTestParameters.testType"
            }
        } finally {
            archiveArtifacts allowEmptyArchive: true, artifacts: 'UE-tests/*'
        }
    }
    return errorText
}

Map getRapConnectionParameters() {
    Map rapConnectionParameters = ['account': ['username': 'toor4nsn', 'password': 'oZPS0POrRieRtu'],
                                   'address': '192.168.255.129']
    return rapConnectionParameters
}

def addFakeStage(stageName) {
    try {
        stage(stageName) {
            error "Skipping $stageName stage"
        }
    } catch (err) {
        echo "Catching errors, so that promotion continues"
    }
}

String getVmTimeStamp(Map cbtsHwSctEnvParams){
    String timeCommand = "date +%Y-%m-%d_%H:%M:%S"
    String timeStamp = runCommandInRemoteViaSshWithRetry(cbtsHwSctEnvParams.vmsConnectionParameters.account,
                                                         cbtsHwSctEnvParams.vmsConnectionParameters.managementIp,
                                                         timeCommand)
    if(timeStamp.contains("_")) {
       // Set timestamp to proper form
       timeStamp = timeStamp.trim()
       timeStamp = timeStamp.replace("_"," ")
    }
    else {
        echo "Time value not received:\n$timeStamp"
        timeStamp = ""
    }
    return timeStamp
}

String getNodeLabelsToExecuteTest(Map envParameters){
    List<String> nodeLabelList = []
    if(envParameters.buildBranch?.trim()){
        nodeLabelList.add(envParameters.buildBranch.trim())
    }
    if(envParameters.btsId?.trim()){
        nodeLabelList.add("BTSID_${envParameters.btsId.trim()}")
    } else {
        if(envParameters.fsmVersion?.trim()){
            nodeLabelList.add(envParameters.fsmVersion.trim())
        }
        if(envParameters.rfModuleType?.trim()){
            nodeLabelList.add(envParameters.rfModuleType.trim())
        }
        if(envParameters.ueRequired){
            nodeLabelList.add("UE")
        }
    }
    if(!envParameters.ignoreBrokenAndLockedLabels){
        nodeLabelList.addAll(["!BROKEN","!LOCKED"])
    }
    String nodeLabels = nodeLabelList.join("&&")
    echo "Tests are executed in node using labels: $nodeLabels"
    return nodeLabels
}

String getManagementNodeVmAddress(Map account, String managementIp) {
    String hostname = runCommandInRemoteViaSshWithRetry(account, managementIp, 'hostname')
    return "${hostname}.local"
}

Boolean isManagementNodeVmAddress(String vmAddress, Map account, String managementIp) {
    String managementNodeVmAddress = getManagementNodeVmAddress(account, managementIp)
    return managementNodeVmAddress.equals(vmAddress)
}

List getManagementNodeItems(Map vmsConnectionParameters) {
    List managementNodes = []
    for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
        if(vm.key.contains('oam')) {
            managementNodes << vm
        }
    }
    return managementNodes
}

def getStandbyManagementNodeItem(Map vmsConnectionParameters) {
    String managementNodeVmAddress = getManagementNodeVmAddress(vmsConnectionParameters.account, vmsConnectionParameters.managementIp)
    for(vm in getManagementNodeItems(vmsConnectionParameters)){
        if (!managementNodeVmAddress.equals(vm.value.address)) {
            return vm
        }
    }
}

def pushFileToVm(def vm, Map account, String managementIp, String fileName, String toDirectoryName = ''){
    pushFileWithScp(account, managementIp, fileName, toDirectoryName)
    if (!isManagementNodeVmAddress(vm.value.address, account, managementIp)) {
        String directoryPath = toDirectoryName ? "$toDirectoryName/" : ''
        String filenameWithoutPath = fileName.split('/').last()
        runCommandInRemoteViaSshWithRetry(account,
                                          managementIp,
                                          "scp ${getSshOptions()} $toDirectoryName/$filenameWithoutPath $vm.value.address:$directoryPath")
    }
}

def runCommandInVmViaSshWithRetry(def vm, Map account, String managementIp, String command, String errorMessage,
                                  Integer maxRetryAttempt = 15, Integer retryDelayInSeconds = 30) {
    // This unnecessarily uses extra layer of ssh for the active OAM VM, but it doesn't do any harm
    final String noExpectedOutput = null
    jenkinsUtil.tryCatchClosure({
        String sshCommand = "\"ssh ${getSshOptions()} $vm.value.address \\\"$command\\\"\""
        runCommandInRemoteViaSshWithRetry(account, managementIp, sshCommand, noExpectedOutput, maxRetryAttempt, retryDelayInSeconds)
    }, errorMessage)
}

def initializeVmWorkDirectory(Map vmsConnectionParameters){
    String cleanCommand = "ls -l;echo clean;rm -rf CBTS_CI/* /mnt/log/blackboxes/*;ls -lR /mnt/log/blackboxes/;ls -lR;"
    String mkWorkDirCommand = "mkdir -p CBTS_CI; ls -lR;"
    for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
        echo "Clean off $vm.key"
        runCommandInVmViaSshWithRetry(vm,
                                      vmsConnectionParameters.account,
                                      vmsConnectionParameters.managementIp,
                                      cleanCommand,
                                      "Error - cleaning old ci files off VM $vm.key failed.")
        echo "Work dir for $vm.key"
        runCommandInVmViaSshWithRetry(vm,
                                      vmsConnectionParameters.account,
                                      vmsConnectionParameters.managementIp,
                                      mkWorkDirCommand,
                                      "Error - creating work direcotry on VM $vm.key failed.")
    }
}

def disableCcsRebootInVms(Map vmsConnectionParameters){
    // To avoid OAM VM reboot loops due CCS triggered reboots
    for(vm in jenkinsUtil.mapToList(vmsConnectionParameters.vms)){
        if (vm.value.patch) {
            echo "Disabling CCS reboot for $vm.key with address $vm.value.address"
            pushFileToVm(vm, vmsConnectionParameters.account, vmsConnectionParameters.managementIp, 'scripts/disableCcsReboot.sh', 'CBTS_CI')
            runCommandInVmViaSshWithRetry(vm,
                                          vmsConnectionParameters.account,
                                          vmsConnectionParameters.managementIp,
                                          'chmod 755 CBTS_CI/disableCcsReboot.sh',
                                          "Error - chmod 755 CBTS_CI/disableCcsReboot.sh on VM $vm.key failed.")
            runCommandInVmViaSshWithRetry(vm,
                                          vmsConnectionParameters.account,
                                          vmsConnectionParameters.managementIp,
                                          './CBTS_CI/disableCcsReboot.sh',
                                          "Error - running ./CBTS_CI/disableCcsReboot.sh on VM $vm.key failed.")
        }
    }
}

def fronthaulLogicalIpWorkaround(Map vmsConnectionParameters){
    // TODO: Workaround to trigger Gratuitous ARP sending from fronthaul interfaces,
    // so that edge switch gets ARP entry for the logical fronthaul IP address and
    // RAP is then able to reach those logical IP addresses.
    // REMOVE once real root cause is found and fixed
    vmsConnectionParameters.vms.each{
        Map vm ->
        runCommandInVmViaSshWithRetry(vm,
                                      vmsConnectionParameters.account,
                                      vmsConnectionParameters.managementIp,
                                      'if ip a | grep fronthaul; then ip link set dev fronthaul down && ip link set dev fronthaul up; fi',
                                      "Error - ip link set dev fronthaul down & up in VM $vm.key failed.")
    }
}

def initializeVmsForHwSct(Map vmsConnectionParameters){
    dir('initialize-vm') {
        deleteDir()
        unstashScripts()
        enableRootLoginToOamVms(vmsConnectionParameters)
        initializeVmWorkDirectory(vmsConnectionParameters)
        copyScriptsToManagementNodes(vmsConnectionParameters)
        disableCcsRebootInVms(vmsConnectionParameters)
        stashHwSctScfFilesAndCopyVmPackagesToManagementNode(vmsConnectionParameters)
        fronthaulLogicalIpWorkaround(vmsConnectionParameters)
        deleteDir()
    }
}

def initializeRapForHwSct(Map rapConnectionParameters){
    jenkinsUtil.tryCatchClosure({
        String cleanCommand = "ls -l;echo clean;rm -rf CBTS_CI/*;ls -l;"
        String mkWorkDirCommand = "echo make work dir; mkdir -p CBTS_CI; ls -lR;"
        String sshCommand = "'$cleanCommand$mkWorkDirCommand'"
        runCommandInRemoteViaSshWithRetry(rapConnectionParameters.account,
                                          rapConnectionParameters.address,
                                          sshCommand)
    }, "Error - RAP initialization failed.")
}

String getRapRunPartition(Map rapConnectionParameters) {
    String sshCommand = "\"ls -ld /ffs/run | grep -E 'run -> /ffs/fs[0-9]+\$' | grep -Eo '[0-9]+\$'\""
    return runCommandInRemoteViaSshWithRetry(rapConnectionParameters.account,
                                             rapConnectionParameters.address,
                                             sshCommand)
}

String getRapActivePartition(Map rapConnectionParameters) {
    String sshCommand = "\"uboot_env get active_partition | grep -E 'active_partition=[0-9]+\$' | grep -Eo '[0-9]+\$'\""
    return runCommandInRemoteViaSshWithRetry(rapConnectionParameters.account,
                                             rapConnectionParameters.address,
                                             sshCommand)
}

def verifyRap(Map rapConnectionParameters){
    jenkinsUtil.tryCatchClosure({
        String rapRunPartition = getRapRunPartition(rapConnectionParameters)
        String rapActivePartition = getRapActivePartition(rapConnectionParameters)
        echo "RAP run partition $rapRunPartition and active partition $rapActivePartition"
        if (!rapRunPartition.equals(rapActivePartition)) {
            error "RAP in fallback state - run partition $rapRunPartition, active partition $rapActivePartition"
        }
    }, "Error on RAP verification.")
}

String getManagementIp(Map openstackParameters, String addressType) {
    String oamIp = ""
    String novaOptions = ""
    String sourceCommand = "echo no openstackParameters.nova.rcFile defined"
    String managementIp = ""
    if (openstackParameters.nova.useNovaOptions) {
        novaOptions = "--os-username $openstackParameters.project.account.username " +
                    "--os-password '$openstackParameters.project.account.password' " +
                    "--os-project-name $openstackParameters.project.account.projectId " +
                    "--os-auth-url $openstackParameters.nova.authUrl " +
                    "--os-project-domain-name $openstackParameters.nova.projectDomainName " +
                    "--os-user-domain-name $openstackParameters.nova.userDomainName " +
                    "--os-endpoint-type $openstackParameters.nova.endPointType"
    } else if (openstackParameters.nova.openrcFile) {
        sourceCommand = "source $openstackParameters.nova.openrcFile"
    }
    if (addressType.equals('dynamic')) {
        String oamInterfaceName = openstackParameters.nova.oamInterfaceName
        String sshCommand = "\"$sourceCommand && nova $novaOptions list --name OAM-0 \" | grep -Eo '$oamInterfaceName=[0-9.]+' | grep -Eo '[0-9]+[.][0-9.]+[.][0-9]+[.][0-9]+'"
        echo "$sshCommand"
        String oamVmIp = runCommandInRemoteViaSshWithRetry(openstackParameters.sshConnection.account,
                                                           openstackParameters.sshConnection.address,
                                                           sshCommand)
        echo "OAM VM IP $oamVmIp (from nova)"
        managementIp = oamVmIp
    } else if (addressType.equals('logical')){
        String sshCommand = "\"$sourceCommand && openstack stack output show $openstackParameters.stackName management_ip -f json\""
        echo "$sshCommand"
        Map managementIpProps = readJSON text: runCommandInRemoteViaSshWithRetry(openstackParameters.sshConnection.account,
                                                                                 openstackParameters.sshConnection.address,
                                                                                 sshCommand)
        echo "management_ip from openstack $managementIpProps"
        managementIp = managementIpProps.output_value.trim()
    } else {
        error "Unkown addressType $addressType"
    }
    return managementIp
}

def getDynamicOrLogicalManagementIp(Map cbtsHwSctEnvironmentParameters) {
    String managementIp = cbtsHwSctEnvironmentParameters.vmsConnectionParameters.managementIp
    if (managementIp.equals('dynamic') || managementIp.equals('logical')) {
        cbtsHwSctEnvironmentParameters.vmsConnectionParameters.managementIp = getManagementIp(cbtsHwSctEnvironmentParameters.openstackParameters, managementIp)
    }
    echo "Management IP ${cbtsHwSctEnvironmentParameters.vmsConnectionParameters.managementIp}"
}

Boolean isCurrentBuildCanceled() {
    return currentBuild.description ? currentBuild.description.contains("Canceled by new commit") : false
}

def initializeAndVerifyHwSctEnvironments(Map cbtsHwSctEnvironmentParameters,
                                         Map rapConnectionParameters,
                                         Map oamModuleTargets,
                                         String environmentName){
    try {
        parallel (
            "Init VM": {
                getDynamicOrLogicalManagementIp(cbtsHwSctEnvironmentParameters)
                initializeVmsForHwSct(cbtsHwSctEnvironmentParameters.vmsConnectionParameters)
            },
            "Init & verify RAP": {
                initializeRapForHwSct(rapConnectionParameters)
                verifyRap(rapConnectionParameters)
            }
        )
    } catch(Exception | Error exception) {
        echo "Error - Initialization failed with $exception"
        if (!isCurrentBuildCanceled()) {
            jenkinsUtil.addLabelToNode('BROKEN', env.NODE_NAME)
            echo "Error on HW SCT - $env.NODE_NAME set as BROKEN"
            triggerRecoveryHwSctForBrokenEnv(oamModuleTargets, environmentName)
        }
        throw exception
    }
}

def validateRobotParameters(String tags, String timeout) {
    Integer robotTestTimeout = timeout.toInteger()

    if(tags.size() == 0){
        error 'Robot test tags missing!'
    }

    if(!tags.matches('-i CBTS_ST')){
        echo "Used Robot test tags $tags"
    }

    if(robotTestTimeout < 10 || robotTestTimeout > 60){
        echo "Invalid timeout value given ($robotTestTimeout). Value range (10...60)"
        error 'Robot timeout value is out of range!'
    }
}

def publishLogsToInfluxDb(Map idbCustomData=null, Map idbCustomDataMap=null, String idbCustomPrefix=null) {
    step([$class: 'InfluxDbPublisher',
        customData: idbCustomData,
        customDataMap: idbCustomDataMap,
        customPrefix: idbCustomPrefix,
        target: 'Grafana-InfluxDB'])
}

String execute(Map conf){
    String newTimeStamp
    String errorText = ''
    String shortErrorText = ''

    node(getNodeLabelsToExecuteTest(conf.envParameters)){
        deleteDir()
        unstashScriptsAndSiteConf()
        if(!env.CBTS_ENVIRONMENT_NAME){
            error 'Bts server slave node does not have environment variable CBTS_ENVIRONMENT_NAME set.'
        }
        echo "Executing hw sct phase in cbts $env.CBTS_ENVIRONMENT_NAME environment."
        Map rapConnectionParameters = getRapConnectionParameters()
        Map cbtsHwSctEnvironmentParameters = getCbtsHwSctEnvironmentParameters(env.CBTS_ENVIRONMENT_NAME)

        cbtsHwSctEnvironmentParameters.robotTestParameters.testTimeout = conf.robotTestTimeout
        cbtsHwSctEnvironmentParameters.robotTestParameters.testTags = conf.robotTestTags

        if(jenkinsUtil.doesLabelExistInNode("SKIP_HW_SCT_UE_TESTS",env.NODE_NAME)){
            echo "HW-SCT UE tests disabled!"
            cbtsHwSctEnvironmentParameters.ueTestParameters.testType = "SKIPPED"
        }


        manager.addShortText(cbtsHwSctEnvironmentParameters.robotTestParameters.cbtsName, "grey", "white", "0px", "white")

        Boolean isUeTestExecuted = false
        Boolean isHwSctExecuted = false
        Boolean isPatchSwExecuted = false

        try {
            stage('Initialize & verify') {
                initializeAndVerifyHwSctEnvironments(cbtsHwSctEnvironmentParameters,
                                                    rapConnectionParameters,
                                                    conf.oamModuleTargets,
                                                    env.CBTS_ENVIRONMENT_NAME)
            }
            stage('Patch SW') {
                isPatchSwExecuted = true
                patchOamSwToTarget(conf.oamModuleTargets, cbtsHwSctEnvironmentParameters, env.CBTS_ENVIRONMENT_NAME)
            }
            stage('HW SCT') {
                isHwSctExecuted = true
                newTimeStamp = getVmTimeStamp(cbtsHwSctEnvironmentParameters)
                echo "JournalCtl TimeStamp: $newTimeStamp"
                clearConfigAndRebootVms(cbtsHwSctEnvironmentParameters.vmsConnectionParameters)
                rebootRap(rapConnectionParameters)

                errorText = executeHwSctRobotTestCase(cbtsHwSctEnvironmentParameters.openstackParameters.project,
                                                      cbtsHwSctEnvironmentParameters.vmsConnectionParameters,
                                                      cbtsHwSctEnvironmentParameters.robotTestParameters,
                                                      cbtsHwSctEnvironmentParameters.fsmVersion,
                                                      cbtsHwSctEnvironmentParameters.ueTestParameters)
            }
            stage('UE test') {
                if(currentBuild.resultIsBetterOrEqualTo('SUCCESS')){
                    isUeTestExecuted = true
                    if (cbtsHwSctEnvironmentParameters.ueTestParameters) {
                        errorText = executeUeTest(cbtsHwSctEnvironmentParameters.ueTestParameters)
                    } else {
                        error "No ueTestParameters defined for ${env.CBTS_ENVIRONMENT_NAME}. Skipping UE tests!"
                    }
                } else {
                    echo "UE test skipped due to build state: currentBuild.currentResult = $currentBuild.currentResult"
                }
            }
        } catch(Exception | Error exception){
            // To keep number of stages consistent
            if (!isPatchSwExecuted) {
                addFakeStage('Patch SW')
            }
            if (!isHwSctExecuted) {
                addFakeStage('HW SCT')
            }
            if (!isUeTestExecuted) {
                addFakeStage('UE test')
            }
            echo "Exception occurred: exception=$exception"
            shortErrorText = "$exception"
            if (isCurrentBuildCanceled()) {
                currentBuild.result = 'ABORTED'
            } else if(!currentBuild.currentResult.equals('ABORTED')) {
                currentBuild.result = 'FAILURE'
            }
            throw exception
        } finally {
            stage('Collect logs and do post checks') {
                if (isHwSctExecuted && !isCurrentBuildCanceled()) {
                    String vmErrorText = ''
                    String rapErrorText = ''
                    parallel (
                        "Collect VM logs": {
                            vmErrorText = collectVmLogsAndDoPostCheck(cbtsHwSctEnvironmentParameters.vmsConnectionParameters,
                                                                    newTimeStamp,
                                                                    conf.postChecks,
                                                                    conf.collectSnapshot)
                        },
                        "Collect RAP logs": {
                            rapErrorText = collectRapLogsAndDoPostCheck(rapConnectionParameters, conf.postChecks)
                        }
                    )
                    errorText += vmErrorText
                    errorText += rapErrorText
                }
                publishLogsToInfluxDb(['error_text' : shortErrorText])
            }
        }
        if(conf.waitForManualHwSctAnalyze){
            input message: 'Is HW SCT test result ok?', ok: 'Yes'
        }
    }
    return errorText
}

return this
