#!/bin/bash -e
###############################################################################
# Script patches oam package to target vm.
# Parameters:
#   vm address
#   package name
###############################################################################
set -x

WORK_DIR=CBTS_CI

function patchSwRemotelyToVm() {
  local VM_ADDRESS=$1
  local PACKAGE_NAME=$2
  local sshOptions="-o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null"

  scp ${sshOptions} ${WORK_DIR}/${PACKAGE_NAME} ${VM_ADDRESS}:${WORK_DIR}/
  #@TODO: should other folder also be removed which oam vm package will patch.
  ssh ${sshOptions} ${VM_ADDRESS} "rm -rf /opt/nokia/SS_MzOam"
  ssh ${sshOptions} ${VM_ADDRESS} "rm -f /usr/bin/node"
  ssh ${sshOptions} ${VM_ADDRESS} "tar -xzf ${WORK_DIR}/${PACKAGE_NAME} -C /"
}

VM_ADDRESS=$1
PACKAGE_NAME=$2
patchSwRemotelyToVm ${VM_ADDRESS} ${PACKAGE_NAME}
