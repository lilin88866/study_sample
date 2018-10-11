@Library('mzoam-library@v1.25') _

Map getResourcesAndStash() {
    Map resources = [:]
    node('master') {
        retry(3){
            checkout scm
        }
        sh 'git clean -fdx' // Faster than deleteDir, removes all files not in git
        resources.hwSct = load 'jenkinsfiles/hw-sct.groovy'
    }
    resources.hwSct.init()
    return resources
}

Map resources
stage('Checkout') {
    resources = getResourcesAndStash()
}
stage('Collect logs') {
    node(params.HW_SCT_BTS_ID){
        deleteDir()
        resources.hwSct.unstashScriptsAndSiteConf()
        parallel (
            "Collect VM logs": {
                resources.hwSct.collectVmLogs(resources.hwSct.getCbtsHwSctEnvironmentParameters(env.CBTS_ENVIRONMENT_NAME).vmsConnectionParameters)
            },
            "Collect RAP logs": {
                resources.hwSct.collectRapLogs(resources.hwSct.getRapConnectionParameters())
            }
        )
    }
}
