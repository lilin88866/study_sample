#!/bin/bash

export JENKINS_HOME=/var/fpwork/${USER}/.jenkins
mkdir -pv ${JENKINS_HOME}

DIR=${HOME}/local/bin

source proxy.sh
source fast_source

echo "$http_proxy"
echo "$https_proxy"

java -Dorg.eclipse.jetty.server.Request.maxFormContentSize=9999999 -Djava.awt.headless=true -Djava.io.tmpdir=/var/fpwork/$USER/tmp -Dhudson.DNSMultiCast.disabled=true -Dhudson.scm.SubversionSCM.pollFromMaster=true -Djava.net.preferIPv4Stack=true -Dorg.kohsuke.stapler.compression.CompressionFilter.disabled=true -Xmn2G -Xms6G -Xmx6G -Xss8172k -XX:MaxPermSize=8G -XX:+UseParallelOldGC -XX:ParallelGCThreads=12 -XX:+HeapDumpOnOutOfMemoryError -XX:+PrintGCDetails -XX:+PrintGCTimeStamps -jar $DIR/jenkins.war --sessionTimeout=43200
