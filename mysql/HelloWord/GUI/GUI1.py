'''
Created on 2012-12-29

@author: getao
'''

__author__ = 'fyby'
from Tkinter import *
def hello():
    print('hello world!')

win = Tk()
win.title('Hello World')
win.geometry('400x200')

btn = Button(win, text='Click me', command=hello)
btn.pack(expand=YES, fill=BOTH)

mainloop()