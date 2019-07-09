import time
 
def timeit(func):
	print ("111")
	def wrapper():
		print ("222")
		start = time.clock()
		func()
		print ("333")
		end =time.clock()
		print ('used:', end - start)
	return wrapper

 
@timeit
def foo():
    print ('in foo()')
 
foo()


print ("end foo()")
print ("##############################################################")
##############################################################
import datetime
def log(text):
	print ("111")
	def decorator(func):
		print ("222")
		def wrappe(*args, **kw):
			"wrapper"
			print("args",args)
			print("kw",kw)
			print('%s %s():' % (text, func.__name__))
			# return func(*args, **kw)
			func()
			return wrappe
		print ("333")
		return wrappe
	print ("444")
	return decorator

@log("i will print now")   
def now():
    "now"
    print(datetime.datetime.now())
now()