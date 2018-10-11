@Library('mzoam-library@v1.25') _

def rebaseModule(String module, String branch, String rebaseTargetBranch) {
    deleteDir()
    String emailSubject = "$JOB_NAME FAILED"
    String emailBody = "Check details from $BUILD_URL"
    String emailReceiver = params.DEFAULT_EMAIL
    try {
        def repoUrl = gitlabBaseRepo.getBaseRepo(module)
        def credentialsId = gitlabBaseRepo.getCredentials(module)
        git branch: branch, credentialsId: credentialsId, poll: false, url: repoUrl
        try {
            sh "git rebase origin/$rebaseTargetBranch"
        } catch (Exception | Error exception) {
            String diffOutput = sh returnStdout: true, script: "git diff"
            emailSubject = "Automatic rebase of $module branch $branch to $rebaseTargetBranch FAILED"
            emailBody += "\n\nFollowing conflicts need to be solved manually:\n\n$diffOutput"

            // Find the email of the commit which causes the conflict
            String authorEmail = sh returnStdout: true,
                                    script: 'git log -1 --format="%ae" $(< .git/rebase-apply/original-commit)'
            emailReceiver += " $authorEmail"

            throw exception
        }
        sshagent([credentialsId]) {
            sh "git push origin $branch -f"
        }
    } catch (Exception | Error exception) {
        emailext body: emailBody, subject: emailSubject, to: emailReceiver
        throw exception
    }
}

node('node-js-docker-reuse'){
    stage("Rebase") {
        rebaseModule(params.MODULE, params.BRANCH, params.REBASE_TARGET_BRANCH)
    }
}
