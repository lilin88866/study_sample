class Function(object):
    # 在类定义中定义变量
    cls_variable = "class varibale"

    def __init__(self):
        # 在构造函数中创建变量
        self.__instance_variable = "instance variable"
        print(self.__instance_variable)

    def instance_method(self):
        print(self.cls_variable)
        print(self.__instance_variable)
        print("this is a instance method")

    @staticmethod
    def static_method():
        print(Function.cls_variable)
        print(Function.__instance_variable)    #此处会报错，无法访问实例变量
        print("this is a static method")

    @classmethod
    def class_method(cls):
        print(cls.cls_variable)
        # print(cls.__instance_variable)   此处会报错，无法访问实例变量
        print("this is a class method")

    @classmethod
    def set_class_variable(cls):
        cls.cls_variable = 'new class variable'
        print ("cls.cls_variable:",cls.cls_variable)

    def set_instace_varibale(self):
        self.__instance_variable = 'new instance varibale'
        print ("self.__instance_variable:",self.__instance_variable)

#  类实例可以调用类方法和静态方法
function1 = Function()
print ("========= Function()==========")
function1.set_class_variable()
print ("=========function1.set_class_variable()==========")
function1.class_method()
print ("=========function1.class_method()==========")
function1.instance_method()
print ("=========function1.instance_method()==========")
function1.static_method()
print ("=========function1.static_method()==========")

function2 = Function()
print ("=========function2.static_method()==========")
function2.set_instace_varibale()
print ("=========function2.set_instace_varibale()==========")
function2.class_method()
print ("=========function2.class_method()==========")
function2.instance_method()
print ("=========function2.instance_method()==========")
function2.static_method()
print ("=========function2.static_method()==========")