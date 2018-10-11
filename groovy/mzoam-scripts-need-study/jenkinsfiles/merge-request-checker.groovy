@Library('mzoam-library@v1.25') _

def checkoutMR() {
    String gitUrl = extractServerFromURL(env.gitlabTargetRepoHttpUrl)
    String credentialsId = gitlabCredentialsMap.getCredentials(gitUrl)

    echo "checkoutMR: $env.gitlabSourceRepoName/$env.gitlabSourceBranch => $env.gitlabTargetBranch"
    withEnv(["thisRepo=$env.gitlabTargetRepoName"]) {
        sh "rm -rf ${thisRepo}"
    }

    jenkinsUtil.retryWithDelay (3, 10) {
        checkout changelog: false, poll: false, scm: [
            $class: 'GitSCM',
            branches: [[name: "$env.gitlabSourceRepoName/$env.gitlabSourceBranch"]],
            doGenerateSubmoduleConfigurations: false,
            extensions: [
                [$class: 'RelativeTargetDirectory', relativeTargetDir: env.gitlabTargetRepoName],
                [$class: 'PreBuildMerge', options: [ mergeRemote: 'origin', mergeTarget: env.gitlabTargetBranch]]
            ],
            submoduleCfg: [],
            userRemoteConfigs: [
                [credentialsId: credentialsId, name: 'origin', url: env.gitlabTargetRepoSshUrl],
                [credentialsId: credentialsId, name: env.gitlabSourceRepoName, url: env.gitlabSourceRepoURL]
            ]
        ]
    }
}

def doGitlabRequest(String url, String httpMode='GET', String privateToken='', Integer expectedStatus) {
    def httpResponse = null

    jenkinsUtil.retryWithDelay(3, 10) {
        httpResponse = httpRequest customHeaders: [[name: 'PRIVATE-TOKEN', value: privateToken]], httpMode: httpMode, url: url
    }

    if(httpResponse.status != expectedStatus) {
        error "unexpected http status $httpResponse.status in $httpMode $url"
    }

    return httpResponse
}

Map getTargetGitlabParametersMap() {
    String gitUrl = extractServerFromURL(env.gitlabTargetRepoHttpUrl)
    String privateToken = gitlabCredentialsMap.getPrivateToken(gitUrl)
    String gitApiUrl = "$gitUrl/api/v4"
    String repo = "$env.gitlabTargetNamespace/$env.gitlabTargetRepoName"

    return [
        gitUrl: gitUrl,
        privateToken: privateToken,
        gitApiUrl: gitApiUrl,
        repo: repo
    ]
}

Map getSourceGitlabParametersMap() {
    String gitUrl = extractServerFromURL(env.gitlabSourceRepoHttpUrl)
    String privateToken = gitlabCredentialsMap.getPrivateToken(gitUrl)
    String gitApiUrl = "$gitUrl/api/v4"
    String repo = "$env.gitlabSourceNamespace/$env.gitlabSourceRepoName"

    return [
        gitUrl: gitUrl,
        privateToken: privateToken,
        gitApiUrl: gitApiUrl,
        repo: repo
    ]
}

def getMRCommitStatuses() {
    Map urlParams = getSourceGitlabParametersMap()
    String mrUrl = "$urlParams.gitApiUrl/projects/${urlParams.repo.replaceAll('/', '%2F')}/repository/commits/$env.gitlabMergeRequestLastCommit/statuses"
    def httpResponse = doGitlabRequest(mrUrl, 'GET', urlParams.privateToken, 200)

    def responseJson = readJSON text: httpResponse.content
    echo "getMRCommitStatuses=$responseJson"

    return responseJson
}

String statusToEmoji(String status) {
    String emoji = ":question:"
    Map statusToEmojiMap = [  "success"  : ":white_check_mark:",
                              "canceled" : ":x:",
                              "pending"  : ":hourglass:",
                              "running"  : ":runner:",
                              "failed"   : ":anguished:" ]

    if(status in statusToEmojiMap) {
        emoji = statusToEmojiMap[status]
    }

    return emoji
}

def checkExecutedPipeLines() {
    def expectedPipelinesList = null
    def commitStatusItem = null
    def commitStatuses = null
    String feedback = ""
    String statusEmoji = null
    Boolean result = true

    stage('PipelineStatusCheck') {
        try {
            checkoutMR()

            if(fileExists("$env.gitlabTargetRepoName/pipelines.json")) {
                expectedPipelinesList = readJSON file: "$env.gitlabTargetRepoName/pipelines.json"
                commitStatuses = getMRCommitStatuses()
            }

            for(pipelineItem in expectedPipelinesList) {
                commitStatusItem = commitStatuses.find { item -> item.name == pipelineItem.name }
                if(commitStatusItem) {
                    if(commitStatusItem.status != 'success') {
                        statusEmoji = statusToEmoji(commitStatusItem.status)
                        echo "pipeline [$pipelineItem.name] => $commitStatusItem.status"
                        feedback += "$statusEmoji pipeline [$pipelineItem.name] status = $commitStatusItem.status<br/>"
                        result = false
                    } else if(pipelineItem.skip_keyword && jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, pipelineItem.skip_keyword)) {
                        echo "pipeline [$pipelineItem.name] has been skipped"
                        feedback += ":exclamation: pipeline [$pipelineItem.name] has been skipped<br/>"
                        result = false
                    } else {
                        echo "pipeline [$pipelineItem.name] PASSED $commitStatusItem.finished_at"
                    }
                } else {
                    echo "pipeline [$pipelineItem.name] not started yet?"
                    feedback += ":warning: pipeline [$pipelineItem.name] missing<br/>"
                    result = false
                }
            }
        } catch(err) {
            result = false
            feedback += ":anguished: unable to process the pipeline statuses<br/>"
            echo "unexpected error in PipelineStatusCheck: [$err]"
        }

        if(result == false && feedback && env.gitlabActionType == "NOTE") {
            /* post this spammy feedback to gitlab only when pipeline check was requested via trigger phrase */
            try {
                postPipelineStatusCheckFailedCommentToGitlab(feedback)
            } catch (err) {
                echo "ignore error from postPipelineStatusCheckFailedCommentToGitlab [$err]"
            }
        }
    }

    return result
}

def getGitlabMrJson() {
    Map urlParams = getTargetGitlabParametersMap()
    String mrUrl = "$urlParams.gitApiUrl/projects/${urlParams.repo.replaceAll('/', '%2F')}/merge_requests/$env.gitlabMergeRequestIid"

    def httpResponse = doGitlabRequest(mrUrl, 'GET', urlParams.privateToken, 200)

    def responseJson = readJSON text: httpResponse.content
    echo "getGitlabMrJson=$responseJson"

    return responseJson
}

def postStatusToGitlab(String pipelineName, String pipelineStatus) {
    Map urlParams = getSourceGitlabParametersMap()
    String encodedPipelineName = URLEncoder.encode(pipelineName, "UTF-8" )
    String mrUrl = "$urlParams.gitApiUrl/projects/${urlParams.repo.replaceAll('/', '%2F')}/statuses/$env.gitlabMergeRequestLastCommit?state=$pipelineStatus&target_url=$env.BUILD_URL&name=$encodedPipelineName"

    doGitlabRequest(mrUrl, 'POST', urlParams.privateToken, 201)
}

def postCommentToGitlab(String comment) {
    Map urlParams = getTargetGitlabParametersMap()
    String encodedComment = URLEncoder.encode(comment, "UTF-8" )
    String mrUrl = "$urlParams.gitApiUrl/projects/${urlParams.repo.replaceAll('/', '%2F')}/merge_requests/$env.gitlabMergeRequestIid/notes?body=$encodedComment"

    doGitlabRequest(mrUrl, 'POST', urlParams.privateToken, 201)
}

def postErrorMessageToGitlab(String msg) {
    String comment = ":anguished: " + msg + "<br/>"

    postCommentToGitlab(comment)
}

def postUpvoteCheckFailedCommentToGitlab(Integer upvotesNeeded, Integer downVotes) {
    String comment = "**$upvotesNeeded upvotes** [:thumbsup:] from reviewers are needed to pass the MR 'merge-request-checker' pipeline<br/>"

    if(downVotes > 0) {
        comment = "**'merge-request-checker' pipeline will not pass while there are downvotes [:thumbsdown:]** from reviewers<br/>"
    }

    comment += "You can enter comment **Jenkins check MR status** here to re-evaluate the pipeline status<br/>"
    comment += "See the [MZOAM CI FAQ](https://confluence.int.net.nokia.com/display/MANO/MZ+OAM+CI+FAQ) for more information"

    postCommentToGitlab(comment)
}

def postPipelineStatusCheckFailedCommentToGitlab(String pipelineFeedback) {
    String comment = pipelineFeedback + "All pipelines defined for the tested module need to have been executed successfully<br/>"

    comment += "**'merge-request-checker'** pipeline will not pass while there are missing/failed pipeline jobs<br/>"
    comment += "You can enter comment **Jenkins check MR status** here to re-evaluate the pipeline status<br/>"
    comment += "See the [MZOAM CI FAQ](https://confluence.int.net.nokia.com/display/MANO/MZ+OAM+CI+FAQ) for more information"

    postCommentToGitlab(comment)
}

def postChecksWereBypassedCommentToGitlab(String reason) {
    String comment = ":warning: merge request acceptance criteria check was bypassed<br/>"
    comment += "_Reason for skipping check should be in accordance with instructions given in [MZOAM CI FAQ](https://confluence.int.net.nokia.com/display/MANO/MZ+OAM+CI+FAQ)_<br/>"
    comment += "Reason given: **$reason**<br/>"

    postCommentToGitlab(comment)
}

Boolean allowBypassOfPipelineCheck() {
    String bypassChecksPhrase = "SKIP_PIPELINE_CHECK"
    Boolean result = false

    if(env.SKIP_PIPELINE_CHECK_PHRASE) {
        bypassChecksPhrase = env.SKIP_PIPELINE_CHECK_PHRASE
    }

    if (jenkinsUtil.isKeywordInDescription(env.gitlabMergeRequestDescription, bypassChecksPhrase)) {
        String reason = jenkinsUtil.getKeywordValueFromDescription(env.gitlabMergeRequestDescription, bypassChecksPhrase)
        if(reason && reason.length() > 3) {
            echo "MR pipeline allowed to pass without normal pipeline criteria checks"
            try {
                postChecksWereBypassedCommentToGitlab(reason)
            } catch(err) {
                /* this gitlab comment is not essential, no need to fail the pipeline */
                echo "WARNING: could not post comment to gitlab, err=$err"
            }

            result = true
        } else {
            echo "valid reason for using $bypassChecksPhrase not given, tag ignored"
            try {
                postErrorMessageToGitlab("valid reason for using $bypassChecksPhrase not found in MR description")
            } catch (err) {
                echo "ignoring unexpected error from postErrorMessageToGitlab ($err)"
            }
        }
    }

    return result
}

Boolean checkUpvotes(mr) {
    Boolean result = true
    Integer upvotesNeeded = 2

    stage('checkUpvotes') {
        if(env.MR_UPVOTES_NEEDED) {
            upvotesNeeded = env.MR_UPVOTES_NEEDED.toInteger()
        }

        if(mr.upvotes < upvotesNeeded || mr.downvotes > 0) {
            echo "checkUpvotes: upvotes=$mr.upvotes downvotes=$mr.downvotes (need $upvotesNeeded upvotes)"
            postUpvoteCheckFailedCommentToGitlab(upvotesNeeded, mr.downvotes)
            result = false
        }
    }

    return result
}

Boolean runAcceptanceCriteriaChecks() {
    Boolean upvoteCheckResult = false
    Boolean pipelineStatusCheckResult = false
    def mrJson = getGitlabMrJson()

    upvoteCheckResult = checkUpvotes(mrJson)
    if(upvoteCheckResult) {
        // check pipelines only when upvotes check succeeds to minimize
        // the times needed to checkout the MR from gitlab
        pipelineStatusCheckResult = checkExecutedPipeLines()
    }

    return upvoteCheckResult && pipelineStatusCheckResult
}

timestamps {
    node('master') {
        String pipelineStatus = 'failed'

        postStatusToGitlab('merge-request-checker', 'running')

        try {
            if(allowBypassOfPipelineCheck()) {
                pipelineStatus = 'success'
            } else if(runAcceptanceCriteriaChecks()) {
                pipelineStatus = 'success'
            } else {
                pipelineStatus = 'failed'
            }
        } finally {
            if(pipelineStatus.equals('failed')) {
                currentBuild.result = 'UNSTABLE'
            }

            postStatusToGitlab('merge-request-checker', pipelineStatus)
        }
    }
}
