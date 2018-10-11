String getS3LockName() {
    return 's3-lock'
}

String getS3BucketName() {
    return 'cbts-mzoamci-bin'
}

String getDefaultS3Cfg() {
    writeFile file: '.s3cfg', text: '''[default]
access_key = 880SSCNNKPAMJ7ESH20J
secret_key = q1HsuvPyJuouOWdJiqpsvL1QH16z6eUI8Pw2DBXq
host_base = es-si-s3-z2.eecloud.nsn-net.net
host_bucket = es-si-s3-z2.eecloud.nsn-net.net
human_readable_sizes = True
multipart_chunk_size_mb = 512
signature_v2 = True'''
    return '.s3cfg'
}

Boolean doesPathExist(String s3Path) {
    Boolean found = false
    String countStr = sh returnStdout: true, script: "set -o pipefail; s3cmd -c ${getDefaultS3Cfg()} ls $s3Path/ | wc -l"
    if (countStr.toInteger() > 0) {
        echo "Module found from S3 cache: $s3Path/"
        found = true
    }
    return found
}

Boolean getModule(String s3Path, String destDir='.') {
    Boolean found = false
    if (env.NODE_LABELS.contains('LinSEE')) {
        echo "Skipping S3 cache in LinSEE because it doesn't have s3cmd"
    } else {
        jenkinsUtil.retryWithDelay(3, 30) {
            lock(getS3LockName()) {
                if (doesPathExist(s3Path)) {
                    sh "mkdir -p $destDir"
                    sh "s3cmd -f -c ${getDefaultS3Cfg()} get $s3Path/* $destDir"
                    found = true
                }
            }
        }
    }
    return found
}

def putModule(String filePath, String s3Path) {
    if (env.NODE_LABELS.contains('LinSEE')) {
        echo "Skipping S3 cache in LinSEE because it doesn't have s3cmd"
    } else {
        jenkinsUtil.retryWithDelay(3, 30) {
            lock(getS3LockName()) {
                sh "s3cmd -c ${getDefaultS3Cfg()} put $filePath $s3Path/"
            }
        }
    }
}

String getModuleS3Path(String moduleName, String target, String moduleHashId, String envHashId, String nodeJsHashId) {
    return "s3://${getS3BucketName()}/node-js/$nodeJsHashId/env/$envHashId/$moduleName/$moduleHashId/$target"
}

Boolean getModuleFromS3Cache(String target, String directoryName, String moduleName, String moduleHashId, String envHashId, String nodeJsHashId) {
    String s3Path = getModuleS3Path(moduleName, target, moduleHashId, envHashId, nodeJsHashId)
    echo "Checking if module ${moduleName} is in S3 cache with path $s3Path"
    return getModule(s3Path, directoryName)
}

def storeModuleToS3Cache(String target, String directoryName, String moduleName, String moduleHashId, String envHashId, String nodeJsHashId) {
    String s3Path = getModuleS3Path(moduleName, target, moduleHashId, envHashId, nodeJsHashId)
    jenkinsUtil.retryWithDelay(3, 30) {
        putModule("$directoryName/*.tgz", s3Path)
    }
}

def removeFilesOlderThan(String timeLimit) {
    lock(getS3LockName()) {
        sh "scripts/s3RemoveOldFiles.sh ${getDefaultS3Cfg()} ${getS3BucketName()} $timeLimit"
    }
}

return this
