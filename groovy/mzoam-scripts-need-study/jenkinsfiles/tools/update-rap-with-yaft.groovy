@Library('mzoam-library@v1.25') _

node(TARGET_ENVIRONMENT) {
    deleteDir()
    String zipName = params.RAP_SW_URL.split('/')[-1]
    currentBuild.description = "Updating $params.TARGET_ENVIRONMENT with $zipName."
    timeout(params.TIMEOUT.toInteger()) {
        withCredentials([[$class: 'UsernamePasswordMultiBinding', credentialsId: 'mzoam_ci_svn',
        usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD']]) {
            sh "svn co --trust-server-cert --non-interactive --username $USERNAME --password $PASSWORD https://svne1.access.nsn.com/isource/svnroot/BTS_T_YAFT/trunk ."
        }
        sh "http_proxy=10.158.100.1:8080 wget -nv $params.RAP_SW_URL"
        
        String sshpassCommand = "sshpass -p oZPS0POrRieRtu"
        String sshOptions = "-o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o ServerAliveInterval=30"
        String autohorizationKey = "ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCqj6rBHtMjXndjZyApiMZv4B5TL8KJy6mY1w9AFcsBNybZ2hJZk6Vrnyd291dngS7N/8lIDMs8EE6Zmniho6He3BhfqsJWpaQ4NQxUH3TfVtU8nP6BCVhZ6NEueNvPbGuYtDUPOW2CO1vlUAH/zW2VVVjtQsjd3bg8UyxoGuGxsvJXucGB7APfac+c9afhPedcRfaYqMReGYAl0CAdcc3IRbMCEWVB8OXeL1zvTQ82gDWXnPSrpqaWiSsIhpbkzBpCAHkHKHtnp4AqNubd3HSRIczBr5X411v6lcswO0yBujgXlOB/A0l28CiIoL1utL8N3/51d9ZU7i2PKnbRWrwV toor4nsn"
        String setKeyCommand = "\"echo \\\"$autohorizationKey\\\" > .ssh/authorized_keys\""
        sh "$sshpassCommand ssh $sshOptions toor4nsn@192.168.255.129 $setKeyCommand"
        
        sh "python yaft.py -v -z \$(pwd)/$zipName -i 192.168.255.129"
        
        sleep(2)
        String copySource = "/ffs/stb/$params.RAP_NETWORK_JSON_PATH"
        String copyTarget = "/ffs/run/$params.RAP_NETWORK_JSON_PATH"
        
        sh "$sshpassCommand ssh $sshOptions toor4nsn@192.168.255.129 \"ls -l $copySource;cp $copySource $copyTarget;ls -l $copyTarget\""
    }
    deleteDir()
}
