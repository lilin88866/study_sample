# -*- coding: utf-8 -*-
import urllib
import urllib2
content = urllib.urlopen('http://10.109.2.222/CBTS_release/').read()




import urllib2  
req = urllib2.Request("http://10.109.2.222/CBTS_release/")  
response = urllib2.urlopen(req)  
html = response.read()  
print html

import urllib2  
url = 'http://www.someserver.com/cgi-bin/register.cgi'  
user_agent = 'Mozilla/4.0 (compatible; MSIE 5.5; Windows NT)'#你好
values = {'name' : 'who','password':'123456'}  
headers = { 'User-Agent' : user_agent }  
data = urllib.urlencode(values)  
req = urllib2.Request(url, data, headers)  
response = urllib2.urlopen(req)  
the_page = response.read() 
# print the_page

#GET方法
#百度是通过http://www.baidu.com/s?wd=XXX 来进行查询的，这样我们需要将{‘wd’:’xxx’}这个字典进行urlencode
url = 'http://www.baidu.com/s'   
values = {'wd':'D_in'}     
data = urllib.urlencode(values)  
print data   
url2 = url+'?'+data  
response = urllib2.urlopen(url2)    
the_page = response.read()   
print the_page  

#POST方法
import urllib  
import urllib2  
url = 'http://www.someserver.com/cgi-bin/register.cgi'  
user_agent = 'Mozilla/4.0 (compatible; MSIE 5.5; Windows NT)' //将user_agent写入头信息  
values = {'name' : 'who','password':'123456'}      //post数据  
headers = { 'User-Agent' : user_agent }  
data = urllib.urlencode(values)                   //对post数据进行url编码  
req = urllib2.Request(url, data, headers)  
response = urllib2.urlopen(req)  
the_page = response.read() 


#urllib2带cookie的使用

import urllib2,urllib  
import cookielib  
   
url = r'http://www.renren.com/ajaxLogin'  
   

cj = cookielib.CookieJar()  #创建一个cj的cookie的容器  
opener = urllib2.build_opener(urllib2.HTTPCookieProcessor(cj))  #将要POST出去的数据进行编码
  
data = urllib.urlencode({"email":email,"password":pass})  
r = opener.open(url,data)  
print cj 

import httplib    
import urllib 
data = urllib.urlencode({'@number': 12524, '@type': 'issue', '@action': 'show'})       
headers = {"Content-type": "application/x-www-form-urlencoded",    
           "Accept": "text/plain"}    
conn = httplib.HTTPConnection('bugs.python.org')    
conn.request('POST', '/', data, headers)    
httpres = conn.getresponse()    
print httpres.status    
print httpres.reason    
print httpres.read() 