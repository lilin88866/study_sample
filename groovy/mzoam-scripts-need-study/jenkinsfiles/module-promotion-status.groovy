@Library('mzoam-library@v1.25') _

Boolean isModulePromotionNeeded(String tagName, String moduleName, String branchName, String commitIdentifier){
    Boolean isPromotionNeeded = false

    echo "isModulePromotionNeeded: moduleName=${moduleName}, commitIdentifier=${commitIdentifier}"
    dir(moduleName){
        if(params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
            checkout scm
        } else {
            jenkinsBuildStep.checkoutGitBranch(moduleName, '', '', commitIdentifier)
        }
        echo "Check if tag ${tagName} exist for module ${moduleName}."
        if(gitUtil.doesTagExist(tagName)){
            echo "Tag ${tagName} exist, next check if tag exists for commit identifier."
            if(!gitUtil.doesTagExistForCommitIdentifier(tagName, commitIdentifier)){
                echo "Tag ${tagName} does not exists for commit identifier, promotion is needed."
                isPromotionNeeded = true
            } else {
                echo "Tag ${tagName} exists for commit identifier, promotion is not needed."
            }
        } else {
            echo "Tag ${tagName} does not exist, promotion is needed."
            isPromotionNeeded = true
        }
    }
    return isPromotionNeeded
}

// TODO: Move to library as common handler
def handleMr(body) {
    if (params.TRIGGERED_BY_MZOAM_SCRIPTS_MERGE_REQUEST) {
        try{
            jenkinsUtil.tryCatchClosure {
                gitlabCommitStatus(name: 'module-promotion-status') {
                    body()
                }
            }
        } finally {
            /* Update current build result to gitlab commit status which may have changed during exception handling. */
            updateGitlabCommitStatus name: 'module-promotion-status', state: currentBuild.resultIsBetterOrEqualTo('SUCCESS') ? 'success' : 'failed'
        }
    } else {
        body()
    }
}

timestamps{
    handleMr {
        String moduleName = params.MODULE_NAME
        String branchName = params.BRANCH_NAME
        String tagName    = params.PROMOTION_TAG_NAME
        stage('PromotionCheck'){
            node('node-js-docker-reuse'){
                deleteDir()
                sh 'env'
                String commitIdentifier = gitUtil.getModuleBranchLastCommitIdentifier(moduleName, branchName)
                if(isModulePromotionNeeded(tagName, moduleName, branchName, commitIdentifier)){
                    currentBuild.result = 'UNSTABLE'
                }
            }
        }
    }
}
