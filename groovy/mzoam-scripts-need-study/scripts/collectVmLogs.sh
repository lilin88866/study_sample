#!/bin/bash -e
###############################################################################
# Script collects logs from target vm.
# Parameters:
#   vm address
#   vm name
###############################################################################
set -x

WORK_DIR=CBTS_CI

function tryCopyFileWithDirectory() {
  # Tries to find files from given directory and all its subdirectories.
  # For files that are found creates the whole directory path
  # without leading / to working directory
  # and copies the found file to that directory
  local DIR_TO_BE_SEARCHED=$1
  local FILE_TO_BE_SEARCHED=$2
  find $DIR_TO_BE_SEARCHED -name "$FILE_TO_BE_SEARCHED" -exec bash -c \
    'dirWithoutLeadingSlash="$(dirname ${1:1})";\
     mkdir -p $dirWithoutLeadingSlash;\
     cp $1 $dirWithoutLeadingSlash' _ {} \; || echo "$FILE_TO_BE_SEARCHED was not found in ${DIR_TO_BE_SEARCHED}/**"
}

function tryCopyDirsWithSwPkgNameFromDir() {
  # For given directory (search_dir) that is found copies it under working directory
  # configuration/<sw_package_name>/search_dir
  local SEARCH_DIR=$1
  #make visible in new shell
  export SEARCH_ROOT_DIR=$2
  if [ -d "$SEARCH_ROOT_DIR" ]
  then
    find $SEARCH_ROOT_DIR -name $SEARCH_DIR -exec bash -c \
      'packageDir=configuration/${1#$SEARCH_ROOT_DIR}; \
      mkdir -p $packageDir; \
      echo "Copy all files from $1 to $packageDir"; \
      cp -r $1/* $packageDir' _ {} \;
  else
    echo "Directory $SEARCH_ROOT_DIR not exist, nothing copied"
  fi
}

function collectLogsFromLocalVm() {
  local VM_NAME=$1
  local LOG_DIR=${VM_NAME}-hw-sct-logs
  local VM_TIMESTAMP=$2

  cd $WORK_DIR
  rm -fr ${VM_NAME}-vm-logs.tgz $LOG_DIR
  mkdir $LOG_DIR
  cd $LOG_DIR
  cp ~/${WORK_DIR}/*.pcap . || echo "No *.pcap files found"
  find /opt/nokia/SS_MzOam/ -name "startup_*" -exec cp {} . \; || echo "No /opt/nokia/SS_MzOam/ folder exists"
  tryCopyFileWithDirectory /tmp/ startup_DEFAULT.log
  tryCopyFileWithDirectory /tmp/ LINUX_startup.log
  tryCopyFileWithDirectory /tmp/ AppDef.txt
  find /opt/nokia/SS_MzOam/ -name configuration -exec cp -r {} . \; || echo "No /opt/nokia/SS_MzOam/ folder exists"
  tryCopyDirsWithSwPkgNameFromDir bims /mnt/services/mzoam/config/
  tryCopyDirsWithSwPkgNameFromDir scfs /mnt/services/mzoam/config/
  coredumpctl info > coredumpctl-info.txt || echo "No coredumps in blackboxes"

  if [ -z "$VM_TIMESTAMP" ]
  then
    journalctl -b > journalctl-this-boot.log
  else
    journalctl --since "$VM_TIMESTAMP" > journalctl.log
  fi

  if grep 'CCSMCU daemon exited. Skipping reboot triggering in CBTS HW SCT' journalctl*.log; then
    echo "CCSMCU reboot skipped in CBTS HW SCT! Check journalctl log from $VM_NAME."
  fi


  iptables -t mangle -nvL --line-numbers > iptables.log
  tar czvf ../${VM_NAME}-vm-logs.tgz .
}

function collectLogsRemotelyFromVm() {
  local VM_ADDRESS=$1
  local VM_NAME=$2
  local VM_TIMESTAMP=$3
  local sshOptions="-o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null"

  scp $sshOptions $0 ${VM_ADDRESS}:${WORK_DIR}/
  ssh $sshOptions $VM_ADDRESS "$0 LOCAL $VM_NAME" "$VM_TIMESTAMP"
  scp $sshOptions ${VM_ADDRESS}:${WORK_DIR}/${VM_NAME}-vm-logs.tgz $WORK_DIR/
}

function collectLogsFromVm() {
  local VM_ADDRESS=$1
  local VM_NAME=$2
  local VM_TIMESTAMP=$3

  if [ "$VM_ADDRESS" != "LOCAL" ]
  then
    collectLogsRemotelyFromVm $VM_ADDRESS $VM_NAME "$VM_TIMESTAMP"
  else
    collectLogsFromLocalVm $VM_NAME "$VM_TIMESTAMP"
  fi
}

VM_ADDRESS=$1
VM_NAME=$2

if [ -n "$3" ] && [ "$3" != "null" ] && [ -n "$4" ]
 then
    VM_TIMESTAMP="$3 $4"
else
    VM_TIMESTAMP=""
fi

collectLogsFromVm $VM_ADDRESS $VM_NAME "$VM_TIMESTAMP"
