pipeline {
    //agent any
    sh "wget env.BUILD_URL/api/xml"
    xmlData = readFile "xml"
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