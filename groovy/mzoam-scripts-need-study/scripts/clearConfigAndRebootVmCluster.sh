#!/bin/bash -e
###############################################################################
# Script for removing configurations and rebooting all VMs for HW SCT
###############################################################################
set -x

killall node || echo "No node process found"

#Remove folder containing SCF file to prevent autoconfiguration
rm -fr /mnt/services/siteoam/
rm -fr /mnt/services/mzoam/
rm -fr /opt/nokia/SS_MzOam/cloud-siteoam/configuration/*

# Remove RCP configurations from the cluster
/opt/nokia/libexec/configurationmanagement/cmconfigurationremover --restart-cluster
