class Base(object):
	def __init__(self):
		print 'Base create'

	def boy_child(self):
		print "boy_child"
class childA(Base):
	def __init__(self):
		print 'creat A ',
		Base.__init__(self)

class childB(Base):
	def __init__(self):
		print 'creat B ',
		super(childB, self).__init__()
	def boy_child(self):
		super(childB,self).boy_child()
		print "super_boy_child"

if __name__ == '__main__':

	base = Base()
	a = childA()
	b = childB().boy_child()