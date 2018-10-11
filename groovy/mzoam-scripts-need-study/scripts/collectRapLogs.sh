#!/bin/bash -e

rm -fr CBTS_CI/RAP-hw-sct-logs CBTS_CI/RAP-hw-sct-logs.tgz
mkdir -p CBTS_CI/RAP-hw-sct-logs

cd CBTS_CI/RAP-hw-sct-logs
cp /tmp/startup_*  . || echo "/tmp/startup_* files are missing"
cp /tmp/trs_tpl_events.log . || echo "/tmp/trs_tpl_events.log is missing"
mkdir -p var/log
cp /var/log/messages var/log
if [ -d "/var/log/last" ]; then
    cp -r /var/log/last var/log
fi
if [ -d "/var/log/last.0" ]; then
    cp -r /var/log/last.0 var/log
fi
iptables -vnL > iptables.txt
tar czvf ../RAP-hw-sct-logs.tgz .
