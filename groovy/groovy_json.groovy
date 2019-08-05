//groovy_json.groovy
import groovy.json.JsonSlurper
def testgroovy(){
def jsonSlurper = new JsonSlurper()
def jsonObj = jsonSlurper.parseText '''
{
    "artifacts-deploy": {
    "artifactory-url": "$auto",
    "repository": "l1sw-local/ci/logs",
    "fail-job-if-error": true
    },
    "run-condition": {
        "enabled": true,
        "commit-changes": {
            "pattern-files": [
                "ci/changes-patterns/09-lte-dl-lighttrxhost-patterns.json",
                "ci/changes-patterns/01-common-patterns.json"
            ],
            "patterns": [
                "${lte-dl-lighttrxhost-common}",
                "${l1sw-lte-dl-common}"
            ]
        }
    }
}
'''
def jobName="output.json"
writeJSON file: 'output.json', json: jsonObj, pretty: 4
jobcontet = readFile(jobName)
jsonObj = readJSON text: jobcontet
if (jsonObj.has("run-condition") && jsonObj["run-condition"]["enabled"]){
	print(jsonObj["run-condition"]["enabled"])
	jsonObj["run-condition"]["enabled"]="false-test"
	print(jsonObj["run-condition"]["enabled"])
}


}


pipeline {
    agent { label 'linux-middleweight' }
    stages {
        stage('testgroovy') {
            steps {
                script {
                    testgroovy()
                }
            }
        }
    }
}