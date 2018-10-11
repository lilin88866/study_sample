#!/bin/bash -e

CCS_REBOOT_SCRIPT='/opt/nokia/SS_RCPCCSMCU/ccs_trigger_reboot.sh'

if grep "CCSMCU daemon exited. Triggering reboot" $CCS_REBOOT_SCRIPT; then
  echo Disabling CCS triggered reboot
  sed -i 's/CCSMCU daemon exited. Triggering reboot/CCSMCU daemon exited. Skipping reboot triggering in CBTS HW SCT/' $CCS_REBOOT_SCRIPT
  sed -i 's/systemctl --no-block reboot/#systemctl --no-block reboot/' $CCS_REBOOT_SCRIPT
else
  echo CCS triggered reboot already disabled
fi
