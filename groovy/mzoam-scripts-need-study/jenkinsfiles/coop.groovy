import groovy.json.*

def stashCoopScripts() {
    stash includes: 'coop/**', name: 'coop-scripts'
}

def unstashCoopScripts() {
    unstash 'coop-scripts'
}

// Converts Jenkins buildResult to format that Coop uses.
// New results like Aborted might be added later.
// Now everything but SUCCESS is treated as a failed build.
String convertBuildResultFromJenkinsToCoop(String buildResult) {
    String coopBuildResult = ""
    if(buildResult == "SUCCESS"){
        coopBuildResult = "PASS"
    }
    else{
        coopBuildResult = "FAIL"
    }
    return coopBuildResult
}

// NEEDS TO BE CALLED INSIDE A NODE!
def postCommitDataToCoop(String coopUrl, String gitRepoName, String gitRepoUrl, String gitRepoBranch){
    dir('coop-scripts') {
        unstashCoopScripts()
        sh """
        python coop/send_commit.py --component ${gitRepoName} \
                                   --repo ${gitRepoUrl} \
                                   --branch ${gitRepoBranch} \
                                   --coop_url ${coopUrl}
        """
    }
}

// NEEDS TO BE CALLED INSIDE A NODE!
def promoteComponentToCoop(String component, String hash, String coopUrl){
    dir('coop-scripts') {
        unstashCoopScripts()
        sh """ \
        python3 coop/send_promotion.py --component ${component} --revision ${hash} --coop_url ${coopUrl}
        """
    }
}

// NEEDS TO BE CALLED INSIDE A NODE!
def postTestDataToCoop(Map testData, String revision, String sc){
    dir('coop-scripts') {
        unstashCoopScripts()
        // Coop has different values for build results than jenkins
        String buildResult = convertBuildResultFromJenkinsToCoop(testData.buildResult)
        sh """ \
            python3 coop/send_test.py --component ${sc} \
                                     --revision ${revision} \
                                     --test_url ${testData.testUrl} \
                                     --start_time  ${testData.testStartTime} \
                                     --end_time ${testData.testEndTime} \
                                     --test_result ${buildResult} \
                                     --test_type ${testData.testType} \
                                     --coop_url ${testData.coopUrl}
           """
    }
}

// NEEDS TO BE CALLED INSIDE A NODE!
def postCiBuildDataToCoop(Map ciBuildData){
    dir('coop-scripts') {
        unstashCoopScripts()

        // Write to a file so the python scripts can use the file.
        // NOTE: readJson and writeJson could be used here too. Could change in later commits.
        def json = JsonOutput.toJson(ciBuildData.buildComponentData)
        json = JsonOutput.prettyPrint(json)
        writeFile file: ciBuildData.buildComponentFileName, text: json

        sh """ \
        python3 coop/send_ci_build.py --build_components_json_file ${ciBuildData.buildComponentFileName} \
                                     --build_result ${ciBuildData.result} \
                                     --build_id ${ciBuildData.buildId} \
                                     --start_time ${ciBuildData.buildStartTime} \
                                     --end_time ${ciBuildData.buildEndTime} \
                                     --releasenote_url ${ciBuildData.releasenoteUrl} \
                                     --build_url ${ciBuildData.buildUrl} \
                                     --ecl_url ${ciBuildData.eclUrl} \
                                     --coop_url ${ciBuildData.coopUrl} \
                                     --email ${ciBuildData.providerEmail} \
                                     --branch ${ciBuildData.targetBranch}
        """
    }
}

return this
