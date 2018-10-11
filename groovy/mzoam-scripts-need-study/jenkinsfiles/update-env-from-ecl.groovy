@Library('mzoam-library@v1.25') _

Map getEclProperties() {
    copyArtifacts filter: 'ECL, ECL_info.txt', projectName: 'ECL-trigger',
                    selector: upstream(allowUpstreamDependencies: false,
                    fallbackToLastSuccessful: true,
                    upstreamFilterStrategy: 'UseGlobalSetting')
    Map eclProps = readProperties file: 'ECL'
    Map eclInfoProps = readProperties file: 'ECL_info.txt'
    eclProps << eclInfoProps
    echo "ECL properties: $eclProps"
    return eclProps
}

def updateEnv(Map eclProps, String envFile, String branch) {
    def repoUrl = gitlabBaseRepo.getBaseRepo('env')
    def credentialsId = gitlabBaseRepo.getCredentials('env')
    git branch: branch, credentialsId: credentialsId, poll: false, url: repoUrl
    sh """
        cat $envFile
        sed -i 's/ENV_PSREL1603_PS_REL=.*/ENV_PSREL1603_PS_REL=$eclProps.ECL_PS_REL/' $envFile
        sed -i 's/ENV_PSLFS1603_PS_LFS_REL=.*/ENV_PSLFS1603_PS_LFS_REL=$eclProps.ECL_LFS_REL/' $envFile
        sed -i 's/ENV_RCP_BB3=.*/ENV_RCP_BB3=$eclProps.ECL_RCP/' $envFile
        sed -i 's/ENV_RCP_BB2=.*/ENV_RCP_BB2=$eclProps.ECL_RCP/' $envFile
        git diff
    """
    String changesToCommit = sh returnStdout: true, script: 'git status --porcelain'
    if (changesToCommit?.trim()) {
        sh """
            git add $envFile
            git commit -m'Automatic update from ECL $eclProps.URL@$eclProps.REVISION'
        """
        sshagent([credentialsId]) {
            sh "git push origin $branch"
        }
    } else {
        echo "Nothing to commit"
    }
}

node(selectJenkinsSlaveNode()) {
    Map eclProps = [:]
    stage("Checkout") {
        eclProps = getEclProperties()
    }
    stage('Update env') {
        updateEnv(eclProps, 'env-config.d/ENV', params.ENV_BRANCH)
    }
}
