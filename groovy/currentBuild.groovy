pipeline {
  agent any

  stages {
        stage("GetCaseNameList"){

            steps{
                script{
                  def sendmailto = currentBuild.getBuildCauses()[0].userName
                  echo sendmailto

                  build job: 'lilin_pipeline_build', parameters: [string(name: 'BUILD_NUMBER', value: BUILD_NUMBER), string(name: 'RpccReports', value: '/ephemeral/JenkinsSlave/phyrxciman/simulationSkyDrive/LfSwRpcc/RpccValidationMaster/RpccReports'), string(name: 'PATH_5GMAX', value: PATH_5GMAX), string(name: 'TRIGGER_USER', value: sendmailto)]
                   

                }
            } 
        }
  }
}