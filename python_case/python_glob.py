# python_glob.py
import glob
# print glob.glob("*.csv")

a=[]
b=['a',"b"]
print(len(a))
b = b+["c"] if len(a)==0  else b
print (b)


['l1sw-release', 'releasenote.json', 'package/compressed/loki.*.tgz', 'package/uncompressed/custom.xml', 'package/uncompressed/default/5GL1SW.depends.manifest', 'package/uncompressed/default/5GL1SW.itb', 'package/uncompressed/default/5GL1SW.manifest', 'package/uncompressed/default/ASC-LOKI-FW.bin', 'package/uncompressed/default/ASP-LOKI-FW.bin', 'package/uncompressed/default/AWB-LOKI-FW.bin', 'package/uncompressed/default/l1sw.app', 'package/uncompressed/default/SCI.meta.sm6-loki.txt', 'package/uncompressed/default-install-loki-asce.sh', 'package/uncompressed/default-install-loki-awba.sh', 'package/uncompressed/default-install-loki.sh', 'package/uncompressed/docs/antenna_snapshot_description.txt', 'package/uncompressed/docs/trace_buffer_description_file.txt', 'package/uncompressed/docs/trbl_log_list.csv', 'package/uncompressed/ebb/ASP-LOKI-FW.bin', 'package/uncompressed/manifest.xml']
import os
name='hw21'
print (os.getenv("JOB_NAME", "production/branchFolder/check-master-gerrit"))
no_compile_list = ['NrUlTrxHwSct1', 'hw21', 'hw272']
compile_job_list = ['check-master-gerrit', 'check-master-gerrit-unstable', 'NotSet']
job_name_on_jenkins = os.getenv("JOB_NAME", "check-master-gerrit1").split("/")[-1]
print(job_name_on_jenkins)        
if name in no_compile_list and os.getenv("JOB_NAME", "NotSet") not in compile_job_list:
    print(f'==>[info] {name} compiled file fetched from upstream job')
else:
    print("ok")