
class local2cellConfig():
	"""docstring for local2cellConfig"""
	def __init__(self):
	

		self._config  = {
						"2pipe2dsp":{
									"ETypeOfAntennaBus_Rp3":1,
									"rocModeOn":0,
									"numOfLocalCells":3,
									
									"cell_0":{ 

											"localCellResourceId":1,   
											"radioSiteId":                 0,
											"mimoState":                  0,
											"vamCsetIndex" :              0,
											"vamRotationPeriod" :          0,
											"tCellAdjustment" :            0,
											"controlMessageNodeAddress" :  0,
											"numOfRxAntennasInLocalCell" : 2,

											"rxAntennaNodeAddress"   :[0x81,0x82,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxLinkIndex"            :[0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxCarrierIndex"         :[0x01,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00]


										},

									"cell_1":{

											"localCellResourceId":     2,   
											"radioSiteId":                 0,
											"mimoState":                  0,
											"vamCsetIndex" :              0,
											"vamRotationPeriod" :          0,
											"tCellAdjustment" :            0,
											"controlMessageNodeAddress" :  0,
											"numOfRxAntennasInLocalCell" : 2,

											"rxAntennaNodeAddress"   :[0x83,0x84,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxLinkIndex"            :[0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxCarrierIndex"         :[0x02,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00]

									},

									"cell_2":{

											"localCellResourceId":     3,   
											"radioSiteId":                 0,
											"mimoState":                  0,
											"vamCsetIndex" :              0,
											"vamRotationPeriod" :          0,
											"tCellAdjustment" :            0,
											"controlMessageNodeAddress" :  0,
											"numOfRxAntennasInLocalCell" : 2,

											"rxAntennaNodeAddress"   :[0x85,0x86,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxLinkIndex"            :[0x01,0x01,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00],
											"rxCarrierIndex"         :[0x02,0x01,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00,0x00]

									}
								}
						}

		

	def getDeploymentConfigValue(self,deployment,par,cellIndex = None):

		ret = self._config[deployment][par] if cellIndex == None else self._config[deployment][cellIndex][par]

		return ret
	def getCelllocalCellResMapToBusDict(self,deployment,cellIndex = "cell_0"):

		print deployment
		ret = self._config[deployment][cellIndex]
		return ret


if __name__ == '__main__':

	# local2cellConfig = local2cellConfig().getDeploymentConfigValue("2pipe2dsp","rxAntennaNodeAddress","cell_2")
	local2cellConfig1 = local2cellConfig().getCelllocalCellResMapToBusDict("2pipe2dsp","cell_0")
	print local2cellConfig1