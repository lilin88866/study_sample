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
