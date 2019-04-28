import json
true = "true"

jsondata = {"jobIds":["df031131-e298-46c3-beaa-172e60e2656e"],"results":[{"jobId":"df031131-e298-46c3-beaa-172e60e2656e","result":{"data":{"descriptor":{"Select":[{"Kind":2,"Value":"M0"},{"Kind":1,"Depth":0,"Value":"G0","GroupKeys":[{"Source":{"Entity":"ClosedDateDim","Property":"YearMonth"},"Calc":"G0","IsSameAsSelect":true}]}],"Expressions":{"Primary":{"Groupings":[{"Keys":[{"Source":{"Entity":"ClosedDateDim","Property":"YearMonth"},"Select":1}],"Member":"DM0"}]}}},"dsr":{"Version":2,"DS":[{"N":"DS0","PH":[{"DM0":[{"S":[{"N":"G0","T":1},{"N":"M0","T":3}],"C":["2017\u002f01",38.5]},{"C":["2017\u002f02","27.666666666666668"]},{"C":["2017\u002f03",6]},{"C":["2017\u002f04",9.5]},{"C":["2017\u002f05",8.75]},{"C":["2017\u002f06",8]},{"C":["2017\u002f07",5.4]},{"C":["2017\u002f08",13.5]},{"C":["2017\u002f09","11.771428571428572"]},{"C":["2017\u002f10","14.725806451612904"]},{"C":["2017\u002f11","14.633663366336634"]},{"C":["2017\u002f12","15.969696969696969"]},{"C":["2018\u002f01","21.493150684931507"]},{"C":["2018\u002f02","24.219354838709677"]},{"C":["2018\u002f03","26.361990950226243"]},{"C":["2018\u002f04","23.271844660194176"]},{"C":["2018\u002f05","24.4559585492228"]},{"C":["2018\u002f06","24.310077519379846"]},{"C":["2018\u002f07","37.978021978021978"]},{"C":["2018\u002f08","40.950819672131146"]},{"C":["2018\u002f09","36.196078431372548"]},{"C":["2018\u002f10","17.325581395348838"]},{"C":["2018\u002f11","15.779661016949152"]},{"C":["2018\u002f12","18.474576271186439"]},{"C":["2019\u002f01","19.098360655737704"]}]}],"IC":true}]}}}}]}
# print json.dumps(jsondata)

# print json.dumps(jsondata,sort_keys=True,indent=4)
# print jsondata["results"][0]["result"]["data"]["dsr"]["DS"][0]["PH"][0]["DM0"]
default ="DM0"
new =[]
key ="none"

def paraseJsondata(self,jsondata,key,default):

	for key,value  in jsondata.items():
		if key == default:
			new = value

			return value
		else:
			value = value[0] if type(value) == list else value
			if type(value) == dict:
				ret = paraseJsondata(value,key,default)
				if ret != default:
					return ret
	return default
paraseJsondata(self,jsondata,key,default)