def python="/home/ute/.pyenv/shims/python"
def case_home="/home/ute/Downloads"
def Clone_ws(){
	sh """
clone_or_update_ws()
{
	if [ -d "localtest" ]; then
		echo "Folder exists, and need to update! "
		cd localtest
        rm -f QXDM/*.pcap
		rm -f QXDM/*.png
		git pull
	else
		echo "No folder exists, and clone file from gitlab!"
		git clone "https://wrgitlab.int.net.nokia.com/huamixu/localtest.git"		

	fi
    cd ${WORKSPACE}
}

clone_or_update_ws
}

def RunCase(String case_cmd){
	sh """
	echo "runCase"
	echo $case_cmd
	"""
}

def AnalysizeDl(String python,String case_home){
	sh '''
	dllog_analysize(){
		cd localtest/QXDM/
		
		cp -rf $case_home/*.txt  ${WORKSPACE}/localtest/QXDM/Dl_log
		ls Dl_log/
		$python -u UeLogOperaion.py --multilog "true"
		mv dl*.xls  ${WORKSPACE}/
	    #rm -rf Dl_log/*.txt
	    cd ${WORKSPACE}
		#rm -rf *.txt
	}

	

	case_home="/home/ute/Downloads"
	dllog_analysize
	'''
}

def AnalysizeUl(String python,String case_home){
	sh '''
	ullog_analysize(){
		cd localtest/QXDM
		cp -rf $case_home/*.pcap  ${WORKSPACE}/localtest/QXDM/Ul_log/
	    ls Ul_log/
	    echo "cp -rf $case_home/*.pcap ${WORKSPACE}/localtest/QXDM/Ul_log/"
	    cp -rf $case_home/*.txt  ${WORKSPACE}/localtest/QXDM/Ul_log/
		$python -u BipLogOperation.py --configtype $configtype --plot "false" --multilog "true" || echo "Run scripts failed! "
		mv ul*.xls  ${WORKSPACE}/
	    #rm -rf Ul_log/*.txt
	    cd ${WORKSPACE}
	}

	ullog_analysize
	'''
}
pipeline {


	agent {
	    node {
		    label 'QCOM'
		}
	}
    stages {
	    stage("clone_or_update_ws"){

            steps{
            	Clone_ws()
            }
	    }

   	    stage("runDlCase"){

            steps{
            	script{
            		def case_cmd="robot -m dlcase.robot"
            		RunCase(case_cmd)
        		} 
            	
            }
	    }
	    stage("mulitRun"){
			parallel {
				    	stage("AnalysizeDl"){

				            steps{
				            	AnalysizeDl(python,case_home)
				           	 }
					    }
					    stage("runUlCase"){

				            steps{
				            	script{
				            		def case_cmd="robot -m ulcase.robot"
				            		RunCase(case_cmd)
				        		} 
				            	
				            }
					    }
					    
				    } 
	    }

   	    stage("AnalysizeUl"){

            steps{
            	AnalysizeUl(python,case_home)
            	
            }
	    }


    }

    post { 
        always { 
            echo 'I will always say Hello again!'
            archiveArtifacts allowEmptyArchive: true, artifacts: '*.xls'
        }
    }

}
