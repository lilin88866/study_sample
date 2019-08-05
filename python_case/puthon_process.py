# puthon_process.py
import subprocess
ip="10.140.176.28"
pingStdout=subprocess.Popen("ping -c 2 -w 3 %s | grep 'packet loss' | awk  '{print $6}' " %(ip) ,shell=True,stdout=subprocess.PIPE)
pingResults= pingStdout.stdout.read().strip("%\n")