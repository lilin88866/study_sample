# python_json.py
import json
import ldap
import types
import json
import requests
from requests.packages.urllib3.exceptions import InsecureRequestWarning


# print json_str["results"][0]["result"]["data"]["dsr"]["DS"][0]["PH"][0]["DM0"][0]
# print json.dumps(json_str,indent=4)  

# url="""https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce?filter=organization/DU in ('MN 4G RAN') and organization/TRIBE in ('MN 4G RAN A%26S') and IS_MN_DIM/IS_MN in ('YES') and FCC_OR_CNN_DATE_DIM/YMD ge 2018-01-15 and FCC_OR_CNN_DATE_DIM/YMD le 2019-01-08"""
token="Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSIsImtpZCI6Im5iQ3dXMTF3M1hrQi14VWFYd0tSU0xqTUhHUSJ9.eyJhdWQiOiJodHRwczovL2FuYWx5c2lzLndpbmRvd3MubmV0L3Bvd2VyYmkvYXBpIiwiaXNzIjoiaHR0cHM6Ly9zdHMud2luZG93cy5uZXQvNWQ0NzE3NTEtOTY3NS00MjhkLTkxN2ItNzBmNDRmOTYzMGIwLyIsImlhdCI6MTU0Njk5MzQ4NSwibmJmIjoxNTQ2OTkzNDg1LCJleHAiOjE1NDcwODAxODQsImFjY3QiOjAsImFjciI6IjEiLCJhaW8iOiJBU1FBMi84SkFBQUFNTStEai9Dd2JPdlNoWUxvT1VHdi9jZGUvUmd5aWZsT0tPS1Y4RGVLODlzPSIsImFtciI6WyJ3aWEiXSwiYXBwaWQiOiI4NzFjMDEwZi01ZTYxLTRmYjEtODNhYy05ODYxMGE3ZTkxMTAiLCJhcHBpZGFjciI6IjIiLCJmYW1pbHlfbmFtZSI6IkxpIiwiZ2l2ZW5fbmFtZSI6IkxpbiIsImluX2NvcnAiOiJ0cnVlIiwiaXBhZGRyIjoiMTMxLjIyOC4yLjYiLCJuYW1lIjoiTGksIExpbiAyLiAoTlNCIC0gQ04vSGFuZ3pob3UpIiwib2lkIjoiYTgyNzlmNjctZDAwMC00MWI0LTkyZTMtMzJkNjRiOTAwMDk0Iiwib25wcmVtX3NpZCI6IlMtMS01LTIxLTE1OTMyNTEyNzEtMjY0MDMwNDEyNy0xODI1NjQxMjE1LTExNDcxNzkiLCJwdWlkIjoiMTAwM0JGRkQ5MzYzNjNCNCIsInNjcCI6InVzZXJfaW1wZXJzb25hdGlvbiIsInN1YiI6ImhpUkcwNkFvR0huRlBXOXo1QkxCakp6WDRTQS1GV1YtZUhFVnh3cTc4UjgiLCJ0aWQiOiI1ZDQ3MTc1MS05Njc1LTQyOGQtOTE3Yi03MGY0NGY5NjMwYjAiLCJ1bmlxdWVfbmFtZSI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInVwbiI6Imxpbi4yLmxpQG5va2lhLXNiZWxsLmNvbSIsInV0aSI6ImhUM014Y1FxaVVHU3pDakRLSG9tQUEiLCJ2ZXIiOiIxLjAifQ.E-1A--gSB9b1Nx_bVLnu1w4dXET4wUDylgOL7U6jO62zJKYtXj_oXDP-muNyz-LJFfijO05-iLhpNkT-NrkaI6pfApmktWDx45VKfz0yS9V4ajL55gGKy3r6niIYVUHuxvizra3CT0XFHl-ggaItVBe2WE0NqIQ93Pa_aOB_4nDniIyvduboUE_jsFzfOhuU-0ea7AIy3c3yOhda0fOBYfTLoHqrZMgYVkft5gcEuiK4UxvzjhC1AoSg4_tZqBHKf_oyPSWixFqHpib2LNn4eejWCQtFz_UG9D7oWYpiIufEQ5zhXsbp-8WU_ibL6TPjeHzhX0RZO1Q2sBCn153rOA"
url="https://wabi-north-europe-redirect.analysis.windows.net/explore/querydata"
request_header={
				"Accept": "application/json, text/plain, */*",
				"Accept-Encoding": "gzip, deflate, br",
				"Accept-Language": "en-US,en;q=0.9",
				"ActivityId": "a2bda984-fd0b-4bf0-9943-297e6e7632f0",
				"Authorization": token,
				"Connection": "keep-alive",
				"Content-Type": "application/json;charset=UTF-8",
				"Host": "wabi-north-europe-redirect.analysis.windows.net",
				"Origin": "https://app.powerbi.com",
				# "Referer": "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectionbd72c261505db827e17c",
				"Referer": "https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce",
				"User-Agent": "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/65.0.3325.181 Safari/537.36",
				"X-PowerBI-User-GroupId": ""
			}
requests_Session=requests.Session()
request_payload={"queries":[{"Query":{"Commands":[{"SemanticQueryDataShapeCommand":{"Query":{"Version":2,"From":[{"Name":"w","Entity":"where_found"},{"Name":"w1","Entity":"where_should_be_found"},{"Name":"f","Entity":"Fault_list"}],"Select":[{"Column":{"Expression":{"SourceRef":{"Source":"w"}},"Property":"category"},"Name":"where_found.category"},{"Column":{"Expression":{"SourceRef":{"Source":"w1"}},"Property":"category"},"Name":"where_should_be_found.category"},{"Arithmetic":{"Left":{"Measure":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"FaultNumber"}},"Right":{"ScopedEval":{"Expression":{"Measure":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"FaultNumber"}},"Scope":[]}},"Operator":3},"Name":"Fault_list.FaultNumber"},{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"RELEASE"},"Name":"Fault_list.RELEASE"}],"Where":[{"Condition":{"Not":{"Expression":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"w"}},"Property":"category"}}],"Values":[[{"Literal":{"Value":"null"}}]]}}}}},{"Condition":{"Not":{"Expression":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"IS MN"}}],"Values":[[{"Literal":{"Value":"'NO'"}}]]}}}}},{"Condition":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"CNNFilter"}}],"Values":[[{"Literal":{"Value":"'Exclude CNN'"}}]]}}},{"Condition":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"LEFTSHIFT_PRODUCT"}}],"Values":[[{"Literal":{"Value":"'SRAN - SBTS'"}}]]}}},{"Condition":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"HW_PRODUCT_DU"}}],"Values":[[{"Literal":{"Value":"'MN BB'"}}]]}}},{"Condition":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"TYPE"}}],"Values":[[{"Literal":{"Value":"'DCT'"}}],[{"Literal":{"Value":"'Documentation'"}}],[{"Literal":{"Value":"'Hardware'"}}],[{"Literal":{"Value":"'JIRA'"}}],[{"Literal":{"Value":"'Software'"}}]]}}},{"Condition":{"In":{"Expressions":[{"Column":{"Expression":{"SourceRef":{"Source":"f"}},"Property":"AttachFilter"}}],"Values":[[{"Literal":{"Value":"'Exclude Attach'"}}]]}}}]},"Binding":{"Primary":{"Groupings":[{"Projections":[0],"Subtotal":1}]},"Secondary":{"Groupings":[{"Projections":[1,2],"Subtotal":2}]},"DataReduction":{"DataVolume":3,"Primary":{"Window":{"Count":100}},"Secondary":{"Top":{"Count":100}}},"Version":1}}}]}}],"modelId":4715149}

# try:
# 	resp=requests_Session.post(url,headers=request_header,data=json.dumps(request_payload))
# 	# print (resp.text)
# 	if str(resp.status_code) == '200':
# 		print("sucess")
# except Exception as e:
# 	print (e)


url="""https://app.powerbi.com/groups/me/apps/ffacf379-c9b8-41a4-894d-d9258cfd7421/reports/ed0949db-1d04-440d-8e8b-96ddec24dbce/ReportSectiona7e708393d114f7fa2ce?
filter=organization/DU in ('MN 4G RAN') and organization/TRIBE in ('MN 4G RAN A%26S') and IS_MN_DIM/IS_MN in ('YES') and FCC_OR_CNN_DATE_DIM/YMD ge 2018-01-15 and FCC_OR_CNN_DATE_DIM/YMD le 2019-01-08"""

requests_Session=requests.Session()
headers = {'content-type': 'application/json'}
try:
	resp=requests_Session.get(url,headers=headers)
	resp_json=resp.getresponse
	print (resp_json)
	if str(resp.status_code) == '200':
		print("sucess")
except Exception as e:
	print (e)