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




FROM registry.tdlte.ulphy/matlab 

MAINTAINER yulonwan "yulong.wang@nokia-sbell.com"

#ENV http_proxy=http://10.144.1.10:8080
#ENV https_proxy=http://10.144.1.10:8080
#ENV HTTP_PROXY=http://10.144.1.10:8080
#ENV HTTPS_PROXY=http://10.144.1.10:8080
ENV PIP3_HTTP_PROXY=http://10.144.1.10:8080
#ENV proxy=http://10.144.1.10:8080



RUN yum -y install java-1.8.0-openjdk-devel.x86_64

COPY files/get-pip.py /home/phyrxciman/
RUN python /home/phyrxciman/get-pip.py --proxy=$PIP3_HTTP_PROXY
#RUN /usr/bin/pip install --upgrade pip
RUN /usr/bin/pip install pandas --proxy=$PIP3_HTTP_PROXY
RUN /usr/bin/pip install Jinja2 numpy packaging pillow python-dateutil PyYAML six tornado bokeh --proxy=$PIP3_HTTP_PROXY
RUN /usr/bin/pip install pscript --proxy=$PIP3_HTTP_PROXY
RUN yum -y install lsof

RUN yum install -y openssh-server
RUN systemctl enable sshd

RUN echo "source /opt/matlab/x86_64/2017b/interface/startup/linsee.env " >> /home/phyrxciman/.bashrc

RUN yum -y install wget
RUN yum -y install nfs-utils
RUN /usr/bin/pip install paramiko pandas openpyxl --proxy=$PIP3_HTTP_PROXY

COPY files/apache-maven-3.3.9-bin.tar.gz /home/phyrxciman/
RUN tar xzvf /home/phyrxciman/apache-maven-3.3.9-bin.tar.gz -C /opt/
#RUN echo "export PATH=$PATH:/opt/apache-maven-3.3.9/bin/" >> /home/phyrxciman/.bashrc
RUN ln -s /opt/apache-maven-3.3.9/bin/mvn /usr/bin/mvn

COPY files/jdk-8u91-linux-x64.rpm /home/phyrxciman/
RUN rpm -ivh /home/phyrxciman/jdk-8u91-linux-x64.rpm

COPY files/m2.tar.gz /home/phyrxciman/
RUN tar -xvf /home/phyrxciman/m2.tar.gz

RUN yum -y install expect
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
RUN yum -y install python-devel.x86_64
RUN /usr/bin/pip install matplotlib --proxy=$PIP3_HTTP_PROXY

RUN alternatives --set javac /usr/java/jdk1.8.0_91/bin/javac
RUN alternatives --set java /usr/java/jdk1.8.0_91/jre/bin/java
COPY files/subversion.tar /home/phyrxciman/
RUN tar -xvf /home/phyrxciman/subversion.tar
COPY files/mount/ephemeral-JenkinsSlave-phyrxciman-fpwork.mount /usr/lib/systemd/system/
RUN systemctl enable ephemeral-JenkinsSlave-phyrxciman-fpwork.mount
COPY files/mount/ephemeral-JenkinsSlave-phyrxciman-simulationSkyDrive.mount /usr/lib/systemd/system/
RUN systemctl enable ephemeral-JenkinsSlave-phyrxciman-simulationSkyDrive.mount
COPY files/mount/bts_gmps_hz.mount /usr/lib/systemd/system/
RUN systemctl enable bts_gmps_hz.mount
COPY files/authorized_keys /home/phyrxciman/.ssh/
RUN chown phyrxciman:linseeusers_lte_espoo /home/phyrxciman/.ssh/authorized_keys
RUN echo "phyrxciman:28afb158" | chpasswd
RUN chown -R phyrxciman:linseeusers_lte_espoo /home/phyrxciman

#COPY files/run.sh /
#RUN chmod +x /run.shd
#ENTRYPOINT [ "/run.sh" ]

