# python_staticmethod.py
# -*- coding: utf-8 -*-
class Bird:
    # staticmethod修饰的方法是静态方法
    @staticmethod
    def info (p):
        print('静态方法info: ', p)

if __name__ == '__main__':
	cb=Bird()
	print cb.info("info_class_obj")
	print Bird.info("info_class_name")