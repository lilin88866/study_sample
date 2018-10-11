'''
Created on 2012-12-29

@author: getao
'''
#-*- encoding=UTF-8 -*-
__author__ = 'fyby'
from Tkinter import *
class App:
    def __init__(self, master):

        frame = Frame(master)
        frame.pack()

        self.button = Button(frame, text="QUIT", fg="red", command=frame.quit)
        self.button.pack(side=LEFT)
        self.hi_there = Button(frame, text="Hello", command=self.say_hi)
        self.hi_there.pack(side=LEFT)

    def say_hi(self):
        print "hi there, this is a class example!"

win = Tk()
app = App(win)
win.mainloop()