node {
	label 'BIG_TESTLINE'
    stage("env_prepare"){
    	echo "env_prepare"

    }

    stage("build"){
	    	parallel linux:{
	    		stage("step1"){
	            echo "2steps"

	        }
	    	},
	    	linux:{
	        
	        stage("step2"){
	        	echo 'Hello World'
	       		build job: 'lilin_jabber_notice', quietPeriod: 4
	       		
	    
		        mail bcc: '', body: '''hi,lilin
		    
		    	br
		    	lilin''', cc: '', from: '', replyTo: '', subject: 'pipeline', to: 'lin.2.li@nokia.com'
		        }
	    	}
	}
    stage("end_collect"){
    	echo "end_collect"
    	copyArtifacts filter: '*', fingerprintArtifacts: true, projectName: 'lilin_jabber_notice', selector: lastSuccessful() 
    }
   
    
}

node {
	label 'BIG_TESTLINE'
    stage("env_prepare1"){
    	echo "env_prepare"
    }
    stage("build1"){
        stage("step11"){
            echo "step1"
        }
        stage("step21"){
        	echo 'Hello World'
       		build job: 'lilin_jabber_notice', quietPeriod: 4
       		
    
        mail bcc: '', body: '''hi,lilin
    
    	br
    	lilin''', cc: '', from: '', replyTo: '', subject: 'pipeline', to: 'lin.2.li@nokia.com'
        }
    }
    stage("end_collect1"){
    	echo "end_collect"
    	copyArtifacts filter: '*', fingerprintArtifacts: true, projectName: 'lilin_jabber_notice', selector: lastSuccessful() 
    }
   
    
}



#!/usr/bin/env groovy

import groovy.json.JsonSlurper

def GERRIT_REFSPEC=""
def GERRIT_BRANCH=""
def GERRIT_PORT="29418"
def GERRIT_CHANGE_NUMBER=""
def GERRIT_PATCHSET_NUMBER=""
def runWs="./checkout/ci/jobs"

pipeline {
    agent { label 'linux-middleweight || linux-heavyweight' }
    options {
        skipDefaultCheckout()
        timeout(activity: true, time: 60, unit: 'MINUTES')
        timestamps()
        buildDiscarder logRotator(artifactDaysToKeepStr: '1', artifactNumToKeepStr: '',
                daysToKeepStr: '2', numToKeepStr: '')
    }

    stages {

        stage('CompileUpstreamJobs') {

            steps {
                script {


                    def tasks = [:]
                    def lableType = 'linux-heavyweight'
                    def allUpStreamJobs = ["job1-1", "job1-2", "job1-3", "job1-4", "job1-5"]

                    print allUpStreamJobs
                    if(allUpStreamJobs.size()> 0) {
                        allUpStreamJobs.each {
                            tasks[it]= {
                                stage(it+"-test"){
                                    node ('linux-heavyweight'){
                                        stage(it){

                                            //agent { label 'linux-heavyweight' }
                                            //step {
                                                print "======================"+it+"=============="
                                            //}
                                            
                                        }
                                        post {
                                                always {
                                                    ptint "nihao"
                                                }
                                                cleanup {
                                                    cleanWs(notFailBuild: true)
                                                }
                                            }

                                    }
                                }
                            }
                        }
                    } else {
                        print "[INFO] no upstream job need to run !"
                    }
                    parallel tasks
                }
            }
        }
    }

    post {
        always {
            echo("clean ws on agent: $NODE_NAME")
            cleanWs(notFailBuild: true)
            print ('Job Validation Completed! ')
        }
    }
}



