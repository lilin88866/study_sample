# python_cookie.py
#coding=utf-8
import cookielib, urllib2
import urllib,requests
import re,json

# ##########################
# # save cookie
# ###########################
# url = "https://login.microsoftonline.com/"
# headers={
# 		"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
# 		"Accept-Encoding": "gzip, deflate, br",
# 		"Accept-Language": "en-US,en;q=0.9",

# 		# "cookie": cookie,
# 		"Connection": "keep-alive",
# 		"Host": "login.microsoftonline.com",
# 		"Upgrade-Insecure-Requests": "1",
# 		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
 
# 	}

# filename = 'cookie.txt'  # 设置保存cookie的文件，同级目录下的cookie.txt 
# cookiejar = cookielib.MozillaCookieJar(filename) # 创建MozillaCookieJar实例对象  
# handler = urllib2.HTTPCookieProcessor(cookiejar)
# opener = urllib2.build_opener(handler)  # 利用urllib2的build_opener方法创建一个opener  
# request = urllib2.Request(url)  # 创建请求的request
# response = opener.open(request)

# # response_text = response.read() 
# # print response_text
# cookiejar.save(ignore_discard=True, ignore_expires=True)  # 保存cookie到文件 
# info ="""
# ##########################
# # save cookie done
# ###########################
# """
# print info

##########################
# save cookie
###########################
url = "https://login.microsoftonline.com/"

cookiejar = cookielib.MozillaCookieJar() # 创建MozillaCookieJar实例对象  
handler = urllib2.HTTPCookieProcessor(cookiejar)
opener = urllib2.build_opener(handler)  # 利用urllib2的build_opener方法创建一个opener  
request = urllib2.Request(url)  # 创建请求的request
response = opener.open(request)

# response_text = response.read() 
# print response_text
Set_Cookie_esctx=""
for cookie in cookiejar:
	# print "===========",cookie.name,cookie.value
	if cookie.name == "esctx":
		Set_Cookie_esctx = cookie.value
# print cookiejar
info ="""
##########################
# save cookie done
###########################
"""
print info

######################################
# save render_url
######################
# url = "https://www.office.com/login"
# headers={
# 		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
 
# 	}

# requests_Session=requests.Session()
# render_url= ""
# try:
# 	resp=requests_Session.post(url, headers)
# 	if str(resp.status_code) == '200':
# 		# print  resp.headers
# 		Set_Cookie=resp.headers['Set-Cookie']
# 		render_url=resp.url
# 		# print "==========https://www.office.com/login:render_url=========",resp.url,Set_Cookie
# 		print "==========https://www.office.com/login:Set_Cookie=========",Set_Cookie
# except Exception as e:
# 	print(e)
# info ="""
# ##########################
# # get render_url from https://www.office.com/login done
# ###########################
# """
# print info

##############################################
##login
####################################################

url = "https://login.microsoftonline.com/common/GetCredentialType?mkt=en-US"

# Referer_url='https://login.microsoftonline.com/common/oauth2/authorize?client_id=871c010f-5e61-4fb1-83ac-98610a7e9110&response_mode=form_post&response_type=code+id_token&scope=openid+profile&state=OpenIdConnect.AuthenticationProperties%3dGthJAWTZV6nJmmK_gHN-fNg-4xW5LWQU9V1eW1XMbzicJNWAfSW0SBlczVAVwPK9omxUSbVtHzhX72VtpmjAiKjqYVVW7VFdyZwSkuCUDyG6Nk3RSYBEJQkQXyBZdLxE4_J7_XMIO54-neEs1Swp1cq98BT-MPelCLe6oeK7gqwmxywUF95Pu6fgfa1hSIUpU7wWV9ms_YbBBgcjIwgmgrz8b0GOT6JXomCd2lYJdSfgR-2f1nLdMxsZGvVNIhtB6TTt0YcUe7BYjt_bKKiZvtJxbyaRFNLveVDWoW9Ypg84snRQ6N4oJP1hBPO_Lm_ACaYFh0Lm4wiy0ZAf6qNODLxpKj9JMJcVY3YT-XNfqiXw8qu3RTtPV7UzlhwygfgWMI7ZhrusalCLLOJKOfaDJkrA58K24BMFgphAH1l43gCraSOzz7qRs4JXV6dSQquYO_2BGRlxLA4P344N0DCc1dYOo5bOnNqiR1qcWhAcC1azqcQV0TpbZMCNJWGHDf55NDm1cT8cUlUumveGsNVWnC8hEJm0OXTWqWzn-3PWAS0&nonce=636832043882971679.YzNiNzk1NjQtOTZmYS00ZTlmLTlmOTctMzAwZTM2MTMzZjBmMGRjM2FlMDItOTRkZi00NmZhLWJiOTQtMzI3ZDI1NTJkYjQz&site_id=500453&redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421https%3a%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSectiona7e708393d114f7fa2ce%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSectiona7e708393d114f7fa2ce&post_logout_redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421https%3a%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSectiona7e708393d114f7fa2ce%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSectiona7e708393d114f7fa2ce&resource=https%3a%2f%2fanalysis.windows.net%2fpowerbi%2fapi&nux=1&msafed=0'
#              https://login.microsoftonline.com/common/oauth2/authorize?client_id=871c010f-5e61-4fb1-83ac-98610a7e9110&response_mode=form_post&response_type=code+id_token&scope=openid+profile&state=OpenIdConnect.AuthenticationProperties%3dzJ12ChSCdiHwvxp-vvz_Dx_ZWMYHmxO4erXmuqTfqgNJsU_KEZH0aIwzCAGZMe9r4ZyaKe4t90MJUKlWOd8cS-5V2YQJfSaqCQ4xYR-Q4HeSkh0QBYg_suLe1WQvRlUK-XOd70DhgtmveLpHNVCeD4YenC8V_EqROzPIs1NTm_MY3YQku8RV4dQKsKXneybkxuZxVk4LSI9VHcT6txbqgMQdIic5qZIoZcPj8crbCNI0hPx4IV4QWTyw6xWmVMOehXgW2EgWs7bWtkuhAdIJshMTxY5B6fdNUHOrn-z21pHakiUuH1x8eHVHKtWYIP5Ysa0R5bQzLuPaUGxqLYxosQ&nonce=636832854971958667.ZWYyNGQ0YzMtZWZjZi00ODcyLTg2NTgtZDNmOTNlYmI3OTlmMWFiOGVhYTMtM2MyMC00MGI3LWE4MzYtMTFmNjg1MWRhZDk0&site_id=500453&redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSection0f1b0c08093e01305dbe&post_logout_redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce%2fReportSection0f1b0c08093e01305dbe&resource=https%3a%2f%2fanalysis.windows.net%2fpowerbi%2fapi&nux=1&msafed=0
# Referer_url = render_url
# print Referer_url
url ="https://login.microsoftonline.com/login.srf?client-request-id=a918beed-e3be-4df8-9f5f-1c5c40d9cbc9"

canary = Set_Cookie_esctx
headers={
		"Accept": "application/json",
		"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
		# "Content-type": "application/json",

		"hpgrequestid": "40c3ea67-8aea-4769-b48d-76af1fa73700",
		"Origin": "https://login.microsoftonline.com",

		"Accept-Encoding": "gzip, deflate, br",
		"Accept-Language": "en-US,en;q=0.9",
		"Connection": "keep-alive",
		# "Cookie":cookiejar,

		"Host": "login.microsoftonline.com",
		"Upgrade-Insecure-Requests": "1",
		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36"

		}
data={
		"username":"lin.2.li@nokia-sbell.com",
		"password":"Nokia1901",
		"isOtherIdpSupported":"false",
		"checkPhones":"false",
		"isRemoteNGCSupported":"false",
		"isCookieBannerShown":"false",
		"isFidoSupported":"false"
		# "originalRequest":"rQIIAe2Uu4_jZBTFJ5PZsLugZUVFg7RCFAjJyffZjh8jbWE7M5k4sZ3Ejh1bQpEfnx9J_HbGiUtEAd1WFFCx5dCBEA-JDglpqxUlNRXVioqSDFrxB6AtKe5t7k9HOtI954M27MLz9xgaugACH-sjCmKk70CMIWwXYxkKAptGLIRA7PQBIPtE8db9h69rX31cffgd_9Ev77z49Pd3f75pfXMaVlVWnvd6dpZ1s7RGhRN13TTuBUW6y8pejG4vZc_3bdcnaBZzWYfBSGiTGMOSHuaxeJ9xfY8mcfhS6hUo9QqUpUVV9pAHWJL1HAx6gMRIEngYgxgHYynPQy5Oeo6LevN_YBW5VZQmR9s0YAiW8CAkfdq38SPxauW-b7Wet1o3pyVFUAyBA5JgGJylIUWzXbORI7nZQHk9qxTNik0VAEvbxpPjKJpbSQ1XW5qES5rUWGs-lobztYRfbqXB6MjPN1YEgBxb4cQQI0WbHfkRYQ1GUNbEjbmeNb-dvqlwuyrEb1daRA368_SenxbxKkvL6vP2r2dKhpKRJ6RJcnTQvcVQUkWufetmWqQZKqoIlY-HVShyhmbpVCLG8XgVXMmYLwcYuTf6E2O2YHWIDLiUnCZyRdngfNUAKr91G53T6-mYTeP9QnX06qoJlzSuV1m85qLxOjd13aD1S-9g1epmJywGhyElb4i5avIX4mwzWx54y5vsL8iVSK-W0kjpk1iCLkqo1hl0c5bhNUyaoq0wQVSKxnSQ1_H-UC8u2f50R_mBb8NQHS2yBV0bOhuXK9Ph-cBdj-ogDoqGccBQ0ShxmcaCh29N0VP9YI7hPkwmnrQvreG1Lo_Ciqc0rQKmu0A0b66rlTMeR9Z1Je6dgz2_lCfXSB8YqcGaWcCQZTKfUTKZilMY8lNlNYlXnGCblyGYxGQdHYDF-VQuK4PJPhuvWVESXd0kTA1byn4eLWsm3xFzrZrq9KLZhvUh8ANDGtFWWOxK--h0oohjxbcH4qbg-swYJ3npMshC7gpuSSIQCltVmobO5yUpLnXKU2f5zlRWOD-cb_cTjpwSJCmDgeBCz1TSvqMkch7NYe4aIecK0G5yd6YDLXMsSZBFY3g18Pt9eRBDV2PcxXaxi6_RsJR1IxGY8EKMgbLUjNxoEoyYGpwKbtrv_9sSib09lFHZraPES-uym6Cq9zLsx3hHX7c7x8jHafKs_eD4aknkPcqK1I-26PlZ64-zN0D7_O7dzsPW2yePTv46az29c2yl-3Ph-gvz29FPztMfPvvywcmzOz0rr12UFUwdXUwuuP6IEQQW2Iy-zOUUxgHFFGtvUctbMC0fw3P4pNN60um86LQ-ee3kx3v_d9p_kPsb0","forceotclogin":false,"flowToken":"AQABAAEAAACEfexXxjamQb3OeGQ4GugvuN3HyNBJXf5qVxf3at5521nXJP854Fk8RjNjEm2mH9W7gkWy_FlKUmsJLDKL9IYRs0ZHh0uwqvj6zQTDgD5XxjgqZ31sCw_CQV4rfiJiCvOwIP6VCQqHwcJZTJRp9dUaNKxdCbh-Ty-62iEad9PNs6HTkwsxzyTz2bkwdyGVFpLYsv8bDIp--le_OhRWn81vu0easrAOpqOSN2NX2_9Zl85xGNjnPGeOikl2jp5AOtZm69kZJ8v4jWpEgp1LgEot1xiyaf0vXaW69ALGLbcZ8Vup4yL88xY5B0uW7sSY3qB1Bl1Ugo3RhCdVRkYEg6rIVenMDAlojso0v7_y5hJSmbKU2SWjo7TZvvVa3EXWKeD964R08SyfMCDsi6JD3UbRIAA"
	}

requests_Session=requests.Session()

try:
	resp=requests_Session.post(url, headers,data)
	# req = urllib2.Request(url,json.dumps(data),headers)
	# respones = urllib2.urlopen(req)
	# print "=========",respones.headers,"========"
	# print "========",respones.url
	# result=json.loads(respones.text)
	# #for key in  result['token'].keys():
	# #       print key
	# print result
	# code = resp.getcode()
	resp_data=resp.cookies
	print "=====",resp_data
	# print code
	if str(resp.status_code) == '200':
		Set_Cookie=resp.headers
		render_url=resp.url 
		print Set_Cookie
		# print "===================",render_url
except Exception as e:
	print(e)


info ="""
##########################
# get render_url from https://login.microsoftonline.com/common/oauth2/authorize? done
###########################
"""
print info

###cookie seccessfull



# url = "https://login.microsoftonline.com/"
# headers={
# 		"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8",
# 		"Accept-Encoding": "gzip, deflate, br",
# 		"Accept-Language": "en-US,en;q=0.9",

# 		# "cookie": cookie,
# 		"Connection": "keep-alive",
# 		"Host": "login.microsoftonline.com",
# 		"Upgrade-Insecure-Requests": "1",
# 		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
 
# 	}
# data = {
#         "email": "lin.2.li@nokia-sbell.com",
#         "password": "61393463"
#     }
# cookiefile="cookie.txt"
# cookiejar = cookielib.MozillaCookieJar(cookiefile) # 创建MozillaCookieJar实例对象  
# # cookiejar.load('cookie.txt',ignore_discard=True, ignore_expires=True)  # 从文件中读取cookie内容到变量  
# handler = urllib2.HTTPCookieProcessor(cookiejar)

# opener = urllib2.build_opener(handler)  # 利用urllib2的build_opener方法创建一个opener  

# print cookiejar
# # for cookie in cookiejar:
# #     print "====",cookie
# # request = urllib2.Request(url, headers, data=urllib.urlencode(data).encode("utf-8"))  # 创建请求的request
# # response = opener.open(request)

# # response_text = response.read() 
# # print response_text
# cookiejar.save(ignore_discard=True, ignore_expires=True)  # 保存cookie到文件 

