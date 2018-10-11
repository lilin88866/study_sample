@Library('mzoam-library@v1.25') _

String getPushEventTriggerJobName(triggeredByMzoamScriptsMergeRequest){
    String jobName = 'push-event-trigger-stub'
    if(triggeredByMzoamScriptsMergeRequest){
        /* @TODO: Change this to push-event-trigger when changes done to support for downstream job of push-event-module-trigger. */
        jobName = 'push-event-trigger-stub'
    }
    return jobName
}

String mapJobParameterToGitlabVariable(String jobParameterName){
    return 'gitlab'+jobParameterName.capitalize()
}

def buildPushEventTriggerJob(Boolean triggeredByMzoamScriptsMergeRequest,
                             Map jobParameters){
    String pushEventTriggerJobName = getPushEventTriggerJobName(triggeredByMzoamScriptsMergeRequest)
    List<StringParameterValue> jobStringParameters = []

    for(def parameter in jenkinsUtil.mapToList(jobParameters)){
        StringParameterValue stringParameterValue = new StringParameterValue(mapJobParameterToGitlabVariable(parameter.key), parameter.value)
        jobStringParameters.add(stringParameterValue)
    }
    build job: pushEventTriggerJobName,
          parameters: jobStringParameters,
          wait: false
}

def addOrReplaceJobParameterValue(String parameterName, String parameterValue){
    List<StringParameterValue> newParameters = []
    StringParameterValue newStringParameterValue = new StringParameterValue(parameterName, parameterValue)
    newParameters.add(newStringParameterValue)

    def build = currentBuild.getRawBuild()
    ParametersAction currentParametersAction = build.getAction(ParametersAction.class)

    ParametersAction newParametersAction = null
    if(currentParametersAction == null){
        /* Job has not parameters defined. */
        newParametersAction = new ParametersAction(newParameters)
    } else {
        newParametersAction = currentParametersAction.createUpdated(newParameters)
    }
    build.addOrReplaceAction(newParametersAction)
}

def changeJobParametersValueBasedOnGitlabParametersValue(Map jobParameters){
    Map envParameters = [:]
    for(def parameter in jenkinsUtil.mapToList(jobParameters)){
        envParameters[parameter.key] = (env[mapJobParameterToGitlabVariable(parameter.key)]) ? env[mapJobParameterToGitlabVariable(parameter.key)] : parameter.value
    }
    for (def parameter in jenkinsUtil.mapToList(envParameters)) {
        echo "parameter.key = $parameter.key , parameter.value = $parameter.value "
        echo "param.$parameter.key = ${params[parameter.key]} before parameter replace"
        addOrReplaceJobParameterValue(parameter.key, parameter.value)
        echo "param.$parameter.key = ${params[parameter.key]} after parameter replace"
    }
}

def setBuildDescription(){
    String buildInfoXml = jenkinsUtil.getDataViaRestXmlApi(env.BUILD_URL)
    String userName = jenkinsUtil.getXmlElementText(buildInfoXml, "userName")
    if(userName != null){
        currentBuild.description = "Started by ${userName}. $currentBuild.description"
    }
    currentBuild.description = "$currentBuild.description ($params.sourceRepoName $params.mergeRequestLastCommit)"
}

timestamps{
    Boolean triggeredByMzoamScriptsMergeRequest = params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST
    Map jobParameters = ['sourceRepoName': params.sourceRepoName,
                         'mergeRequestLastCommit': params.mergeRequestLastCommit,
                         'branch': params.branch,
                         'sourceRepoUrl': params.sourceRepoUrl,
                         'sourceBranch': params.sourceBranch,
                         'targetBranch': params.targetBranch]
    try {
        jenkinsUtil.tryCatchClosure {
            stage ('Init'){
                if(triggeredByMzoamScriptsMergeRequest){
                    updateGitlabCommitStatus name: 'push-event-module-trigger', state: 'running'
                }
                changeJobParametersValueBasedOnGitlabParametersValue(jobParameters)
                setBuildDescription()
                if(!params.targetBranch.equals(params.TARGET_BRANCH)){
                    currentBuild.result = 'FAILURE'
                    error "push-event-module-trigger - Only push event to $params.TARGET_BRANCH branch is allowed. Push triggered to gitlabTargetBranch=$params.targetBranch"
                }
            }
            stage ('Build push event trigger'){
                buildPushEventTriggerJob(triggeredByMzoamScriptsMergeRequest, jobParameters)
            }
        }
    } finally {
        if(triggeredByMzoamScriptsMergeRequest){
            updateGitlabCommitStatus name: 'push-event-module-trigger', state: currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
        }
    }
}
