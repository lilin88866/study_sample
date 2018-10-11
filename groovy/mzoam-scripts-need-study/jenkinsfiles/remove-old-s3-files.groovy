@Library('mzoam-library@v1.25') _

timestamps{
    stage('Remove old S3 files') {
        node(selectJenkinsSlaveNode()){
            checkout scm
            def s3Resources = load 'jenkinsfiles/s3.groovy'
            s3Resources.removeFilesOlderThan(params.S3_STORING_TIME)
        }
    }
}
