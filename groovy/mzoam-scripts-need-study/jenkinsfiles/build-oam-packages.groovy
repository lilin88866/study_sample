def s3Resources

def init() {
    String directory='.'
    if (fileExists('mzoam-scripts')) {
        directory = 'mzoam-scripts'
    }
    dir(directory) {
        stash includes: 'scripts/**', name: 'mzoam-scripts'
        s3Resources = load 'jenkinsfiles/s3.groovy'
    }
}

def unstashScripts() {
    unstash 'mzoam-scripts'
}

// TODO: Check if suitable function is already in workflowlib
def checkoutBaseModule(String moduleName, String branch, String directoryName) {
    def thisRepo = gitlabBaseRepo.getBaseRepo(moduleName)
    def credentialsId = gitlabBaseRepo.getCredentials(moduleName)

    echo "Checking out module ${moduleName} from repository ${thisRepo}, ${branch} to ${directoryName}"
    retry (3) {
        checkout poll: false, scm:
           [$class: 'GitSCM',
           branches: [[name: branch]],
           doGenerateSubmoduleConfigurations: false,
           extensions:
               [[$class: 'RelativeTargetDirectory', relativeTargetDir: directoryName]],
               submoduleCfg: [], userRemoteConfigs: [[credentialsId: credentialsId, url: thisRepo]]]
    }
}

def stashEnvFromHash(String envHashId) {
    String realEnvHashId = gitUtil.getHashIdForRemoteBranch('env', envHashId)
    checkoutBaseModule('env', realEnvHashId, 'env')
    stash includes: 'env/**', name: 'env'
}

String stashEnvFromHashAndReturnEclUrl(String envHashId) {
    stashEnvFromHash(envHashId)
    Map envProps = readProperties file: 'env/env-config.d/ENV'
    return "$envProps.ENV_ECL_URL@$envProps.ENV_ECL_REVISION"
}

def unstashEnv() {
    unstash 'env'
}

def buildNodeJsBinaryForDocker(String directoryName) {
    try {
        dir(directoryName) {
            sh 'buildscript/node-js/run binary > node-js-docker-build.log 2>&1'
        }
    } finally {
        archiveArtifacts "$directoryName/node-js-docker-build.log, $directoryName/node-*.tar.gz"
    }
}

def stashNodeJsBinaryForDocker(String directoryName) {
    dir(directoryName) {
        stash  includes: "node-*.tar.gz", name: 'node-js-docker'
    }
}

def buildAndStashNodeJsForDocker(Boolean useBinaryCache, String nodeJsHashId) {
    String realNodeJsHashId = gitUtil.getHashIdForRemoteBranch('node-js', nodeJsHashId)
    String directoryName = 'node-js-docker'
    String s3Path = "s3://cbts-mzoamci-bin/node-js/$realNodeJsHashId/docker"
    if(useBinaryCache && s3Resources.getModule(s3Path, directoryName)) {
        echo "Node.js binary for $realNodeJsHashId found from S3 cache"
    } else {
        checkoutBaseModule('node-js', realNodeJsHashId, directoryName)
        buildNodeJsBinaryForDocker(directoryName)
        if (useBinaryCache) {
            s3Resources.putModule("$directoryName/node-*.tar.gz", s3Path)
        }
    }
    stashNodeJsBinaryForDocker(directoryName)
}

def installNodeJsBinaryToDocker(String moduleName) {
    if(isModuleWhichUsesNodeJs(moduleName)){
        String dirName = 'node-js-docker-installation-dir'
        dir(dirName) {
            unstash 'node-js-docker'
            sh "tar xzf node-*.tar.gz -C /usr/local --exclude=README.md --exclude=LICENSE --exclude=ChangeLog --strip-components 1"
            sh "node --version"
            sh "npm --version"
            deleteDir()
        }
    }
}

def buildOamModule(String moduleName, String directoryName, String target) {

    // TODO: Check if make_package scripts could produce correct names already..
    def renameOps = [
        'racoam':           ['rcp':  [['org':'CloudRacOam.t*z', 'dst':'CloudRacOam_rcp.tgz']]],
        'siteoam':          ['rcp':  [['org':'rcp-siteoam-package.t*z', 'dst':'SiteOam_rcp.tgz']]],
        'pdl-validator':    ['rcp':  [['org':'CloudPdlValidator.t*z', 'dst':'PdlValidator_rcp.tgz']]],
        // TODO: dhcp_conf.tgz doesn't seem to exist in FSM3, check if make_package.sh could create it only if target is FSM4
        // or better yet, include dhcp_conf.tgz stuff in CloudNodeOam.tar.gz
        'nodeoam':          ['fsm3': [['org':'CloudNodeOam.t*z', 'dst':'CloudNodeOam_fsmr3.tgz'],
                             ['org':'dhcp_conf.tgz', 'dst':'']],
                             'fsm4': [['org':'CloudNodeOam.t*z', 'dst':'CloudNodeOam_fsmr4.tgz']]],
        'alumag':           ['fsm3': [['org':'Alumag.tgz', 'dst':'Alumag_fsmr3.tgz']],
                             'fsm4': [['org':'Alumag.tgz', 'dst':'Alumag_fsmr4.tgz']]],
        'oamagentjs':       ['rcp':  [['org':'CloudOamagentjs.t*z', 'dst':'OamAgent_rcp.tgz']],
                             'fsm3': [['org':'CloudOamagentjs.t*z', 'dst':'OamAgent_fsmr3.tgz']],
                             'fsm4': [['org':'CloudOamagentjs.t*z', 'dst':'OamAgent_fsmr4.tgz']]],
        'node-js':          ['rcp':  [['org':'NodeJs.t*z', 'dst':'NodeJs_rcp.tgz']],
                             'fsm3': [['org':'NodeJs.t*z', 'dst':'NodeJs_fsmr3.tgz']],
                             'fsm4': [['org':'NodeJs.t*z', 'dst':'NodeJs_fsmr4.tgz']]],
        'env':              [],
        'migration-rule':   ['rcp': [['org':'CloudMigrationRule.tgz', 'dst':'MigrationRule_rcp.tgz']]]
    ]

    dir('mzoam-scripts') {
        unstashScripts()
    }
    try {
        unstashEnv()
        sh "mzoam-scripts/scripts/build-cbts-module.sh -m $moduleName -p $target -d $directoryName >> $directoryName/$moduleName-$target-build.log 2>&1"
        dir (directoryName) {
            for (def rename in renameOps[moduleName][target]) {
                if (rename.dst.equals('')) {
                    sh "rm $rename.org"
                } else {
                    sh "mv $rename.org $rename.dst"
                }
            }
        }
    } catch(Exception | Error exception) {
        archiveArtifacts allowEmptyArchive: true, artifacts: "$directoryName/npm-debug.log"
        echo "Failed to compile $moduleName for $target. See $directoryName/$moduleName-$target-build.log in artifacts for details"
        error "Failed to compile $moduleName for $target with $exception"
    } finally {
        archiveArtifacts "$directoryName/*.tgz, $directoryName/$moduleName-$target-build.log"
    }
}

def _stashBuiltOamModule(String moduleName, String moduleNameWithTarget) {
    dir(moduleNameWithTarget) {
        stash includes: "*.tgz", excludes: 'release_note_files.tgz', name: moduleNameWithTarget
        stash allowEmpty: true, includes: 'release_note_files.tgz', name: "$moduleName-release-note-files"
    }
}

Closure getBuildOamModuleFromBranchClosure(Boolean useBinaryCache, String moduleName, String branch, String target, String envHashId, String nodeJsHashId) {
    return {
        String moduleHashId = ''
        String realEnvHashId = ''
        String realNodeJsHashId = ''
        String moduleNameWithTarget = ''
        Boolean moduleNotFoundFromCache = true
        node('node-js-docker-reuse') {
            deleteDir()
            // Get real hash id in case a branch is given as an argument
            moduleHashId = gitUtil.getHashIdForRemoteBranch(moduleName, branch)
            realEnvHashId = gitUtil.getHashIdForRemoteBranch('env', envHashId)
            realNodeJsHashId = gitUtil.getHashIdForRemoteBranch('node-js', nodeJsHashId)
            moduleNameWithTarget = "$moduleName-$target"
            if (useBinaryCache && s3Resources.getModuleFromS3Cache(target, moduleNameWithTarget, moduleName, moduleHashId, realEnvHashId, realNodeJsHashId)) {
                echo "$moduleNameWithTarget found from cache"
                _stashBuiltOamModule(moduleName, moduleNameWithTarget)
                moduleNotFoundFromCache = false
            }
            deleteDir()
        }
        if (moduleNotFoundFromCache) {
            node(selectJenkinsSlaveNode()){
                deleteDir()
                installNodeJsBinaryToDocker(moduleName)
                checkoutBaseModule(moduleName, moduleHashId, moduleNameWithTarget)
                buildOamModule(moduleName, moduleNameWithTarget, target)
                if (useBinaryCache) {
                    s3Resources.storeModuleToS3Cache(target, moduleNameWithTarget, moduleName, moduleHashId, realEnvHashId, realNodeJsHashId)
                }
                _stashBuiltOamModule(moduleName, moduleNameWithTarget)
                deleteDir()
            }
        }
    }
}

def getVmTgzsStashes() {
    // TODO: Move this kind of release specific information to e.g. mzoam repository
    List vmList = ['oam', 'ces', 'ues', 'ccp', 'cpif']
    Map vmTargets = [
        'racoam': ['oam'],
        'siteoam': ['oam'],
        'pdl-validator': ['oam'],
        'migration-rule': ['oam'],
        'oamagentjs': ['oam', 'ces', 'ues', 'ccp', 'cpif'],
        'node-js': ['oam', 'ces', 'ues', 'ccp', 'cpif']
    ]
    node('node-js-docker-reuse') {
        deleteDir()
        for (def module in jenkinsUtil.mapToList(vmTargets)) {
            for (String vm in module.value) {
                dir(vm) {
                    unstash "${module.key}-rcp"
                }
            }
        }
        Map tasks = [:]
        for( String vm in vmList) {
            String localVm = vm
            tasks[localVm] = {
                dir("tmp-${localVm}") {
                    sh """
    find ../${localVm} -type f -name '*.tgz' -exec tar xzf {} \\;
    tar czf ../${localVm}-vm-package.tgz .
    """
                }
            }
        }
        parallel tasks
        stash includes: '*-vm-package.tgz', name: "vm-packages"
        deleteDir()
    }
}

def buildFsm4KnifeRequest(Map oamModules) {
    dir('tmp/C_Application/SC_MZ') {
        dir('RAP') {
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                if ( 'fsm4' in getModuleTargets(module.key)) {
                    unstash "${module.key}-fsm4"
                }
            }
        }
        dir('VM') {
            for (def module in jenkinsUtil.mapToList(oamModules)) {
                if ( 'rcp' in getModuleTargets(module.key)) {
                    unstash "${module.key}-rcp"
                }
            }
        }
    }
    dir('tmp') {
        sh 'tar czvf ../knife.tgz .'
    }
    dir('mzoam-scripts') {
        retry(3) {
            checkout scm
        }
    }
    def knifeProps = readJSON file: 'mzoam-scripts/resources/template-knife.json'
    knifeProps['knife_request']['baseline'] = params.MZ_BASELINE
    String knifeUrl = "${env.BUILD_URL}artifact/knife.tgz"
    knifeProps['knife_request']['knife_dir'] = knifeUrl
    archiveArtifacts 'knife.tgz'
    return knifeProps
}

Boolean isModuleWhichUsesNodeJs(String moduleName) {
    List nodeJsModules = ['siteoam', 'racoam', 'oamagentjs', 'nodeoam']
    return nodeJsModules.contains(moduleName)
}

Map getModuleTargetsMap() {
    return [
        'racoam': ['rcp'],
        'nodeoam': ['fsm3', 'fsm4'],
        'alumag': ['fsm3', 'fsm4'],
        'siteoam': ['rcp'],
        'pdl-validator': ['rcp'],
        'oamagentjs': ['rcp', 'fsm3', 'fsm4'],
        'node-js': ['rcp', 'fsm3', 'fsm4'],
        'env': [],
        'migration-rule': ['rcp']
    ]
}

Map getModuleTargets(String module) {
    return getModuleTargetsMap()[module]
}

Map getBuildAllOamPackageTasks(Boolean useBinaryCache, Map oamModules, String envHashId, String nodeJsHashId) {

    def tasks = [:]
    for (def module in jenkinsUtil.mapToList(oamModules)) {
        localModule = module
        for (target in getModuleTargets(localModule.key)) {
            tasks["build-${localModule.key}-${target}"] = getBuildOamModuleFromBranchClosure(useBinaryCache,
                                                                                             localModule.key,
                                                                                             localModule.value['hash'],
                                                                                             target,
                                                                                             envHashId,
                                                                                             nodeJsHashId)
        }
    }

    return tasks
}

return this
