#!/bin/bash
set -e
# Base for the script taken from https://beisop60.china.nsn-net.net/isource/svnroot/BTS_SCM_CLOUD_CB/cbts_ci_script/mz_ci_build.sh
help(){
    echo "****************************************************************"
    echo "---------------MZ CI BUILD--------------------------------------"
    echo "This scripts assumes that 'env' and module to be built are checked out"
    echo "into the folder from where the script is being executed."
    echo
    echo "$0 --help"
    echo
    echo "$0  -m <module_name> -p <rcp|fsm3|fsm4> [-d <directory (defaults to module_name)>]"
    echo "****************************************************************"
}

error(){
    echo -e "\033[31;2m$1\033[0m"
    exit 1
}

while (($#>0)); do
    case $1 in
        -m|--module) shift; MODULE_NAME=$1; shift;;
        -p|--platform) shift; PLATFORM=$1; shift;;
        -d|--directory) shift; DIRECTORY=$1; shift;;
        --help) help; exit 0;;
        *) error "unsupport parameter: $1";;
    esac
done

if [ x"$DIRECTORY" = x ];then
    echo "Directory not given, defaulting to $MODULE_NAME"
    DIRECTORY=$MODULE_NAME
fi

if [ x"$WORKSPACE" = x ];then
    echo "WORKSPACE not defined, will use current path"
    WORKSPACE=$PWD
    echo "WORKSPACE=${WORKSPACE}"
fi

# create prefix_rcp root
cd ${WORKSPACE}
if [ "$PLATFORM" == "rcp" ];then
    rm -rf ${WORKSPACE}/prefix_rcp
    env/prefix-root-gen-script.d/airframe-x86_64-rcp prefix_rcp
elif [ "$PLATFORM" == "fsm3" ];then
    rm -rf ${WORKSPACE}/prefix_fsm3
    env/prefix-root-gen-script.d/fsip-mips-ps_lfs prefix_fsm3
elif [ "$PLATFORM" == "fsm4" ];then
    rm -rf ${WORKSPACE}/prefix_fsm4
    env/prefix-root-gen-script.d/fsip-arm-ps_lfs prefix_fsm4
else
    echo "wrong param, should be rcp/fsm3/fsm4"
	exit 1
fi

source ${WORKSPACE}/prefix_${PLATFORM}/environment-setup.sh

# build
cd ${WORKSPACE}/${DIRECTORY}

mkdir -p build
export BUILD_DIR=${PWD}/build
mkdir -p runtime_out
export RUNTIME_OUTPUT_DIR=${PWD}/runtime_out
mkdir -p tests_out
export TESTS_OUTPUT_DIR=${PWD}/tests_out
export PARALLEL_BUILD_JOBS=$(nproc)

#TODO: Is there need to build debug versions of e.g. node-js?
buildscript/${MODULE_NAME}/run build

# Collect files to be included in release notes if make_release_note_files.sh script exists
if [ -f buildscript/${MODULE_NAME}/make_release_note_files.sh ]; then
  buildscript/${MODULE_NAME}/make_release_note_files.sh $(pwd) release_note_files.tgz
fi

#TODO: Check if packaging could be included into the node-js build script
if [ "$MODULE_NAME" == "node-js" ]; then
    mkdir -p tmp/usr/bin/
    cp out/Release/node tmp/usr/bin/
    cd tmp
    tar czvf ../NodeJs.tgz .
fi
