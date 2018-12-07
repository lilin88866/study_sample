from random import randint 
s = {x: randint(60, 100) for x in 'ABCDEF'} 
print sorted(s.iteritems(), key=lambda x: x[1]) 
print zip(s.itervalues(), s.iterkeys()) 
print sorted(zip(s.itervalues(), s.iterkeys())) 