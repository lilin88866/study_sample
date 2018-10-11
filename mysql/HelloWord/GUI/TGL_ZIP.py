
import zlib
print 'welcom,tgl,zip C:\apps\python\dist'

def tglFunction():
	print'call tglFunction'

#zlib.compress('C:\\apps\\python\\dist')

import os
import time
import zipfile

#source = r'E:\praticesss'
target_dir = 'C:\\apps\\python\\dist\\'#'E:\\storeZip\\'
target = target_dir + time.strftime('%Y%m%d%H%M%S') + '.zip'
#zip_command ="wzzip -pr '%s' %s" % (target,''.join(source))
f=zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED)
#f.write('E:\\storeZip\\file1.txt')
f.write('C:\\apps\\python\\dist')
f.close()

if zipfile.is_zipfile(f.filename):
    print 'successful backup to',target
else:
    print 'backup FAILED'
print'--------------create zip successful------------------'

#coding=utf-8  

#???python??  

#??zipfile?????,?????  

   

import os,os.path  

import zipfile  

   

def zip_dir(dirname,zipfilename):  

    filelist = []  

    if os.path.isfile(dirname):  

        filelist.append(dirname)  

    else :  

        for root, dirs, files in os.walk(dirname):  

            for name in files:  

                filelist.append(os.path.join(root, name))  

           

    zf = zipfile.ZipFile(zipfilename, "w", zipfile.zlib.DEFLATED)  

    for tar in filelist:  

        arcname = tar[len(dirname):]  

        #print arcname  

        zf.write(tar,arcname)  

    zf.close()  

    

    

def unzip_file(zipfilename, unziptodir):  

    if not os.path.exists(unziptodir): os.mkdir(unziptodir, 0777)  

    zfobj = zipfile.ZipFile(zipfilename)  

    for name in zfobj.namelist():  

        name = name.replace('\\','/')  

          

        if name.endswith('/'):  

            os.mkdir(os.path.join(unziptodir, name))  

        else:              

            ext_filename = os.path.join(unziptodir, name)  

            ext_dir= os.path.dirname(ext_filename)  

            if not os.path.exists(ext_dir) : os.mkdir(ext_dir,0777)  

            outfile = open(ext_filename, 'wb')  

            outfile.write(zfobj.read(name))  

            outfile.close()  

    

if __name__ == '__main__':  

	target_dir = 'C:\\apps\\python\\dist\\'
	target = target_dir + time.strftime('%Y%m%d%H%M%S') + 'TGL.zip'
	zip_dir(r'C:\apps\python\dist',target)  
	print'endTGLzip'
#    unzip_file(r'E:/python/learning/zip.zip',r'E:/python/learning2') 


