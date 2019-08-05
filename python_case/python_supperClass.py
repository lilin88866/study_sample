class baseClass(object):
	agend = []
	def __init__(self, name):
		self.name = "baseClass"
		self.nametest = "nametest"
		print ("1baseClass")

	def baseClassFun(self):
		print ("baseClassFun"+self.name)

	@classmethod
	def infoma(cls):
		print(cls.__name__)
		# print(dir(cls))

	@staticmethod
	def staticmethodtest():
		print(baseClass.agend)
		# print(dir(cls))


class childClass(baseClass):
	agend = ['fujian']
	def __init__(self, name):
		super().__init__(name)
		self.name = name
		print ("childClass", self.name, "============",self.nametest, self.baseClassFun())


if __name__ == '__main__':
	print (childClass.agend)
	print(f"===========call=childClass('lilin')=====================")
	call=childClass("lilin")
	print("======call.baseClassFun()====")
	call.baseClassFun()
	print("======baseClass('baseClassFun'))====")
	bclass = baseClass("baseClassFun")
	childClass.agend.extend(["hangzhou", 'shuzhou'])
	print (childClass.agend)
	childClass.agend2=["hangzhou2", 'shuzhou2']
	print(childClass.agend2)
	childClass.agend.extend(childClass.agend)
	print(childClass.agend2)
	print(dir(childClass))
	print(f'===================>@classmethod')
	call.infoma()
		
	print(f'===================>@staticmethodtest')
	staticcla = baseClass("test2")
	staticcla.staticmethodtest()
		