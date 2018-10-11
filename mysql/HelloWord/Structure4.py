'''
Created on 2012-11-25

@author: getao
'''
from ctypes import *
class T(Structure):
    _fields_=[("a",c_int),("b",c_int)]
    
t=T()
t.a=51
t.b=49