
#******************************************************************************
# File                      powerBIOperation.py
# Brief                     pybot starting script
#                           1 get swrev from cbtsci 
#                           2 get all the testline
#                           3 call reservationTestLine
#                           4 update all testline by multiprocessing
#                           5 set user's mail variable list
#                           6 general report html
#							
#
#
# Modification History:
#
# 2018-04.10    lin.2.li@nokia-sbell.com    First version
#                           
# Copyright (c) Nokia 2019. All rights reserved.
#******************************************************************************
import sys
import os
import re
import json
import types
import json
import requests
import urllib
import argparse
import datetime
import xlrd
import xlwt
from requests.packages.urllib3.exceptions import InsecureRequestWarning
token = os.getenv("token")
Cookie = os.getenv("Cookie")
client_id = os.getenv("client_id")


token = "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSIsImtpZCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSJ9.eyJhdWQiOiJodHRwczovL2FuYWx5c2lzLndpbmRvd3MubmV0L3Bvd2VyYmkvYXBpIiwiaXNzIjoiaHR0cHM6Ly9zdHMud2luZG93cy5uZXQvNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwLyIsImlhdCI6MTU0ODEzMzczNiwibmJmIjoxNTQ4MTMzNzM2LCJleHAiOjE1NDgyMjA0MzUsImFjY3QiOjAsImFjciI6IjEiLCJhaW8iOiJBU1FBMi84S0FBQUFlMlk2M3RiR211ODVXdTZjemlvOU9YRkxQdnhYYnBHakxZelpxd2FaNWxrPSIsImFtciI6WyJ3aWEiXSwiYXBwaWQiOiI4NzFjMDEwZi01ZTYxLTRmYjEtODNhYy05ODYxMGE3ZTkxMTAiLCJhcHBpZGFjciI6IjIiLCJmYW1pbHlfbmFtZSI6IkxpIiwiZ2l2ZW5fbmFtZSI6IkxpbiIsImluX2NvcnAiOiJ0cnVlIiwiaXBhZGRyIjoiMTMxLjIyOC4yLjE1IiwibmFtZSI6IkxpLCBMaW4gMi4gKE5TQiAtIENOL0hhbmd6aG91KSIsIm9pZCI6ImE4Mjc5ZjY3LWQwMDAtNDFiNC05MmUzLTMyZDY0YjkwMDA5NCIsIm9ucHJlbV9zaWQiOiJTLTEtNS0yMS0xNTkzMjUxMjcxLTI2NDAzMDQxMjctMTgyNTY0MTIxNS0xMTQ3MTc5IiwicHVpZCI6IjEwMDNCRkZEOTM2MzYzQjQiLCJzY3AiOiJ1c2VyX2ltcGVyc29uYXRpb24iLCJzdWIiOiJoaVJHMDZBb0dIbkZQVzl6NUJMQmpKelg0U0EtRldWLWVIRVZ4d3E3OFI4IiwidGlkIjoiNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwIiwidW5pcXVlX25hbWUiOiJsaW4uMi5saUBub2tpYS1zYmVsbC5jb20iLCJ1cG4iOiJsaW4uMi5saUBub2tpYS1zYmVsbC5jb20iLCJ1dGkiOiI5MUhTcVZtMXRFeTE5OFVjVUlPT0FBIiwidmVyIjoiMS4wIn0.pwEpbhNet4NPMWy12JaM-oDpL9hes03RTxP_2wZbKnYczwreOeiRUGzbehhB0dSVXGqqPQsLerW7M0Mwvw1kaTzFpX11C3xBd34CLJyiSF0DhQVk1n3mWoiKaUHdngc1prlJNvWeKUUcXwIZNIw90Q8xCFsT9I13UfE_0YWy9urvnWtIhSlb0utidqs_zum3ybDqG353UzRKYCgkctZ9d0uY0RSvPqTSzzCdVSkFqnqw309mbO_KyuhtljGoXxuO-nGsGHbyCFLsXcSjt6erJ6nHNSKT6N2Z3h07uoBjIf6GA-1ooJz5-bxh1-hUG0tOnTXotCjiT_gWzq9oQfXdOA"
Cookie = "CkTst=G1548137324121; MSCC=1545122863; ESTSSSOTILES=1; AADSSOTILES=1; ESTSSC=00; esctx=AQABAAAAAACEfexXxjamQb3OeGQ4Gugvy3qzG-ZDw_c-u3lAT-R7ayiZHxQYISw1povWJlWQerGPYEJsIceWhmGWyBgu39Psn2dcf-TkUP8aJK0lJ-oG-krdEAxaGjnA1YW1W-A2GNWOmSZZBN7_5c-wfxCy0LXT73MYV-8pw7_dEpYQJPT3sXTNQ7Z9Uy-mZGSPAGiA-YAgAA; stsservicecookie=ests; ESTSLOGOUTREDIRECT=MDtodHRwczovL2FwcC5wb3dlcmJpLmNvbS9TaWdub3V0O1RydWU=; ESTSAUTHPERSISTENT=AQABAAQAAACEfexXxjamQb3OeGQ4GugvvNPyc6KBbtCUnAyTLvDd4SvshL2nsTnVI5dxdSRJW-JjI2XQelwwxZ3fznmosuYvtyJem_WK8tSwLhju30b1RAJ3OftjquD3qo4TRz_20LRhhI0utnObgND08vp5eQqaWMCs-wGLw_6ANkr7PdBrQMhWkYNvLjEdpMpp4UmI5LHF5UTHp11S1Ik8DOKZhTKkZO5yYJPHs9CLDxh9cw39Nl-ESTMue-L3lw863f1vT9kqhn5LaDYb0Qh7NvISoRiHbAHUtd5S2Ntf8UdRonDWgvfpbuU7HBItvDsSzOmyKuPPThIMWCJ2ygIkM9luCXzCReJ0sovd5kjf17xa1RDIUgQ7tRnEb96TFXP1N0_O6W4WUutFQzOhjYGWUBeK-9691jsrSFWgwIfNCnim3Td3OIKKsAqEn1xgxcVESI9HG2kC5Q_NvG2P3NojHfVqrLa2NnRscNFZJ9_RSZkbpk5nZrEgn1R_IQC1bfZwxYMmBXTJO032LSMTOHK5MEi6fkfaMVim1I6cHGsOJfFRbyFGnw8DuKYRrXhD0n4cuG3UuLZdAcaeSByWeWZgJD-Qu_SIruuz4vC7-ocC-3vEo2yoEn1-syaVUpC1ue6Fcntmi7ogACAAQABQAQAA; ESTSAUTH=AQABAAQAAACEfexXxjamQb3OeGQ4GugvTmBKfyM6jZ05X6h0vjbnHCfNjkozicaRbnRHkVdqfVtGyZC3NT-GbbwoLUAknNGQ4L7dS-FMjsgijrEhPTOkkeNOSQx2ujacbC7pjkd2Gnwc3Dq84jvVCs80Nzb9--X6W4QgXI2BJLRumdHpdAzsjKDjBxf0D4TUtS4DGjJXqF6yEqQk53rFnKBEmMIYqHfG2_Wq26Bxuv1p86PlHNSpcR9VHbMPSgV795idN2SSlHBzEq2mdzj99IDHcH-V-H3nyDhFB5pMaXFmOMn81oz72cqHOVMoZOFQk_FNQar-qBzNMKy_G3ONxeu39Q4R6klAyoXYM9xFn4aI53eJh5Y7FjDFCjcfDx5f7ee6HCCWE0YEZTDuS_Suhos9TB4pqfMkH9ntLBM62i4QbeydZzVWXaIG_vUvWNXjCsvMF4yGjJCABbSc0tbSr2YvceE4tcJJ9fysLuTzbhcLNunv7UM-wKO3vYV-iVrnRwSXomz2ch-dF3SxQu3b7R15h-1ywmJ3D1Ql7e5vv7CWH1CCwDiqhOiiyxDTAoMzioUNaqX5EiiYMUbCBKSj6eYE40vTMnYYnycmEsA420jDC78lSCM5lKFG0qPxrd-BwzNo8RTX4r31B6BNec9tjewM5jTqo6rFacYU0NmrjCcQVC3Y3NaND5C1WYkgRIXI3FftNsJpZpvBzuoI6x5dyTWoZfYgnDfIqklqiXKwVBayg5WSMRKMWUasvSB-Ml9KGVDoEzBfJDo_FYAnmCHoUyi4HMRaJZpiXiwIOsWMII3wcCKfHmYkuaJHNeT-96gTisUQCWVjoH2-XnIAQoG7QcAsws1Rf4i4RapkT2N4USGTtXtY_wnJ6iAAIABAAAACAAA; ESTSAUTHLIGHT=+a1856d2f-4fa1-48cf-bdf3-099bf564abde; buid=AQABAAEAAACEfexXxjamQb3OeGQ4GugvO_divo_O9LjxHSUrMnOqMCsSlGB3pKJxuuXoxV9hBYJQSGL_6uCXItcWqJNgsg06L0pwLT2nTOlO1Z78LPPu9KpygVnzUFFXLFlBClc1FYZim73c-vmGeHvBBfaaMAUG8wvEjMhmNsjjFTWqlmXt5PlpaS2cNZIvUpd91-v5qmIgAA; CCState=Q2xFS1FXeHBiaTR5TG14cFFHNXZhMmxoTFhOaVpXeHNMbU52Ylh4aGNIQTZNREF3TURBd01ETXRNREF3TUMwd1ptWXhMV05sTURBdE1EQXdNREF3TURBd01EQXdFZ0VBR2drSjNzTHo0aktBMWtnS1VRcEJiR2x1TGpJdWJHbEFibTlyYVdFdGMySmxiR3d1WTI5dGZHRndjRG8wTXpRMVlUZGlPUzA1WVRZekxUUTVNVEF0WVRReU5pMHpOVE0yTXpJd01XUTFNRE1TQVFBYUNRbXUySkpsTDREV1NCSVNDaENlSnNWNWJjU2hTNWdpRThsTU5CY1dHZ2tKMXBobEdEQ0Exa2c9; SignInStateCookie=CAQABAAIAAACEfexXxjamQb3OeGQ4Gugvp1Hu_7Z8B1UvnG1R5ST6_iAjnapUGEY6o1Fb45IcXGwSXlrIdJGx76q9ZMQCx9rwf4QIEjk26Tgg9dKvGDPM1IHprTzpvZfkZuCmNCY5iRQ7DWefzFs6CBDApfUxMmTESXf73FgNNcgQzwJnMF2w7jxi1fnURe9ZiHICU9MGsNk1Luu46sp7QcLiQ0pGeSzUGm0GWSqWET8oTdK1ywg5lL6gf1jQ713bQxaQwi19fo4uqRuzkwkAoxTEeSgKDvDMYwunumQpO-d_hJqzJM5HHq6DGfX2K0yXZEGHcEfmmFia3WwPDU4YLqSjsAX4uY_fb7zAfWekUCsw2EXGWAdvvCAA; fpc=AXrEb206QC1HgjZAfDM7p1Eg6HVbAQDXXksYMIDWCA; x-ms-gateway-slice=019"
client_id = "00000002-0000-0ff1-ce00-000000000000"


class databaseOperation():
	"""docstring for databaseOperation"""
	def __init__(self, arg):
		self.database_host="10.97.125.163"
		self.database_username="root"
		self.database_password="root"
		self.database_db="big_testline"
	def connectDB(self):
		conn = PoweBI.connect(self.database_host, self.database_username, self.database_password, self.database_db,connect_timeout=10)
		cur  = conn.cursor()
		return conn,cur

	def closeDB(self,conn,cur):
		cur.close()
		conn.close()
	def updateFctToDataBase(self,all_json_data):
		
		conn,cur,self.connectDB()
		sql="INSERT ulphy_pronto_info (Problem_Report_ID,Problem_ID,Title,RD_Information,PR_Reported_Date,Week_of_PR_Reported_Date,Year_Month_of_PR_Reported_Date,State,Group_In_Charge,Author_Group,Severity,SW_Build,`Release`,Product,From_Electra,Reported_by,Discovered,Type,Priority,TOP_Importance,Customer,Feature,insertDay) values ("+str(lists).replace("u\"","\"").replace("u'","'").strip("[|]")+")"
		print sql
		cur.execute(sql)
		conn.commit()
		self.closeDB(conn,cur)


class common():
	def __init__(self, startCheckTime,endCheckTime):

		self.startCheckTime = startCheckTime
	 	self.endCheckTime = endCheckTime
	def paraseUrlFilter(self,url=None):

		
		# url = "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiond31c36d91baa500de6ed?filter=organization/DU%20in%20(%27MN%20SRAN%27)%20and%20Fault_list/TYPE%20in%20(%27Software%27)%20and%20Fault_list/AttachFilter%20in%20(%27Exclude%20Attach%27)%20and%20Fault_list/PRODUCT_DU%20in%20(%27MN%20SRAN%27)%20and%20Fault_list/PRODUCT_CATEGORY%20in%20(%27Cloud-ASBSC%27)%20and%20Fault_list/IS_x0020_MN%20in%20(%27YES%27)%20and%20Fault_list/STATE%20in%20(%27Closed%27)%20and%20ClosedDateDim/YMD%20ge%202017-01-01%20and%20ClosedDateDim/YMD%20le%202019-01-08"
		encode_url = urllib.unquote(url).decode('utf-8', 'replace').encode('gbk', 'replace') 
		pbfilter = encode_url.split("?filter=")[1]
		filter_list = pbfilter.replace("~2F","/").replace("Fault_list/","").replace("organization/","").replace("ClosedDateDim/","").replace("_x0020_"," ").replace("(","").replace(")","").split(" and ")

		new_filter_list=[]
		for filterstr in filter_list:

			if re.search(r" in ",filterstr):
				new_filter_list.append([filterstr.split(" in ")[0],"in",filterstr.split(" in ")[1]])
				
			if re.search(r" ge ",filterstr):
				startcheckFrom = self.startCheckTime if self.startCheckTime != None else filterstr.split(" ge ")[1]

				new_filter_list.append([filterstr.split(" ge ")[0],"ge",startcheckFrom])
				
			if re.search(r" le ",filterstr):
				endcheckFrom = filterstr.split(" le ")[1] if filterstr.split(" le ")[1] != None else self.endCheckTime
				new_filter_list.append([filterstr.split(" le ")[0],"le",endcheckFrom])
				
		printInfo(new_filter_list)
		return new_filter_list

	def getProductCategoryFromDB(self):
		PRODUCT_CATEGORY_list = []
		return PRODUCT_CATEGORY_list

	def getProductDuFromDB(self):
		PRODUCE_DU_list =[]
		return PRODUCE_DU_list

	def generalUrllist(self):
		base_url = '"https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiond31c36d91baa500de6ed?'
		fault_condiction ='filter=Fault_list/TYPE%20in%20(%27Software%27,%27Hardware%27,%27Documentation%27)%20and%20Fault_list/AttachFilter%20in%20(%27Exclude%20Attach%27)%20and%20'
		dufault_condiction = '%20and%20Fault_list/IS_x0020_MN%20in%20(%27YES%27)%20and%20Fault_list/STATE%20in%20(%27Closed%27)%20and%20ClosedDateDim/YMD%20ge%202016-01-01%20and%20ClosedDateDim/YMD%20le%202019-01-14'
		
		PRODUCT_CATEGORY_list = self.getProductCategoryFromDB()
		PRODUCE_DU_list =  self.getProductDuFromDB()

		PRODUCT_CATEGORY_list=["GSM-BSC","WCDMA-BTS","Cloud-ASBSC","Cloud-ASRNC"]
		PRODUCE_DU_list = ["MN SRAN","MN 4GRAN"]
		# url_lists = [{"total":base_url + "filter=organization/DU in ('MN SRAN') and Fault_list/TYPE in ('Software','Documentation') and Fault_list/AttachFilter in ('Exclude Attach') and Fault_list/IS_x0020_MN in ('YES') and Fault_list/STATE in ('Closed') and ClosedDateDim/YMD ge 2019-01-01 and ClosedDateDim/YMD le 2019-01-08"}]
		url_lists = [{PRODUCE_DU+"_"+product_catagory:base_url+fault_condiction+"Fault_list/PRODUCT_DU%20in%20(%27"+PRODUCE_DU+"%27)%20and%20Fault_list/PRODUCT_CATEGORY%20in%20(%27"+product_catagory+"%27)"+dufault_condiction} for PRODUCE_DU in PRODUCE_DU_list for product_catagory in PRODUCT_CATEGORY_list ]
		url_lists.append({"MN SRAN_all":base_url + "filter=organization/DU in ('MN SRAN') and Fault_list/TYPE in ('Software','Documentation') and Fault_list/AttachFilter in ('Exclude Attach') and Fault_list/IS_x0020_MN in ('YES') and Fault_list/STATE in ('Closed') and ClosedDateDim/YMD ge 2019-01-01 and ClosedDateDim/YMD le 2019-01-08"})
		return url_lists


	def paraseJsondata(self,jsondata,key,default="DM0"):

		try:
			for key,value in jsondata.items():
				if key == default:
					return value
				else:
					value = value[0] if type(value) == list else value
					if type(value) == dict:
						ret = self.paraseJsondata(value,key,default)
						if ret != default:
							return ret
			return default
		except Exception as e:
			raise e







class powerBIOperation():
	"""docstring for ClassName"""
	def __init__(self,condition_list=None,base_url=None):

		self.base_url = "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce"
		self.token = "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSIsImtpZCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSJ9.eyJhdWQiOiJodHRwczovL2FuYWx5c2lzLndpbmRvd3MubmV0L3Bvd2VyYmkvYXBpIiwiaXNzIjoiaHR0cHM6Ly9zdHMud2luZG93cy5uZXQvNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwLyIsImlhdCI6MTU0ODA0Nzc4NywibmJmIjoxNTQ4MDQ3Nzg3LCJleHAiOjE1NDgxMzQ0ODYsImFjY3QiOjAsImFjciI6IjEiLCJhaW8iOiI0MkpnWUNpTmtkVTlwYkg3YjdUbnN0cEx5MVdXZk5Zcjh1WjNzT2d3WHQ3TnlDaDI3UnNBIiwiYW1yIjpbIndpYSJdLCJhcHBpZCI6Ijg3MWMwMTBmLTVlNjEtNGZiMS04M2FjLTk4NjEwYTdlOTExMCIsImFwcGlkYWNyIjoiMiIsImZhbWlseV9uYW1lIjoiTGkiLCJnaXZlbl9uYW1lIjoiTGluIiwiaW5fY29ycCI6InRydWUiLCJpcGFkZHIiOiIxMzEuMjI4LjIuMTUiLCJuYW1lIjoiTGksIExpbiAyLiAoTlNCIC0gQ04vSGFuZ3pob3UpIiwib2lkIjoiYTgyNzlmNjctZDAwMC00MWI0LTkyZTMtMzJkNjRiOTAwMDk0Iiwib25wcmVtX3NpZCI6IlMtMS01LTIxLTE1OTMyNTEyNzEtMjY0MDMwNDEyNy0xODI1NjQxMjE1LTExNDcxNzkiLCJwdWlkIjoiMTAwM0JGRkQ5MzYzNjNCNCIsInNjcCI6InVzZXJfaW1wZXJzb25hdGlvbiIsInN1YiI6ImhpUkcwNkFvR0huRlBXOXo1QkxCakp6WDRTQS1GV1YtZUhFVnh3cTc4UjgiLCJ0aWQiOiI1ZDQ3MTc1MS05Njc1LTQyOGQtOTE3Yi03MGY0NGY5NjMwYjAiLCJ1bmlxdWVfbmFtZSI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInVwbiI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInV0aSI6Ii1qYjk0UzRyQmtLMUVVXzUzdnRVQUEiLCJ2ZXIiOiIxLjAifQ.OCn5K5HGqLKhubQ2rrnT8O0fEs4yZ8KAWU9m8yTW08XFpTCX074Dhvbkczpl3WJCi0p4HxlTr_rx_pAFXsCQ2ieNbBpPUEYOrnrktrrF2x78hWC3cRP3CrpphC7FoafMAH0EREoPIkZkmsvWXDx2JQ1O1h8QxMTBsk8whzo2lc9-b5ZPRU7W_HzbMtTRqQjLF6vDsoYb-6mdYKRNGnVbmNh7L9wYmWEsD-o1vAoupLCpuGimhuAVZx3Po7kJwIBjTckckxXsYwMKMgDGh9O-VG3Gzgc8ZK52nOHAG1102J4eR162WEr4CKFKDsg95MwpO1ofdslvo31QAWdfJgDgQQ"

		if token:
			self.token = token
		self.querydata_url = "https://wabi-north-europe-redirect.analysis.windows.net/explore/querydata"
		self.request_header={
				"Accept": "application/json, text/plain, */*",
				"Accept-Encoding": "gzip, deflate, br",
				"Accept-Language": "en-US,en;q=0.9",
				"ActivityId": "a2bda984-fd0b-4bf0-9943-297e6e7632f0",
				"Authorization": self.token,
				"Connection": "keep-alive",
				"Content-Type": "application/json;charset=UTF-8",
				"Host": "wabi-north-europe-redirect.analysis.windows.net",
				"Origin": "https://app.powerbi.com",
				"Referer": self.base_url,
				"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
				"X-PowerBI-User-GroupId": ""
			}

		self.condition_list=condition_list


	def request_by_post(self,url,request_header,request_payload):
		requests.packages.urllib3.disable_warnings(InsecureRequestWarning)
		requests_Session=requests.Session()

		try:
			resp=requests_Session.post(url, headers=request_header,data=json.dumps(request_payload))
			if str(resp.status_code) == '200':
				# resp_contect=re.sub(".*?{", "{", resp.text, count=1)
				resp_contect=re.sub("^.*?{", "{", resp.text)
				return json.loads(resp_contect)
		except Exception as e:
			printInfo(e)
		
	def getFTC3MonthRollingAverage(self):

		basic_query_dict_for_FCT={"Query":
											{"Commands":[{"SemanticQueryDataShapeCommand":{
											"Query":{"Version":2,
											"From":[
														{"Name":"f","Entity":"Fault_list"},
														{"Name":"c","Entity":"ClosedDateDim"},
														{"Name":"o","Entity":"organization"}
													],
											"Select":[{
														"Measure":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"FCT3M"},
														"Name":"Fault_list.FCT3M"},{"Column":{"Expression":{"SourceRef":{"Source":"c"}},"Property":"YearMonth"},
														"Name":"ClosedDateDim.YearMonth"
													}],
											"Where":self.condition_list,
											"OrderBy":[{
														"Direction":1,
														"Expression":{"Column":{"Expression":{"SourceRef":{"Source":"c"}},"Property":"YearMonth"}}}
													]},
											"Binding":{
														"Primary":{"Groupings":[{"Projections":[0,1]}]},
														"DataReduction":{"DataVolume":4,"Primary":{"Window":{"Count":1000}}
													},
											"Version":1}}}]
											}
										}
		request_payload={"queries":[basic_query_dict_for_FCT],"modelId":4715149}
		data_contect = self.request_by_post(self.querydata_url,self.request_header,request_payload)

		# printInfo(data_contect)

		return data_contect
	def generalFCTCondictionList(self,filter_list):

		source_fin_condiction_list = ["PRODUCT_CATEGORY","PRODUCT_DU","IS MN","TYPE","AttachFilter","STATE"]
		source_oin_condiction_list=["DU"]
		source_Comparison_condiction_list=["YMD"]
		condition_list=[{"Condition":{"Not":{"Expression":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"CLOSED_DATE"}}],"Values":[[{"Literal":{"Value":"null"}}]]}}}}},]
		Condition={}

		for key,where,values in filter_list:
			values_list=values.split(",")
			value_list=[[{"Literal":{"Value":value}}]  for value in values_list  ]
			if key in source_fin_condiction_list:
				
				Condition={"Condition":
								{"In":{
									"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":key}}],
									"Values":value_list
								}
								}
							}

			if key in source_oin_condiction_list:
				
				Condition={"Condition":
							{"In":{
								"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"o"}},"Property":key}}],
								"Values":value_list
							}
							}
						}
			if key in source_Comparison_condiction_list and where == "le":
				Condition={"Condition":
								{"Comparison":
									{"ComparisonKind":4,"Left":{"Column":
										{"Expression":{"SourceRef":{"Source":"c"}},"Property":key}},"Right":{"Literal":{"Value":"datetime'"+values+"T00:00:00'"}
										}
									}
								}
						}

			if key in source_Comparison_condiction_list and where == "ge":
				Condition = {"Condition":
								{"Comparison":
									{"ComparisonKind":2,"Left":{"Column":
										{"Expression":{"SourceRef":{"Source":"c"}},"Property":key}},"Right":{"Literal":{"Value":"datetime'"+values+"T00:00:00'"}
										}
									}
								}
						}
			if key in source_Comparison_condiction_list and values[0] == "le":
				Condition = {"Condition":
								{"Comparison":
									{"ComparisonKind":2,"Left":{"Column":
										{"Expression":{"SourceRef":{"Source":"c"}},"Property":key}},"Right":{"Literal":{"Value":"datetime'"+values[1]+"T00:00:00'"}
										}
									}
								}
						}	

			condition_list.append(Condition)
		# printInfo(condition_list)
		return condition_list
	 
	def generalFctQueryJson(self,url,common_class):
		filter_dict=common_class.paraseUrlFilter(url)
		condition_list=self.generalFCTCondictionList(filter_dict)
		return condition_list
		
	def getFctDadaFromPowerBI(self,common_class):

		all_json_data=[]
		jsonData_from_PB ={}
		url_lists = common_class.generalUrllist()
		for item in url_lists:

			product_catagory = item.keys()[0]
			url = item.values()[0]
			# printInfo("You can click this link to check the original data:  " + url)
			self.condition_list = self.generalFctQueryJson(url,common_class)
			jsonData_from_PB = self.getFTC3MonthRollingAverage()

			if jsonData_from_PB == None :
				continue

			jsondata_dict=jsonData_from_PB
			usefulldata = common_class.paraseJsondata(jsondata_dict,"None","DM0")
			all_json_data.append({product_catagory:usefulldata})
			print all_json_data
		return all_json_data
		return jsonData_from_PB

	def saveFTCToExcel(self,all_json_data,tableName="poweBI"):

		excel_file = xlwt.Workbook()
		for item  in all_json_data:
			for key,value in item.items():
				print key
				sheet = excel_file.add_sheet(key,cell_overwrite_ok=True)
				sheet.write(0,0,"time")
				sheet.write(0,1,"value")
				row=1
				for item in value:
					for colommn in range(len(item["C"])):
						sheet.write(row,colommn,str(item["C"][colommn]))
						# sheet.write(row,1,item["C"][1])

					# sheet.write(row,0,item["C"][0].replace("\\u002f","-"))
					# sheet.write(row,1,item["C"][1])
					row=row+1
				printInfo("Save sheet '" + key + "'' to excel '" + tableName +"'" )
		excel_file.save(tableName+"_"+datetime.datetime.today().strftime('%Y_%m_%d')+".xls")
		 
#####################################################################################################################################################################
#####################################################################################################################################################################



def printInfo(str):
	info="""
***************************************************************************
%s
***************************************************************************
	"""%(str)
	print info

def get_parser():

	parser = argparse.ArgumentParser()
	parser.add_argument('--start',"-s", type=str, help='Optional : change start time from web UI,like 2019-01-08')
	parser.add_argument('--end',"-e", type=str, help='Optional : change end time from web UI,like 2019-01-08')
	par = parser.parse_args()
	startCheckTime= par.start if par.start else None
	endCheckTime= par.end if par.end else datetime.datetime.today().strftime('%Y-%m-%d')
	return startCheckTime,endCheckTime
def extend_expires(client_id,Cookie):

	url = "https://login.microsoftonline.com/common/oauth2/authorize"
	# client_id= ""
	if not client_id:
		client_id="871c010f-5e61-4fb1-83ac-98610a7e9110"
	if not Cookie:
		Cookie = "CkTst=G1548039870935; MSCC=1545122863; ESTSSSOTILES=1; AADSSOTILES=1; ESTSSC=00; esctx=AQABAAAAAACEfexXxjamQb3OeGQ4Gugvy3qzG-ZDw_c-u3lAT-R7ayiZHxQYISw1povWJlWQerGPYEJsIceWhmGWyBgu39Psn2dcf-TkUP8aJK0lJ-oG-krdEAxaGjnA1YW1W-A2GNWOmSZZBN7_5c-wfxCy0LXT73MYV-8pw7_dEpYQJPT3sXTNQ7Z9Uy-mZGSPAGiA-YAgAA; stsservicecookie=ests; ESTSLOGOUTREDIRECT=MDtodHRwczovL2FwcC5wb3dlcmJpLmNvbS9TaWdub3V0O1RydWU=; ESTSAUTHLIGHT=+73031525-2d7a-42ba-a7b6-d6207caf1a8f; ESTSAUTHPERSISTENT=AQABAAQAAACEfexXxjamQb3OeGQ4GugvQxP9uhSYLjZz7Gsy57MsuXHADfQJtnQHQPSrlvKSCxw3LxgjcqB5enu7mUSlnoYMxbg9jyTbX1hXMoBTEknEIwmn5Ct7NKfhVnwMkIjCyo_gT8JKawOHr7jeQ3Ri_0SthvZylV9hqk82jZQxYqnmogjrFhvRKhLv-tisrAPdE9pdfIZCn73a1zzgDe2M2prbIGUDIicVjUDeAq9mJU3JHZvzQtB8eYxXtwc3nUv8ImBZReubDciEaJjfrF795BKZxN6YHm-Az-GLYGOTiyhZwUXfK0C3CksqkRIPCgsMyBpP0zW2ZXm_JmZNXWQOlIs9tg0qyiTUJ08aQUe5VlKlvcpn46hJfd9PY2hO5hu14HSnNW32rrtQNkmCPqd83zkfibwTcoNNoguoE2NPsyWAA_pgRVmStAXQ6KXgdfIvv15UqsMBST5WZNBD2_AflC2loY8k0yMtXc8OBhcN8U0zDr-S62TN4hQVfy9dHhhNp22RGJ2R2d2MANaIGFiwnpOTzC8IBpjcrWlm1zHJ5aO3SPMU7UmTSZGFkVMfJkwQIkkvGR2y6z5zcHibO8DvcrVqQUY7ISlp5IPntmQiCUFLX-P63s7Rwfr792GnIm1pdKAgACAAQABQAQAA; ESTSAUTH=AQABAAQAAACEfexXxjamQb3OeGQ4Gugv7tlELxVAbK_ikO34BrT_UyawUzDW6Xd9u7SnVKNAQAYZZzb6dbjGOGzcF-KjVdfXnPn83Nc9AhzLS_FJf016h8eikobjGrxtdpQAz5rqNgnnb2jqjFtb3d22b7lWvzm1mqm3lGImcnIBy9FvTmgy0xMBNWbWG4hYNL3oTWc-RjL_Iu_udfd7wU1t2GOFWxYKaNgpWu7rf0YvLnmQHLC9OySHZ55O53ptoc5dUgq_nnJkPV0r_esMh6UBJtBjjgEI10Y_9gWEM_904jZJjEbfEIXf-5sqPGrXECZGLDUBxBWdifE3h1irqWjpG18Zvkt7cDZJAIf_YzVb3YhpwLLgo91C8DmijqVZHkLLnGClaGFuDNxoF1UMhxiLqox6F9pef4N1IT7CuEgNakwEytt7aSCOj59Xq-1ZKpw0ChuwW39hAhr2SgKOlsxNZn60AZJDGmgZPdMfzfbqOPUTO_WnUUD9m-RInMw-LoklbxvvQKN1aaFGWpfOdNH36JqqmcsHM9eh36vnCUaJjOWM8HCSatxdmBhONZbS823pESOLNguQ3Xrc0b1XkzcOg0nl4UiLsirNbgi87sQQ5A81ppROBwHbEFKal8hTUaxHIciBF_cF73qNWeVPzw9RJtLmbxdh7sAy-9sE2rR-Zpa89jLLOso7N_XTLdqkZ5abQ2uHNFul0R6xpgGPT_7WdeBbU2XE7rhf7Wu660wHraE1I4m65p6bA-abNKh4DFMr2IAKbtGPvQNWH_znnRMr2eP0IQyjMf-vuHEC3d0hMiLr3eFPM5M2q77gH64MPeTI2_eFzx2LwdJSRTnzTkx1YqcYO1Rdr6jSwNWvKEcG7zMq1XDwVyAAIABAAAACAAA; buid=AQABAAEAAACEfexXxjamQb3OeGQ4Gugv_e7HU2DC67f9ZT1w6JtNIX6RU4y7-AD0iS8Q-EMSNNF--mWsGgpRIAXhU5JTmiXPK_VVdFzsOJNYu1yG6L2qVHYa73j3-hwhFHaI6AhmtJE_YGVDxn8rRFUnggpnprTwz2nXoy9pjlrvlxYye3I_Ii1VAYP3SHsZf8Ufb2bFv7sgAA; CCState=Q2xFS1FXeHBiaTR5TG14cFFHNXZhMmxoTFhOaVpXeHNMbU52Ylh4aGNIQTZNREF3TURBd01ETXRNREF3TUMwd1ptWXhMV05sTURBdE1EQXdNREF3TURBd01EQXdFZ0VBR2drSjNzTHo0aktBMWtnS1VRcEJiR2x1TGpJdWJHbEFibTlyYVdFdGMySmxiR3d1WTI5dGZHRndjRG80TnpGak1ERXdaaTAxWlRZeExUUm1ZakV0T0ROaFl5MDVPRFl4TUdFM1pUa3hNVEFTQVFBYUNRbDN6Q0NYWDMvV1NCSVNDaENlSnNWNWJjU2hTNWdpRThsTU5CY1dHZ2tKZHlyeFNXQi8xa2c9; SignInStateCookie=CAQABAAIAAACEfexXxjamQb3OeGQ4Gugvap6ODt0kskDVUvdZ7XBm561DsYm5nMwTzld_6QxAI4mT_H5VmR8zPRLRkx4lMXEfYcPAXSbVYDMG6UIHR7wx-s4QxNhFQB5CVau5KTo-nAbaftqx2AS59t22bEca_WhZTO5ZAlrAWecnwDWYmMz6XGVbhxKuiVeAJbKPkXYKP1Z_qb6WAn_0CrsXKG6o8s2wVbejfz1HE0L8lMDyLfDj8gx3TFxUtXKxCMUzf1UjSQcSr8G0zkW_ueoJesMLRrHJEQL8MLMzJJu5G46xK0BDK9UsvodDbB4pGvEsI5m442-hoouJGUy2c8O3IVUZbJ_fL74adAHSrs10Hm0NK9f-H-F-SKMqHKvRsPv8DUIdb6V8jJL0-tw8Mzqx3Lx99pIodbKxfJ6tQpHFGTT2VOvOGiAA; fpc=AXrEb206QC1HgjZAfDM7p1F5nfwWAQC_8tZJYH_WCA; x-ms-gateway-slice=012"
	print client_id
	post_data = {
	"grant_type":"authorization_code",
	"client_id": client_id,
	"response_mode": "form_post",
	"response_type": "code id_token",
	"scope": "openid profile",
	# "state": "OpenIdConnect.AuthenticationProperties=NlVJC5Uf-Kkk3Q9ANvOuJFT9NCz4QIGWGQHM5Kd-kMqMFDeFZaRMwZ9Wg0xtNTd6QqKNIYQRODzNUO_no2nlaa1Hzb4QkhMvBIs069c8DxxGSNqruXPB0-1hrimbIW6GiVp8OXRGBCKyoAgcDYMcnQ",
	# "nonce": "636836448862924145.YmQ1MWYyNDMtYjg5Mi00NDJkLWEzYWMtMTkxNTU4NjE1NzRhMzE1YjlhZjYtMGM0NS00YmMzLWI5ZDUtYjExNDIwZDlkMDdj",
	"site_id": "500453",
	"redirect_uri": "https://app.powerbi.com/home",
	"post_logout_redirect_uri": "https://app.powerbi.com/home",
	"resource": "https://analysis.windows.net/powerbi/api",
	"nux": 1,
	"msafed": 0,
	}
	headers = {
	"Accept": "text/json",
	"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8;application/x-www-form-urlencoded",
	"Accept-Encoding": "gzip, deflate, br",
	"Accept-Language": "en-US,en;q=0.9",
	"Cache-Control": "max-age=0",
	"Connection": "keep-alive",
	"Host": "login.microsoftonline.com",
	"Referer": "https://login.microsoftonline.com/login.srf?client-request-id=4cd6dba6-6fc5-4cac-81f2-36b5323d843b",
	"Upgrade-Insecure-Requests": "1",
	"Cookie": Cookie,
	"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36"
	}
	try:
		response = requests.post(url, data=post_data, headers=headers)
		if str(response.status_code) == '200':
			printInfo(response.headers)
			printInfo(response.text)
	except Exception as e:
		printInfo(e)
	

def main():
	startCheckTime,endCheckTime = get_parser()
	extend_expires(client_id,Cookie)
	common_class = common(startCheckTime,endCheckTime)
	powerBIOperation_class = powerBIOperation()
	all_json_data = powerBIOperation_class.getFctDadaFromPowerBI(common_class)
	if len(all_json_data) == 0:
		printInfo("No data found from web ui ")
		sys.exit(1)
	else :
		powerBIOperation_class.saveFTCToExcel(all_json_data,"FTC_3Month_Rolling_Average")
		sys.exit(0)

if __name__ == '__main__':

	main()