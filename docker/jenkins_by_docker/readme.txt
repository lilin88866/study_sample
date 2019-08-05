2045  docker build -t jenkins:v2 .
2046  docker ps -a
2047  docker rm 18e40233fc43
2048  docker run -d --name jenkins_v2 -p 80:8080 -v /home/study/.jenkins:/home/study/.jenkins jenkins:v2
2049  docker ps -a
