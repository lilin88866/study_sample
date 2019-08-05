#FROM ubuntu:15.10
FROM ubuntu
RUN export http_proxy=http://10.144.1.10:8080 export https_proxy=https://10.144.1.10:8080
COPY jdk-8u191-linux-x64.rpm .

RUN  apt-get update && apt-get -y install alien
RUN  alien --scripts --keep-version -d jdk-8u191-linux-x64.rpm &&  alien -i jdk1.8_1.8.0191-fcs-1_amd64.deb

RUN  apt-get update && apt-get -y install wget apache2

#apache2-bin apache2-data apache2-utils libaprutil1-dbd-sqlite3 libaprutil1-ldap
ENV JAVA_HOME /usr/java/jdk1.8.0_191-amd64
ENV CLASSPATH .:$JAVA_HOME/lib/rt.jar:$JAVA_HOME/lib/dt.jar:$JAVA_HOME/lib/tools.jar
ENV PATH $PATH:$JAVA_HOME/bin
ENV JENKINS_HOME /home/study/.jenkins
RUN wget http://mirrors.tuna.tsinghua.edu.cn/apache/tomcat/tomcat-9/v9.0.22/bin/apache-tomcat-9.0.22.tar.gz
RUN tar -zxvf apache-tomcat-9.0.22.tar.gz &&  cp -rf apache-tomcat-9.0.22/ /usr/local/tomcat
#RUN wget -c --limit-rate=5000k https://updates.jenkins-ci.org/download/war/2.187/jenkins.war
RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY ./jenkins.war /usr/local/tomcat/webapps/ROOT.war
#RUN pwd && ls && cp -rf ./jenkins.war /usr/local/tomcat/webapps/ROOT.war
CMD cd /usr/local/tomcat/bin && ./catalina.sh run
EXPOSE 8080


