FROM python:3.6
ENV PYTHONUNBUFFERED 1
RUN export http_proxy=http://10.144.1.10:8080
RUN export https_proxy=https://10.144.1.10:8080
#COPY pip.conf %HOMEPATH%/pip/pip.ini
#RUN mkdir code
#RUN mkdir ~/.pip
#COPY pip.conf ~/.pip
COPY requirements.txt ./code
#WORKDIR code
RUN pip install Django==2.0 -i http://pypi.doubanio.com/simple/ --trusted-host pypi.doubanio.com
#RUN pip3 install psycopg2-binary>=2.8 -i http://pypi.doubanio.com/simple/ --trusted-host pypi.doubanio.com

RUN pip install Django==2.0