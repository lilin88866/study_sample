# python_class_herent.py
class BaseA(object):
	"""docstring for BaseA"""
	def __init__(self):
		# super(BaseA, self).__init__()
		self.argA = "A"
		print "BaseA"
	def printinfo(self):
		print ("=================================")

class BaseB(object):
	"""docstring for BaseB"""
	def __init__(self,parb):
		super(BaseB, self).__init__()
		self.argB = "B"
		self.parb = parb
		print "BaseB",self.parb
		
class Childen(BaseA,BaseB):
	"""docstring for Childen"""
	def __init__(self,arg):
		super(Childen, self).__init__()
		self.argC = "C"
		self.par = arg
		# BaseB(arg)
		BaseB.__init__(self,arg)
		print self.argC,self.argA,self.argB,self.par
		self.printinfo()

child_class = Childen("par")
# print child_class