# python_token.py
#coding=utf-8
import sys
import os
import re
import json
import ldap
import types
import json
import requests
import urllib
import argparse
import datetime
import xlrd
import xlwt
import cookielib 
import urllib2
from requests.packages.urllib3.exceptions import InsecureRequestWarning




param1={'username':'l11li','password':'Nokia1901'}

requests.packages.urllib3.disable_warnings(InsecureRequestWarning)
requests_Session=requests.Session()
url = "https://login.microsoftonline.com/"

url = "https://login.microsoftonline.com/common/oauth2/authorize"
base_url = "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce"
querydata_url = "https://wabi-north-europe-redirect.analysis.windows.net/explore/querydata"
headers={
		"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
		"Accept-Encoding": "gzip, deflate, br",
		"Accept-Language": "en-US,en;q=0.9",

		# "cookie": cookie,
		"Connection": "keep-alive",
		"Host": "login.microsoftonline.com",
		"Upgrade-Insecure-Requests": "1",
		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
 
	}

# https://sts.glb.nokia.com/adfs/ls/wia?client-request-id=5cc06666-113c-4ddf-b812-a9e99f819209&wa=wsignin1.0&wtrealm=urn%3afederation%3aMicrosoftOnline&wctx=LoginOptions%3D3%26estsredirect%3d2%26estsrequest%3drQIIAc2Tu4_jVBjFx5PZsLNCsKwopkGaggKBnNzrt0cM4NiJJw_HmdiZxBHSyI_r2IlfY9_EnnR0lCvKbZDoGLqpRishUW-19TZIdFAhKkoShPZvQPp0mu80R-f8Pq3BBjz7WOChCyDwSRZxkGR8B5ICbbukKHAQ2DwSIQS9OgsAw9L5sydPff-Xrz__4Fft4dmPv3__zXfHd8QLIsA4K86aTTvLGllaotwJG24aNxd5us6KZoz2n6Lp-7br07xIuqIjkAy0GVIQGY_0RIoVXN_jGQo2c5SlOS6ayAMiI3oOCT3AkAwDPFJAgkOKnOchl2I8x0XN8b9mA7k4TBPgQwe4QAAijQCkAes56IEgXhPE3WHB0ZxA74RlIM_wvCAKDV2ZAG3rxVas4bnZinUDAM1cwcG0Tc-XE6wrbcbaSoyuWLe6Og91U6J0s0vNTQlr03Fs3QJgxcNoMO2yQ2WBre0EatsusEyXGsZa-ebwfV1a44DaS5qHW_TX4bGf5vF1lhb4Re3nmp6hpOvJaZLsEjT2NpTg0LX3aUZ5mqEch6g4J29pR-73qYy90Hi3NMbBtRnSUVAYl8klpVhDZwQnYxYWgQRHapaoUilWIICm7vfCAlejHt8aOBHqiGI8BeJmSi5J3OmkgkpOQt_aVlsusVV2WVHLnjZwQTk0GSgPwXDjLvhgkCmjkTqQZ9QCc9bVcrA10zhV8lncn7Ymql-xHB9chcYS0FQLXEgyKoLOJrwRAtifFZuO092kVHvbW6qc0c5ZTS6KHpWnK9lQLLI9VuQo49xiNolHDjWzBwmHu9NlazXQeE0WJh6tZeUg91fXnRmigwtbgVjuJ-KcA8qajO2FIozZ62C1dlqt8EZc326qmLm0r_CiisJVKKEeI-nrxaYTsLHMJ9ZFRJdr31eMNl7cSOpyo_a7lORZmjqTArNqD5Volvd7a0u8CgxDu7malPxiwVPswJlWTv86NzGtXkQbrryrffJ294kd3RZh0SjDxEvLopEg3PwPhN30w_tafYdDnCavau_tWk1C7zTLUz-M0G-1kyhMGlQjCr9K0lVok4WDomhPz-sj4o-jd0Ht7PHj-lPi5OD04O8j4odHOwQvU_0L4eFk-BLc_9T9yD949ai5LEZs7qVaj0oAnY-YvL8CkdNxYLWWL_ufRcsZakdBhbuGdE6dwed14nm9_med-Padg5fH9_9jgL_MkZ_vFiW5LioKM12h5Bzna_TmyYcUgCIJIEnBU0Cf7Q_O_wE1&cbcxt=&username=lin.2.li%40nokia-sbell.com&mkt=&lc=
access_token_url="https://wabi-north-europe-redirect.analysis.windows.net/v1.0/orgapp/v1.0/spza/applications"
clientId = "4345a7b9-9a63-4910-a426-35363201d503"
clientSecret
client_auth = requests.auth.HTTPBasicAuth(clientId, clientSecret)
post_data = {"grant_type": "password", "username": "lin.2.li@nokia-sbell.com", "password": "Nokia1901"}
headers = {
"Accept": "*/*";
"Accept-Encoding": "gzip, deflate, br",
"Accept-Language": "en-US,en;q=0.9",
"Access-Control-Request-Headers": "activityid,authorization,requestid",
"Access-Control-Request-Method": "GET",
"Connection": "keep-alive",
"Host": "wabi-north-europe-redirect.analysis.windows.net",
"Origin": "https://app.powerbi.com",
"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36"
}
response = requests.post("https://www.reddit.com/api/v1/access_token", auth=client_auth, data=post_data, headers=headers)
print "======" response.json()

import urllib
import urllib2
import cookielib
 
cookiejar = cookielib.MozillaCookieJar("cookie.txt")
cookiejar.load(ignore_discard=True)
handler = urllib2.HTTPCookieProcessor(cookiejar)
opener = urllib2.build_opener(handler)

# ignore_discard=True 忽略被抛弃的东西（忽略过时的cookie信息）
cookiejar.save(ignore_discard=True)
print cookiejar
# for cookie in cookiejar:
#     print "====",cookie
 
headers={
		"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
		"Accept-Encoding": "gzip, deflate, br",
		"Accept-Language": "en-US,en;q=0.9",

		# "cookie": cookie,
		"Connection": "keep-alive",
		"Host": "login.microsoftonline.com",
		"Upgrade-Insecure-Requests": "1",
		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
 
	}
data = {
        "email": "lin.2.li@nokia-sbell.com",
        "password": "61393463"
    }
login_url = url
req = urllib2.Request(url, data=urllib.urlencode(data).encode("utf-8"), headers=headers)
resp = opener.open(req)
print resp






# param1={
	
# "client_id": "4345a7b9-9a63-4910-a426-35363201d503",
# "response_mode": "form_post",
# "response_type": "code id_token",
# "scope": "openid profile",
# "state": "OpenIdConnect.AuthenticationProperties=X5d83K_QnNpV0NTk3ch8Ez6bQWVoc1u40cs_GZio84N8DgTLW7kZXADfqaAfucS6sH4-phJTntuBBywUDcBQNSLlJ7AkZKIncEp9_wrFoY5EGxT5DVMSHB85kOBhYPAl",
# "nonce": "636830484983608959.MDRjNTNhYTMtMjAyOS00YTdjLTk4ZmItZTcxMzViNTEzYWJjZjc4MzA1ZGEtZjUyMi00OWQ0LWJkODAtMzJlYjI2ODE3MDJk",
# "redirect_uri":" https://www.office.com/",
# "ui_locales":" en-US",
# "mkt":" en-US",
# "client-request-id": "88c702d2-d985-41e2-81ed-8c0d221dda4e",
# }




# try:
# 	resp=requests_Session.get(url, headers=request_header, data=param1)
# 	if str(resp.status_code) == '200':
# 		print("sucess")
# 		# dic1=json.loads(resp.text)
# 		# token1=dic1['id_token']
# 		# print(token1)
# 		print resp.text
# except Exception as e:
# 	print (e)	

