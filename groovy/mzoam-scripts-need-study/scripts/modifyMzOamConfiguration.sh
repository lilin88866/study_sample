#!/bin/bash -e

# This script is common for all MZOAM related configuration changes.

# Modify MZOAM settings to shrink Snapshot size and speedup snapshot test in HW SCT
sed -i 's/"7"/"1"/g' /opt/nokia/symptomreport/plugins/syslog_info.conf
sed -i 's/TIME_RANGE_IN_DAYS = 7/TIME_RANGE_IN_DAYS = 1/g' /opt/nokia/symptomreport/plugins/transport_info
sed -i 's/log -a -z/log -c minor -z/g' /opt/nokia/symptomreport/plugins/ccs_aatrbl_log_info
journalctl --vacuum-time=1hours
if [ -d /opt/nokia/SS_MzOam/cloud-racoam/ ]; then
    sed -i 's|symptomReportDeltaTime\": \"notDefined\"|symptomReportDeltaTime\": \"24\"|g' /opt/nokia/SS_MzOam/cloud-racoam/racoam/config/cloud.json
    sed -i 's/alarms_info,syslog_info,transport_info,routing_info/alarms_info,syslog_info/g' /opt/nokia/SS_MzOam/cloud-racoam/racoam/config/cloud-cbts.json
    sed -i 's/alarms_info,syslog_info,transport_info,ueup_logs_info/alarms_info,syslog_info,ueup_logs_info/g' /opt/nokia/SS_MzOam/cloud-racoam/racoam/config/default.json
fi