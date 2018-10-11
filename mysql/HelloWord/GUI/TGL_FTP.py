#TGL_FTP.py

from ftplib import FTP    

ftp = FTP()
timeout = 30
port = 21
ftp.connect('10.68.152.98')
ftp.login('tdlte','tdlte')
print ftp.getwelcome()
ftp.cwd('/DSP_SW/TaoGenlin/PythonWoskSpace')    # set FTP path
list = ftp.nlst()       # get list
for name in list:
	print(name)             # print file name
path = 'C:/apps/python/dist/' + name    # file save path
f = open(path,'wb')         # open the file which will save
filename = 'RETR ' + name   # save FTP file
ftp.retrbinary(filename,f.write) # save the file in FTP 
ftp.delete(name)            # delete file in FTP

filename='CHECK_RP3_LINK.doc'
#path = 'C:/apps/python/dist/library.zip'
ftp.storbinary('STOR '+filename, open(path, 'rb')) # up file to FTP
ftp.quit()                  # quit FTP