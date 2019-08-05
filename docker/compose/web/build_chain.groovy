#!/usr/bin/env groovy

def gitCloneBuildchain() {
    sh '''#!/bin/bash
    git clone https://${CA_CBBCI_USR}:"${CA_CBBCI_PSW}"@gitlabe2.ext.net.nokia.com/ulysse-devops-framework/build-chain.git
    '''
}

def whatIsToBeUpdated() {
    sh '''#!/bin/bash
    git clone https://${CA_CBBCI_USR}:"${CA_CBBCI_PSW}"@gerrit.ext.net.nokia.com/gerrit/MN/L1/l1sw
    cd l1sw
    git log -10 --pretty=format:"%H" --simplify-merges > ${WORKSPACE}/commits.txt
    while IFS= read commit
    do
        git diff-tree --no-commit-id --name-status -r ${commit} > ${WORKSPACE}/changes.txt
        if [ -s ${WORKSPACE}/changes.txt ]; then
            break
        fi
    done < "${WORKSPACE}/commits.txt"
    if [ "$FORCE_ASIM" == "true" ]; then
        echo "yes" > ${WORKSPACE}/asim.txt
    else
        echo "no" > ${WORKSPACE}/asim.txt
    fi
    if [ "$FORCE_LOKI" == "true" ]; then
        echo "yes" > ${WORKSPACE}/loki.txt
    else
        echo "no" > ${WORKSPACE}/loki.txt
    fi
    if [ "$FORCE_UPDEV" == "true" ]; then
        echo "yes" > ${WORKSPACE}/updev.txt
    else
        echo "no" > ${WORKSPACE}/updev.txt
    fi
    while IFS= read change
    do
        if [ "$change" != "" ]; then
            if [[ $change =~ "tools/asim/packer" ]] || [[ $change =~ "tools/env/asim.sh" ]]; then
                echo "yes" > ${WORKSPACE}/asim.txt
            fi
            if [[ $change =~ "tools/updev/packer" ]] || [[ $change =~ "tools/env/updev-dev.sh" ]] || [[ $change =~ "tools/env/updev-matlab-2014b.sh" ]]; then
                echo "yes" > ${WORKSPACE}/loki.txt
            fi
            if [[ $change =~ "tools/env/updev-dev.sh" ]]; then
                echo "yes" > ${WORKSPACE}/updev.txt
            fi
        fi
    done < "${WORKSPACE}/changes.txt"
    '''
    script {
        env.ASIM = sh(returnStdout: true, script: 'cat ${WORKSPACE}/asim.txt').trim()
        env.LOKI = sh(returnStdout: true, script: 'cat ${WORKSPACE}/loki.txt').trim()
        env.UPDEV = sh(returnStdout: true, script: 'cat ${WORKSPACE}/updev.txt').trim()
    }
}

def cleanupUpdev() {
    sh '''#!/bin/bash
    cat << 'EOF' > ${WORKSPACE}/cleanupUpdev.sh
#!/bin/bash
filters=""
for arg
do
    filters="${filters} --filter='label=com.nokia.build.mn/l1/l1sw/updev.git_version!=${arg}'"
done
cmd='( if [[ "$(hostname -f)" =~ .*-loki\\..* ]] || [[ "$(hostname -f)" =~ .*\\.loki-.* ]]; then docker image prune -a -f '
cmd+="$filters; fi )&"
echo $cmd
salt i-*-updev cmd.run "$cmd"
EOF
    scp -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${WORKSPACE}/cleanupUpdev.sh ${SALTMASTER}:/tmp/.
    ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} chmod 777 /tmp/cleanupUpdev.sh

    source ${WORKSPACE}/l1sw/tools/env/updev-dev.sh
    tag1=`echo $L1SW_UPDEV_IMAGE | cut -d':' -f2`
    source ${WORKSPACE}/l1sw/tools/env/updev-dev.sh
    tag2=`echo $L1SW_UPDEV_IMAGE | cut -d':' -f2`

    ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} /tmp/cleanupUpdev.sh $tag1 $tag2
    '''
}

def updateUpdev() {
    sh '''#!/bin/bash
    cat << 'EOF' > ${WORKSPACE}/dockerPull.sh
#!/bin/bash
container=$1
cmd='( if [[ "$(hostname -f)" =~ .*-loki\\..* ]] || [[ "$(hostname -f)" =~ .*\\.loki-.* ]]; then docker pull '
cmd+="$container; fi )&"
echo $cmd
salt i-*-updev cmd.run "$cmd"
EOF
    scp -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${WORKSPACE}/dockerPull.sh ${SALTMASTER}:/tmp/.
    ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} chmod 777 /tmp/dockerPull.sh

    source ${WORKSPACE}/l1sw/tools/env/updev-dev.sh
    ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} /tmp/dockerPull.sh $L1SW_UPDEV_IMAGE

    # The promotion of the container l1sw-env will be into ${WORKSPACE}/l1sw/tools/env/updev-dev.sh with a new environment variable $L1SW_ENV_IMAGE
    if [ "$L1SW_ENV_IMAGE" != "" ]; then
        ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} /tmp/dockerPull.sh $L1SW_ENV_IMAGE
    fi

    source ${WORKSPACE}/l1sw/tools/env/updev-dev.sh
    ssh -o UserKnownHostsFile=/dev/null -o StrictHostKeyChecking=no  -i ${UPCD_ESCLOR87_PEM} ${SALTMASTER} /tmp/dockerPull.sh $L1SW_UPDEV_IMAGE
    '''
}

pipeline {
    agent {
        label "starter"
    }
    options {
        timestamps()
        timeout(time: 180, unit: 'MINUTES')
        skipDefaultCheckout()
        buildDiscarder(logRotator(numToKeepStr: '30', artifactNumToKeepStr: '30'))
    }
    environment {
        CA_CBBCI = credentials("ca_cbbci")
        UPCD_ESCLOR87_PEM = credentials("upcd_esclor87_pem")
        SALTMASTER = "root@upmaster.eecloud.dynamic.nsn-net.net"
    }
    triggers {
        gerrit(
            gerritProjects: [[
                compareType: 'PLAIN',
                pattern    : 'MN/L1/l1sw',
                branches   : [
                    [
                        compareType: 'PLAIN',
                        pattern    : 'master'
                    ]
                ]
            ]],
            triggerOnEvents: [[
                $class              : 'PluginChangeMergedEvent',
                excludeDrafts       : true,
                excludeTrivialRebase: false,
                excludeNoCodeChange : false
            ]],
            silentMode: true
        )
    }
    parameters {
        booleanParam(name: 'FORCE_ASIM', defaultValue: false, description: 'If true, ASIM image is forced to be created')
        booleanParam(name: 'FORCE_LOKI', defaultValue: false, description: 'If true, LOKI image is forced to be created')
        booleanParam(name: 'FORCE_UPDEV', defaultValue: false, description: 'If true, Docker pull is forced on UPDEVs')
    }
    stages {
        stage('get updates') {
            steps {
                deleteDir()
                whatIsToBeUpdated()
                gitCloneBuildchain()
                dir('build-chain/loki') {
                    jobDsl targets: '*.groovy', lookupStrategy: 'SEED_JOB',
                            removedJobAction: 'DELETE', removedViewAction: 'DELETE',
                            unstableOnDeprecation: true
                }
            }
        }
        stage('update') {
            parallel {
                stage('asim') {
                    when {
                        environment name: 'ASIM', value: 'yes'
                    }
                    steps {
                        script {
                            build job: "packer", parameters: [
                                string(name: 'GIT', value: 'https://gerrit.ext.net.nokia.com/gerrit/MN/L1/l1sw'),
                                string(name: 'PATH2PACKER', value: 'tools/asim/packer'),
                                string(name: 'CREDENTIAL', value: 'ca_cbbci')
                            ]
                        }
                    }
                }
                stage('loki') {
                    when {
                        environment name: 'LOKI', value: 'yes'
                    }
                    steps {
                        script {
                            build job: "packer", parameters: [
                                string(name: 'GIT', value: 'https://gerrit.ext.net.nokia.com/gerrit/MN/L1/l1sw'),
                                string(name: 'PATH2PACKER', value: 'tools/updev/packer'),
                                string(name: 'CREDENTIAL', value: 'ca_cbbci')
                            ]
                        }
                    }
                }
                stage('updev') {
                    when {
                        environment name: 'UPDEV', value: 'yes'
                    }
                    steps {
                        cleanupUpdev()
                        updateUpdev()
                    }
                }
            }
        }
    }
}