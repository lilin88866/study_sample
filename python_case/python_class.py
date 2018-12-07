# python_class.py
class test():
	"""docstring for ClassName"""
	def __init__(self, arg):
		self.arg = arg
		self.__arg_test = arg
	def tests(self):
		print self.arg
		print self.__arg_test
	def sum(self,a,b):
		return self.__sum(a,b)
	def __sum(self,a,b):
		return a+b
if __name__ == '__main__':
	testclass=test("qqq")
	testclass.tests()
	print testclass.arg
	# print testclass.__arg_test
	print testclass.sum(1,3)
	print testclass.__sum(1,3)