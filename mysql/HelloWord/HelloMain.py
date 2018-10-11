'''
Created on 2012-11-23

@author: getao
'''

if __name__ == '__main__':
    pass

def printMax1(a, b):
    if a > b:
        print a, 'is maximum'
    else:
        print b, 'is maximum'

printMax1(3, 4) # directly give literal values

x = 5
y = 7

printMax1(x, y) # give variables as arguments 


def say(message, times = 1):
    print message * times

say('Hello')
say('World', 5) 

def func1():
    global x

    print 'x is', x
    x = 2
    print 'Changed local x to', x

x = 50
func1()
print 'Value of x is', x 

def func(a, b=5, c=10):
    print 'a is', a, 'and b is', b, 'and c is', c

func(3, 7)
func(25, c=24)
func(c=50, a=100)

def maximum(x, y):
    if x > y:
        return x
    else:
        return y

print maximum(2, 3) 


def printMax(x, y):
    '''lili debug Prints the maximum of two numbers.

    The two values must be integers.'''
    x = int(x) # convert to integers, if possible
    y = int(y)

    if x > y:
        print x, 'is maximum'
    else:
        print y, 'is maximum'

printMax(3, 5)
print 'lilin'
print printMax.__doc__ 
print 'lilinde'

help(printMax)








