pipeline {
    //agent any

    environment { 
        CC = 'clang'
    }

	agent {
	    node {
	        label 'BIG_TESTLINE'
	        customWorkspace '/some/other/path'
	    }
	}

    options {
        timeout(time: 1, unit: 'HOURS') 
    }

    //tools { 
        //maven 'apache-maven-3.0.1' 
        //maven 'null'
        //'null'
	//}

    parameters {
        string(name: 'PERSON', defaultValue: 'Mr Jenkins', description: 'Who should I say hello to?')
    }

	//triggers {
    //    cron('H 4/* 0 0 1-5')
    //}

    stages {
        stage('Example Build') {
    	    environment {
		        AN_ACCESS_KEY = credentials('TEST')
		    }
            steps {
                echo 'Hello World'
            }
        }

        stage('Example Deploy') {
            when {
                expression { PERSON ==~ /(production|staging)/ }
                anyOf {
                    environment name: 'DEPLOY_TO', value: 'production'
                    environment name: 'DEPLOY_TO', value: 'staging'
                }
            }
            steps {
                echo 'Deploying'
            }
        }

		stage('Example') {
            steps {
                echo 'Hello World'

                script {
                    def browsers = ['chrome', 'firefox']
                    for (int i = 0; i < browsers.size(); ++i) {
                        echo "Testing the ${browsers[i]} browser"
                    }
                }
            }
        }

		stage('Example1') {
            steps {
                script { 
        	        if (env.lable == 'master') {
        	            echo 'I only execute on the master branch'
        	        } else {
        	            echo 'I execute elsewhere'
        	        }
                }
            }
	    }

    }

    post { 
        always { 
            echo 'I will always say Hello again!'
        }
    }
}


results
[Pipeline] node
Running on eecloud_10.109.2.222 in /home/ute/jenkins/workspace/BIG_TESTLINE_lilin_pipeline_test
[Pipeline] {
[Pipeline] ws
Running in /some/other/path
[Pipeline] {
[Pipeline] withEnv
[Pipeline] {
[Pipeline] timeout
Timeout set to expire in 1 hr 0 min
[Pipeline] {
[Pipeline] stage
[Pipeline] { (Example Build)
[Pipeline] }
[Pipeline] // stage
[Pipeline] stage
[Pipeline] { (Example Deploy)
Stage 'Example Deploy' skipped due to earlier failure(s)
[Pipeline] }
[Pipeline] // stage
[Pipeline] stage
[Pipeline] { (Example)
Stage 'Example' skipped due to earlier failure(s)
[Pipeline] }
[Pipeline] // stage
[Pipeline] stage
[Pipeline] { (Example1)
Stage 'Example1' skipped due to earlier failure(s)
[Pipeline] }
[Pipeline] // stage
[Pipeline] stage
[Pipeline] { (Declarative: Post Actions)
[Pipeline] echo
I will always say Hello again!
[Pipeline] }
[Pipeline] // stage
[Pipeline] }
[Pipeline] // timeout
[Pipeline] }
[Pipeline] // withEnv
[Pipeline] }
[Pipeline] // ws
[Pipeline] }
[Pipeline] // node
[Pipeline] End of Pipeline
[BFA] Scanning build for known causes...
[BFA] No failure causes found
[BFA] Done. 0s