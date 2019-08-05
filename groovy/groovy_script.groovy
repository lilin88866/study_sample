// groovy_script.groovy
#!/usr/bin/env groovy

@Library("l1@28ce3f565edbca092b8ccf3cc715b0eff712334c") _

String gerritServerLocal = env.GLOBAL_GERRIT_SERVER_LOCAL ? "${env.GLOBAL_GERRIT_SERVER_LOCAL}" : 'gerrit.ext.net.nokia.com:29418'

FAILED_STAGES = [:]

import checkGitChanges

interface LocalConst {
    final static Integer quietPeriodFactor = 5
}

pipeline {
    agent none
    options {
        skipDefaultCheckout()
        timeout(activity: true, time: 120, unit: 'MINUTES')
        timestamps()
        buildDiscarder logRotator(daysToKeepStr: '3', artifactDaysToKeepStr: '1', artifactNumToKeepStr: '10')
    }
    stages {
        stage('Parallel pipelines') {
            parallel {

                stage('Run Hw stages') {
                    agent { label 'linux-heavyweight' }
                    steps {
                        script{
                            stage('job86') {
                                script {
                                    try{
                                        runJob('job86')
                                    }
                                    catch(e){
                                        print(e.toString())
                                        if(e.toString() != 'org.jenkinsci.plugins.workflow.steps.FlowInterruptedException'){
                                            addToNotificationList('owners', 'job86')
                                            throw e
                                        }
                                    }
                                    finally{
                                        dir('checkout') {
                                            archiveArtifacts artifacts: 'out', allowEmptyArchive: true
                                        }
                                        cleanWs(notFailBuild: true)
                                    }
                                }
                                
                            }
                            stages = getHWJobs()
                            stages.failFast = false
                            parallel stages
                        }
                    }
                    post {
                        cleanup {
                            cleanWs(notFailBuild: true)
                        }
                    }
                }
                stage('job116: pdcch_ctrl_app_all_debug') {
                    agent { label 'linux-middleweight' }
                    steps {
                        
                        dir('checkout') {
                            stash includes: 'out/valgrind/**/*.xz, out/coverage/*.xz, out/test-report/*.xz, out/logs/pipelines/**/*.json', name: 'job116', allowEmpty: true
                        }
                    }
                    post {
                        always {
                            archiveJobArtifacts()
                        }
                        cleanup {
                            cleanWs(notFailBuild: true)
                        }
                    }
                }
            }
        }
    }
    
}

def getHWJobs() {
        hwSettings = [
        'hw1_post: LTE UL TRX':[ target:'hw1_post', owners:['rendy.huang@nokia-sbell.com'] ],
        'hw3: NR DL SctLite':[ target:'hw3', owners:['andrey.dmitriev@nokia.com'] ],
        // 'hw5: LTE DL TRX CPRI STABLE':[ target:'hw5', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'hw9: LTE DL TRX eCPRI STABLE':[ target:'hw9', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'NrUlTrxHwSct1: NR UL TRX Post':[ target:'NrUlTrxHwSct1', owners:['niklas.sallinen@nokia.com','miika.rajala@nokia.com'] ],
        // 'hw13: FH ECPRI SctLite':[ target:'hw13', owners:['behrouz.jedari@nokia.com'] ],
        // 'hw15_post: LTE UL ecpri TRX Post':[ target:'hw15_post', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'hw16: FH TRX':[ target:'hw16', owners:['nikita.tokalov@nokia.com'] ],
        // 'hw21_post: LTE UL TRX Post':[ target:'hw21_post', owners:['raphael.jean@nokia.com'] ],
        // 'hw24: LTE DL TRX eCPRI FHLoopback STABLE':[ target:'hw24', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'hw26: FH ECPRI STABLE SctLite':[ target:'hw26', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'hw32: TESTABILITY':[ target:'hw32', owners:['qian.lu@nokia-sbell.com'] ],
        // 'hw33: LTE DL TRX TDD CPRI STABLE':[ target:'hw33', owners:['rendy.huang@nokia-sbell.com'] ],
        // 'hw321_post: LTE UL TRX TESTABILITY Post':[ target:'hw321_post', owners:['olivier.muller@nokia.com'] ],
        // 'hw34: LTE UL TRX Post':[ target:'hw34', owners:['rendy.huang@nokia-sbell.com'] ],
    ]
    final def stages = [:]
    hwSettings.each{ jobName, configuration ->
            stages[jobName] = {
                stage(jobName){
                    script {
                        final String target = configuration['target']
                        final def owners = configuration['owners']
                        try{
                            runJob(target)
                        }
                        catch(e){
                            print(e.toString())
                            if(e.toString() != 'org.jenkinsci.plugins.workflow.steps.FlowInterruptedException'){
                                addToNotificationList(owners, jobName)
                                throw e
                            }
                        }
                        finally{
                            dir('checkout') {
                                stash includes: 'out/valgrind/**/*.xz, out/coverage/*.xz, out/test-report/*.xz, out/logs/pipelines/**/*.json', name: target, allowEmpty: false
                            }
                            cleanWs(notFailBuild: true)
                        }
                    }
                }
            }

        }

    return stages
}


def addToNotificationList(owners, stageName) {
    FAILED_STAGES[stageName] = owners
}

def notifyOwnersAboutFailures() {
    echo "Sending report about failures"
    def failedStages = ''
    def owners = []
    FAILED_STAGES.each { stage ->
        failedStages += "${stage.key} : ${stage.value}\n"
        owners += stage.value
    }
    final def mailBody = """Please check the failures in post job - ${env.JOB_NAME}, merged changes ${GERRIT_CHANGE_URL} could lead to the problems.
Link to the build: ${BUILD_URL}
Failed stages [owners]:
${failedStages}
You received this message because you are one of the owners of the failed stages.
If you think, that failures is not related to your stage, please don't ignore and forward this message to the one, who in your opinion is responsible for this.
"""

    recipients = [GERRIT_CHANGE_OWNER_EMAIL] + owners.unique()
    mail(to: recipients.join(','),
        cc: 'mikhail.prudov@nokia.com,artem.bytsin@nokia.com',
        subject: "Failures in post job - ['${env.JOB_NAME}']",
        body: mailBody,
        from: '5G_L1_Jenkins'
    )
}

String getGerritParameters() {
    StringBuilder gerritInfoBuilder = new StringBuilder()

    gerritInfoBuilder.append('Gerrit event information:')
    gerritInfoBuilder.append(System.lineSeparator())
    gerritInfoBuilder.append('================================================================')
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_CHANGE_PRIVATE_STATE=${params.GERRIT_CHANGE_PRIVATE_STATE}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_CHANGE_WIP_STATE=${params.GERRIT_CHANGE_WIP_STATE}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_CHANGE_SUBJECT=${params.GERRIT_CHANGE_SUBJECT}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_CHANGE_COMMIT_MESSAGE=${params.GERRIT_CHANGE_COMMIT_MESSAGE}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_BRANCH=${params.GERRIT_BRANCH}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_TOPIC=${params.GERRIT_TOPIC}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_OLD_TOPIC=${params.GERRIT_OLD_TOPIC}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_TOPIC_CHANGER=${params.GERRIT_TOPIC_CHANGER}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_TOPIC_CHANGER_NAME=${params.GERRIT_TOPIC_CHANGER_NAME}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append("GERRIT_NEWREV=${params.GERRIT_NEWREV}".toString())
    gerritInfoBuilder.append(System.lineSeparator())

    gerritInfoBuilder.append('================================================================')
    gerritInfoBuilder.append(System.lineSeparator())

    return gerritInfoBuilder.toString()
}

def publishReports() {
    final Map stages = [:]

    stages['publish valgrind reports'] = {
        stage('publish valgrind reports') {
            script {
                final def VALGRIND_DIR = 'out/valgrind'

                if (fileExists(VALGRIND_DIR)) {
                    final def foundFiles = sh(script: "ls -1 ${VALGRIND_DIR}", returnStdout: true).split()
                    echo "valgrind reports list: ${foundFiles}"
                    if (foundFiles.size() == 0) {
                        echo('[WARNING]: can\'t find any valgrind archive file')
                    }
                    else {
                        archiveArtifacts artifacts: 'out/valgrind/**/*.xz', allowEmptyArchive: false, fingerprint: true
                        dir('publisher/valgrind') {
                            foundFiles.each { file ->
                                final longFileName = "${WORKSPACE}/checkout/${VALGRIND_DIR}/${file}"
                                sh "tar -xJvf ${longFileName} --strip-components=1"
                            }
                            publishValgrind pattern: '*.memcheck', publishResultsForAbortedBuilds: true, publishResultsForFailedBuilds: true
                        }
                    }
                }
                else {
                    echo("[INFO]: ${VALGRIND_DIR} is absent")
                }
            }
        }
    }

    stages['publish coverage reports'] = {
        stage('publish coverage reports') {
            script {
                final def COVERAGE_DIR = 'out/coverage'

                if (fileExists(COVERAGE_DIR)) {
                    def foundFiles = sh(script: "ls -1 ${COVERAGE_DIR}", returnStdout: true).split()
                    echo "foundFiles: ${foundFiles}"
                    if (foundFiles.size() == 0) {
                        echo('[WARNING]: can\'t find any coverage archive file')
                    }
                    else {
                        archiveArtifacts artifacts: "${COVERAGE_DIR}/**/*.xz", allowEmptyArchive: false, fingerprint: true
                        dir("${COVERAGE_DIR}") {
                            foundFiles.each { file ->
                                final longFileName = "${WORKSPACE}/checkout/${COVERAGE_DIR}/${file}"
                                sh "tar  --transform='flags=r;s|(.+/)+||x;' --transform='flags=r;s|.+[^(.xml)]\$||x' -xvJf ${longFileName}"
                            }
                            cobertura coberturaReportFile: '*.xml', failNoReports: false
                        }
                    }
                }
                else {
                    echo("[INFO]: ${COVERAGE_DIR} is absent")
                }
            }
        }
    }

    stages['publish junit reports'] = {
        stage('publish junit reports') {
            script {
                final def JUNIT_DIR = 'out/test-report'

                if (fileExists(JUNIT_DIR)) {
                    final def foundFiles = sh(script: "ls -1 ${JUNIT_DIR}", returnStdout: true).split()
                    echo "foundFiles: ${foundFiles}"
                    if (foundFiles.size() == 0) {
                        error('Can\'t find any cpputest archive file')
                    }
                    else {
                        archiveArtifacts artifacts: "${JUNIT_DIR}/**/*.xz", allowEmptyArchive: false, fingerprint: true
                        dir("${JUNIT_DIR}") {
                            foundFiles.each { file ->
                                final longFileName = "${WORKSPACE}/checkout/${JUNIT_DIR}/${file}"
                                sh "tar  --transform='flags=r;s|(.+/)+||x;' --transform='flags=r;s|.+[^(.xml)]\$||x' -xvJf ${longFileName}"
                            }
                            sh "ls ./"
                        }
                        junit allowEmptyResults: true, testResults: "${JUNIT_DIR}/*.xml"
                    }
                }
                else {
                    echo("[INFO]: ${JUNIT_DIR} is absent")
                }
            }
        }
    }

    return stages
}

def customCheckout() {
    echo("executing on agent: $NODE_NAME")
    dir('checkout-tool') {
        deleteDir()
        String gerritServerLocal = env.GLOBAL_GERRIT_SERVER_LOCAL ? "${env.GLOBAL_GERRIT_SERVER_LOCAL}" : 'gerrit-mn-essl1.int.net.nokia.com:29418'
        checkout([
            changelog: false,
            poll: false,
            scm: [
                $class: 'GitSCM',
                branches: [[name: '4a6db4930473d1512e6309965cb3a21401190b75']],
                userRemoteConfigs: [[url: "ssh://${gerritServerLocal}/MN/L1/CI/checkout-tool"]],
                extensions: [[ $class: 'CloneOption', reference: '/var/fpwork/checkouttool.git']]
            ],
        ])
    }
    sh label: 'run checkout-tool', script: 'python3 -u checkout-tool/run.py'
}

def runStage(final String stage) {
    customCheckout()
    dir('checkout') {
        sh label: "setup & run: ${stage}", script: "python3 -u tools/ci/run_pipeline.py ${stage}"
    }
}

def runTeardownAndSaveLogs(final String stage) {
    archiveArtifacts artifacts: 'checkout-tool-logs/**/*', allowEmptyArchive: true
    dir('checkout') {
        sh label: "teardown: ${stage}", script: "python3 -u tools/ci/run_pipeline.py --teardown ${stage}"
        archiveArtifacts artifacts: 'out/coverage/*.xz', allowEmptyArchive: true
        archiveArtifacts artifacts: 'out/logs/**/*', allowEmptyArchive: true
    }
}

def runJob(final String job) {
    customCheckout()
    withCredentials([
        usernamePassword(credentialsId: 'ca_cbbci_userpass', usernameVariable: 'ARTIFACTORY_USER',  passwordVariable: 'ARTIFACTORY_PASSWORD'),
        usernamePassword(credentialsId: 'gerrit-account',    usernameVariable: 'GERRIT_USERNAME',   passwordVariable: 'GERRIT_PASSWORD'),
        usernamePassword(credentialsId: 'coverity-account',  usernameVariable: 'COVERITY_USERNAME', passwordVariable: 'COVERITY_PASSWORD'),
    ]) {
        sh label: "setup, run, & teardown: ${job}", script: "JOB_BASE_NAME=${job} python3 -u checkout/ci/entrypoint.py"
    }
}

def archiveJobArtifacts() {
    archiveArtifacts artifacts: 'checkout-tool-logs/**/*', allowEmptyArchive: true
    archiveArtifacts artifacts: 'checkout/out/coverage/*.xz', allowEmptyArchive: true
    archiveArtifacts artifacts: 'checkout/out/logs/**/*', allowEmptyArchive: true
    archiveArtifacts artifacts: 'storage/**/*', allowEmptyArchive: true
}
