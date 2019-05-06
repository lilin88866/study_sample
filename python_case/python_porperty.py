#coding=utf-8
# 使用Python的属性函数
import time


def deco(func):
    def wrapper(*args, **kwargs):
        startTime = time.time()
        func(*args, **kwargs)
        endTime = time.time()
        msecs = (endTime - startTime)*1000
        print("time is %d ms" %msecs)
    return wrapper


@deco
def func(a,b):
    print("hello,here is a func for add :")
    time.sleep(1)
    print("result is %d" %(a+b))

@deco
def func2(a,b,c):
    print("hello,here is a func for add :")
    time.sleep(1)
    print("result is %d" %(a+b+c))

class Person(object):
    """"""
 
    #----------------------------------------------------------------------
    def __init__(self, first_name, last_name):
        """Constructor"""
        self.first_name = first_name
        self.last_name = last_name
 
    #----------------------------------------------------------------------
    @property  
    #  property 相当于将函数作为了变量来使用，并且是不可以修改的变量，因为我们将方法变成了属性，我们可以使用正常的点符号访问它。但是，如果我们试图将该属性设为其他值，我们会引发一个AttributeError错误，并且引用的时候只能够像引用变量一样的使用而不可以当函数使用
    def full_name(self):
        """
        Return the full name
        """
        return "%s %s" % (self.first_name, self.last_name)
    @full_name.setter
    def full_name(self,var):
        self.first_name = var
        return "%s %s" % (self.first_name, self.last_name)

if __name__ == '__main__':
    # f = func
    # func2(3,4,5)
    # f(3,4)
    #func()
    person_class=Person("lll","lin")
    # print (person_class.full_name()) 这样调用同样报错 TypeError: 'str' object is not callable
    # person_class.full_name="lilin de" 这样重新赋值会报错AttributeError: can't set attribute
    print (person_class.full_name)
    person_class=Person("lll","lin")
    person_class.full_name="lilin lilin"

    print (person_class.full_name)
