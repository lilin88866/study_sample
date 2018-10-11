'''
Created on 2012-12-29

@author: getao
'''
#-*- encoding=UTF-8 -*-
__author__ = 'fyby'
from Tkinter import *

root = Tk()

def hello():
    print('hello')


menubar = Menu(root)
menubar.add_command(label="Hello!", command=hello)
menubar.add_command(label="Quit!",command=root.quit)

root.config(menu=menubar)

mainloop()