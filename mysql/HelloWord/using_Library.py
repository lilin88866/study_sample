'''
Created on 2012-11-25
import os
os.chdir("D:\\userdata\\getao\\My Documents\\workspace\\Eclipse\\HelloWord")
@author: getao
'''
# Filename: cat.py  using_Library.py

import sys

def readfile(filename):
    '''Print a file to the standard output.'''
    f = file(filename)
    while True:
        line = f.readline()
        if len(line) == 0:
            break
        print line, # notice comma
    f.close()

# Script starts from here
if len(sys.argv) < 2:
    print 'No action specified.'
    #sys.exit()

if sys.argv[0].startswith('--'):
    option = sys.argv[1][2:]
    # fetch sys.argv[1] but without the first two characters
    if option == 'version':
        print 'Version 1.2'
    elif option == 'help':
        print '''\
This program prints files to the standard output.
Any number of files can be specified.
Options include:
  --version : Prints the version number
  --help    : Display this help'''
    else:
        print 'Unknown option.'
    sys.exit()
elif sys.argv[0].startswith('--'):
    for filename in sys.argv[1:]:
        readfile(filename)
else:
    pass        
#======================================
listone = [2, 3, 4]
listtwo = [2*i for i in listone if i > 2]
print listtwo 

#==========================================
def powersum(power, *args):
    '''Return the sum of each argument raised to specified power.'''
    total = 0
    for i in args:
        total += pow(i, power)
    return total

print powersum(2, 3, 5)

#===============================================
# Filename: lambda.py

def make_repeater(n):
    return lambda s: s*n

twice = make_repeater(2)

print twice('word')
print twice(5) 

#=============================================
exec 'print "Hello World"'

eval('2*3')

#============================================
mylist = ['item']
assert len(mylist) >= 1
mylist.pop()
assert len(mylist) >= 1

i = []
i.append('item')
`i`
repr(i)

 

