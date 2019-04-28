# python_pb.py#coding=utf-8
import cookielib, urllib2
import urllib,requests
import re,json

##########################
# save cookie
###########################
url = "https://login.microsoftonline.com/common/GetCredentialType?mkt=en-US"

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
###########################"""

# Referer_url = render_url
url="https://login.microsoftonline.com/common/GetCredentialType?mkt=en-US"
canary='AQABAAAAAACEfexXxjamQb3OeGQ4GugvSxrzxSj-sjbvOrRo_hhahqI9AZmH7FhbG2OSB_kn5abYO2MqobwEkgoBl3nVvnzg6UT_CLP6L94qGvngl8A71g-3Pt6JsckLCQpX37NbXV0IGPQfuScHxPFOp7_qRD4SeBKu4nf7BxY5oGOTcKU3MpKbRToKYcsG7aKzoLpL-xpTN8wUiufFUnSg9KINKQyc2cxbAKdz1_87UGQ-NIjxqCAA'

headers={
			
		"Accept": "application/json",
		"Accept-Encoding": "gzip, deflate, br",
		"Accept-Language": "en-US,en;q=0.9",
		"canary": Set_Cookie_esctx,
		"client-request-id": "5f63e9ae-a94a-4d8c-b93a-3dee1551c023",
		"Connection": "keep-alive",
		"Content-Length": "1662",
		"Content-type": "application/json; charset=UTF-8",

		# "Cookie":cookiejar,

		"Host": "login.microsoftonline.com",

		"hpgact": "1800",
		"hpgid": "1104",
		"hpgrequestid": "ec8d11f5-a27e-415f-86f7-448c5a851e00",
		"Origin": "https://login.microsoftonline.com",
# Referer: https://login.microsoftonline.com/common/oauth2/authorize?client_id=871c010f-5e61-4fb1-83ac-98610a7e9110&response_mode=form_post&response_type=code+id_token&scope=openid+profile&state=OpenIdConnect.AuthenticationProperties%3deJpVUdxg5pKsLKHn-PP5MdkCtkGEDPNeYBTbeYfl6Lfg0v5nscxciOZQyNBL7DZcSHq-HBJw5mgvmWS8RtTFQhXGudY67_ISCxdBKpfMNAB9tw66bdz-R0bEkdI_47SfM8dCQsIg-dB017xii-HxXRFKX5l59v061hN5WgZ0zFSPdz7lfGNyU8ILYPTuJDqrgxS6bYiyslELA1AWSff5HAaZoGtnBD6BzaePREaclVTdmRVeEWdHv1j5BnwYRotuUpLObunqly4_Sr0Pxf07XQ&nonce=636832250772768713.NzFhMDQxYTQtMGVhMi00NTczLWJjOTEtNWU2YzVjOTU1Y2VjMzQ3YjU3NDgtZTg5Mi00NDZjLThiYjMtM2I3MTgxZTI3MDNj&site_id=500453&redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce&post_logout_redirect_uri=https%3a%2f%2fapp.powerbi.com%2fgroups%2fme%2fapps%2fffacf379-c9b8-41a4-894d-d9258cfd7421%2freports%2fed0949db-1d04-440d-8e8b-96ddec24dbce&resource=https%3a%2f%2fanalysis.windows.net%2fpowerbi%2fapi&nux=1&msafed=0

		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36"

		}
false="false"
data={"username":"lin.2.li@nokia-sbell.com",
"isOtherIdpSupported":false,
"checkPhones":false,
"isRemoteNGCSupported":false,
"isCookieBannerShown":false,
"isFidoSupported":false,
"originalRequest":"rQIIAcWTvY_jVBTFx5PZsIsQLEhIVGglKBCS4_ccf0aaIo4z-RjbcRLnw2ki2-_ZccaxHftl7LigA1Es0taU2zEFBRUgIVFvtTX_AQghhISgJIPQ_gs0517pnOZe_c7HNdiArQ8lEXoAAp_msQBpznchLTUdj5YlAQJHxDKEYFjnAeD4ZvbO64-__tlbD796qn_Xuvzt3fGPH9xR5YaQNG8xjJOmjTQpcOaGDS_ZMUGWHNKc2eF7J2d83_H8pijTnuxKNAcdjpZkDtFIZnnJ85HIsZDJcJpkJGcwAjInI5eGCHA0xwFES1hyaVlACHssh1wPf0tRLynq7jwXmoLUZFkeiCIrCqeLmg2jutro6ri0rTHRe_ONHgJgWF6lLYbbkdUlxmLG2tX8tM-gzc63ejVu2ttZ01ADsrIC_t-8utpq1ia0tzrR2UFTt4JyZZ2mamx_On9r1D6QDXsvSRZW-I_zR36S7dZpkpMvaz-cj1IcD1AniWPskcZ9DMck9BwSJrGZJSnOSIjzSzxM5zNUBnx6nWvX_Zg2TV5HNx1y0-uqpoFtxXKx7UeC5gfglo9zr_TC0Wp8NBRNVFfetL-n-8qw4HfB7W4xlSbEuhpvlr0DsgVxPZh2SqRcp75utBWZFILgooqeALd7gwZrTpz6uoQ643wQ0EgBUCzDkO6Xy8nV9ZKPePkWCHBj8ItgBaqrqYkqMfJ7xnEmDTTbtA5DdZ8F5VRw7fCYR12tDduLqe_z_bazSnokVlRBqRxsTrqOF80ttJvMcXeB-rdwyytxYU8Scpil2sg9xPvoyK2nGTBLH4jL8V3to1dUxU50zMO8UYQxSoq8EWPC_IfZCazwm1r9BNsuiV_U3jx9NQ7RkzRL_DDCLy-oXy7eALXWw4f1x9R7Z0_O_r6gnj84Qfzn21_8-snzdfuzv9Snq0_fP3vxgFntCw-nmVSEXa3b5gdSpyMDR5ov90YCd4EgZVs0K4wImPkl24LP6tSzev33OvX5a2ffP_rfKvAP0","forceotclogin":false,"flowToken":"AQABAAEAAACEfexXxjamQb3OeGQ4GugvwPyIhLuGnKzpcELDiFlfSoORC1FpGchbckfVjHSuALpWyIMSNIIU1o7XM_pcmwhYGc5EF7x4rI1D_wUV0KCTdxSDiwv-fIZXX79oZ8X8zGnvKP5arq-ibSLPUCMnDKg3xbPZov1Tm8kOXKokkpRHOZEKMLzFI-yCI9Ela_dj62yKyZ5wuwmOD0arV69Hwf_C4D_BPbX5Zr6xz2rpRwi8Ob_RLyiQejUb0rm4SqlQijSWImrMmF7hK0uSxOPqMx707YMxxyrvmgcTvg4AnP3YThdBj89OLJo9oT5NjzwJb8Kz4L8WGMsB7EM-GJfFzO6cDBFRB5cQTZzAY1Y_SVa2F9e8MbGysx3pboqrTBQhhJ9CI8hSdIDrazMbwGoktk4DIAA"
}

requests_Session=requests.Session()

try:
	resp=requests_Session.post(url, headers, data)
	if str(resp.status_code) == '200':
		Set_Cookie=resp.headers
		render_url=resp.url
		print "=================================================",Set_Cookie
		print "===================",resp.Authorization 
except Exception as e:
	print(e)


info ="""
##########################
# get render_url from https://login.microsoftonline.com/common/oauth2/authorize? done
###########################
"""
print info
base_url = "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce"
token ="Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSIsImtpZCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSJ9.eyJhdWQiOiJodHRwczovL2FuYWx5c2lzLndpbmRvd3MubmV0L3Bvd2VyYmkvYXBpIiwiaXNzIjoiaHR0cHM6Ly9zdHMud2luZG93cy5uZXQvNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwLyIsImlhdCI6MTU0NzYyNzk5NywibmJmIjoxNTQ3NjI3OTk3LCJleHAiOjE1NDc3MTQ2OTYsImFjY3QiOjAsImFjciI6IjEiLCJhaW8iOiI0MkpnWUZCcGpIVHB1SDc3MEliYWJRcnVqc2VGNW43cXNYWTFGaFFLaWJNLzdYVzlhQXNBIiwiYW1yIjpbIndpYSJdLCJhcHBpZCI6Ijg3MWMwMTBmLTVlNjEtNGZiMS04M2FjLTk4NjEwYTdlOTExMCIsImFwcGlkYWNyIjoiMiIsImZhbWlseV9uYW1lIjoiTGkiLCJnaXZlbl9uYW1lIjoiTGluIiwiaW5fY29ycCI6InRydWUiLCJpcGFkZHIiOiIxMzEuMjI4LjIuMTUiLCJuYW1lIjoiTGksIExpbiAyLiAoTlNCIC0gQ04vSGFuZ3pob3UpIiwib2lkIjoiYTgyNzlmNjctZDAwMC00MWI0LTkyZTMtMzJkNjRiOTAwMDk0Iiwib25wcmVtX3NpZCI6IlMtMS01LTIxLTE1OTMyNTEyNzEtMjY0MDMwNDEyNy0xODI1NjQxMjE1LTExNDcxNzkiLCJwdWlkIjoiMTAwM0JGRkQ5MzYzNjNCNCIsInNjcCI6InVzZXJfaW1wZXJzb25hdGlvbiIsInN1YiI6ImhpUkcwNkFvR0huRlBXOXo1QkxCakp6WDRTQS1GV1YtZUhFVnh3cTc4UjgiLCJ0aWQiOiI1ZDQ3MTc1MS05Njc1LTQyOGQtOTE3Yi03MGY0NGY5NjMwYjAiLCJ1bmlxdWVfbmFtZSI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInVwbiI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInV0aSI6ImxpVlRCdllZTEVHVVMtcTFhTDBQQUEiLCJ2ZXIiOiIxLjAifQ.A6QsEUzhYqL4SBk7UB7MGBpVl6qMYGFheuTay-Bt8brlSMHThP53oEuXQG4ATG3SDCUr1bzP0AaigHQbIWoHAeEv1cqjhf4Ujrz3Hp5SDt3TsbfxUX0rsFtGa_aP_3qigYGZPzUAZQD7OZkjlZ42BpALhikDxOVcR1tmxukdHACnLIrcjmBzncxlBRqanXvUNE7xyPPAyNOQJOCeVOBVPUD8kk8gwsytrzHtEWQYta8nqe-x6hoV7nv7TmRGlDy3jXBOMXupySnbHV6TjJ42PDaQuRGJiT_5YILxrpiQwMzq4-QwMkwyYwjTtNvWqFjaCCu1Z5_tvUIyRz_rRY7yTA"
		# self.token = "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSIsImtpZCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSJ9.eyJhdWQiOiJodHRwczovL2FuYWx5c2lzLndpbmRvd3MubmV0L3Bvd2VyYmkvYXBpIiwiaXNzIjoiaHR0cHM6Ly9zdHMud2luZG93cy5uZXQvNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwLyIsImlhdCI6MTU0NzUxNjMwNiwibmJmIjoxNTQ3NTE2MzA2LCJleHAiOjE1NDc2MDMwMDUsImFjY3QiOjAsImFjciI6IjEiLCJhaW8iOiI0MkpnWUdCOG5EbkZzYWorVXhML1M5TlBMTE8yK3Y5eVBxcXd5VUxhN2J6QXllbnN0ajhBIiwiYW1yIjpbIndpYSJdLCJhcHBpZCI6Ijg3MWMwMTBmLTVlNjEtNGZiMS04M2FjLTk4NjEwYTdlOTExMCIsImFwcGlkYWNyIjoiMiIsImZhbWlseV9uYW1lIjoiTGkiLCJnaXZlbl9uYW1lIjoiTGluIiwiaW5fY29ycCI6InRydWUiLCJpcGFkZHIiOiIxMzEuMjI4LjIuMjAiLCJuYW1lIjoiTGksIExpbiAyLiAoTlNCIC0gQ04vSGFuZ3pob3UpIiwib2lkIjoiYTgyNzlmNjctZDAwMC00MWI0LTkyZTMtMzJkNjRiOTAwMDk0Iiwib25wcmVtX3NpZCI6IlMtMS01LTIxLTE1OTMyNTEyNzEtMjY0MDMwNDEyNy0xODI1NjQxMjE1LTExNDcxNzkiLCJwdWlkIjoiMTAwM0JGRkQ5MzYzNjNCNCIsInNjcCI6InVzZXJfaW1wZXJzb25hdGlvbiIsInN1YiI6ImhpUkcwNkFvR0huRlBXOXo1QkxCakp6WDRTQS1GV1YtZUhFVnh3cTc4UjgiLCJ0aWQiOiI1ZDQ3MTc1MS05Njc1LTQyOGQtOTE3Yi03MGY0NGY5NjMwYjAiLCJ1bmlxdWVfbmFtZSI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInVwbiI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInV0aSI6IkljNXU0YVk2akU2bFMxM01KQWxjQUEiLCJ2ZXIiOiIxLjAifQ.Sf6GnE2rYNfx2PKyJLWGz3qem7vGFdGzfisgiXRXpgH06KO2-Y_nSvaTpZM_UdiiHSHGgo480eXa8Y6fsgeNZHprDJM6-vTo88_J8ezx-QMPQFg-ZIJmgPGRFtHj49Q65srtuYKpfvxo3xW8nYap9BAS_CXnrBkoU8KCMiaVcBUL2IadHXB2ZVEeOE2IKoWSoJmFKlNwA_cfm14umOctt7FveoLxmaDXc5EZnVwRRcZ5nNssxDUz4K2pAlQNTM21iEZKN-hxHUTcHGh6_vbbuPg-k_wzmQmEFwGgKcRsOxcHiExuR3OOyOSLiiRwS-m5vtMh4PAtRo4QaDiD47d8lw"
querydata_url = "https://wabi-north-europe-redirect.analysis.windows.net/explore/querydata"
# token ="Bearer "+cookiejar
request_header={
		"Accept": "application/json, text/plain, */*",
		"Accept-Encoding": "gzip, deflate, br",
		"Accept-Language": "en-US,en;q=0.9",
		"ActivityId": "a2bda984-fd0b-4bf0-9943-297e6e7632f0",
		"Authorization": token,
		"Connection": "keep-alive",
		"Content-Type": "application/json;charset=UTF-8",
		"Host": "wabi-north-europe-redirect.analysis.windows.net",
		"Origin": base_url,
		"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
		"X-PowerBI-User-GroupId": ""
	}

request_payload = {'modelId': 4715149, 'queries': [{'Query': {'Commands': [{'SemanticQueryDataShapeCommand': {'Query': {'OrderBy': [{'Direction': 1, 'Expression': {'Column': {'Property': 'YearMonth', 'Expression': {'SourceRef': {'Source': 'c'}}}}}], 'Where': [{'Condition': {'Not': {'Expression': {'In': {'Expressions': [{'Column': {'Property': 'CLOSED_DATE', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': 'null'}}]]}}}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'TYPE', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'Software'"}}], [{'Literal': {'Value': "'Hardware'"}}], [{'Literal': {'Value': "'Documentation'"}}]]}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'AttachFilter', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'Exclude Attach'"}}]]}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'PRODUCT_DU', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'MN SRAN'"}}]]}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'PRODUCT_CATEGORY', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'GSM-BSC'"}}]]}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'IS MN', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'YES'"}}]]}}}, {'Condition': {'In': {'Expressions': [{'Column': {'Property': 'STATE', 'Expression': {'SourceRef': {'Source': 'f'}}}}], 'Values': [[{'Literal': {'Value': "'Closed'"}}]]}}}, {'Condition': {'Comparison': {'Right': {'Literal': {'Value': "datetime'2016-01-01T00:00:00'"}}, 'ComparisonKind': 2, 'Left': {'Column': {'Property': 'YMD', 'Expression': {'SourceRef': {'Source': 'c'}}}}}}}, {'Condition': {'Comparison': {'Right': {'Literal': {'Value': "datetime'2019-01-14T00:00:00'"}}, 'ComparisonKind': 4, 'Left': {'Column': {'Property': 'YMD', 'Expression': {'SourceRef': {'Source': 'c'}}}}}}}], 'Version': 2, 'From': [{'Name': 'f', 'Entity': 'Fault_list'}, {'Name': 'c', 'Entity': 'ClosedDateDim'}, {'Name': 'o', 'Entity': 'organization'}], 'Select': [{'Name': 'Fault_list.FCT3M', 'Measure': {'Property': 'FCT3M', 'Expression': {'SourceRef': {'Source': 'f'}}}}, {'Column': {'Property': 'YearMonth', 'Expression': {'SourceRef': {'Source': 'c'}}}, 'Name': 'ClosedDateDim.YearMonth'}]}, 'Binding': {'Version': 1, 'Primary': {'Groupings': [{'Projections': [0, 1]}]}, 'DataReduction': {'DataVolume': 4, 'Primary': {'Window': {'Count': 1000}}}}}}]}}]}
requests_Session=requests.Session()

resp=requests_Session.post(querydata_url, headers=request_header,data=json.dumps(request_payload))
print resp.text