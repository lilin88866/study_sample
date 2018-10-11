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

def about1():
    print('I am developer')
    
def about():
    w = Label(root,text="Developers thank list\nfuyunbiyi\nfybyHas not appeared yet girlfriend\nhttp://www.programup.com")
    w.pack(side=TOP)

menubar = Menu(root)


#create menu file,and place it to top
filemenu = Menu(menubar,tearoff=0)
filemenu.add_command(label="Open", command=hello)
filemenu.add_command(label="Save", command=hello)
filemenu.add_separator()
filemenu.add_command(label="Exit", command=root.quit)
menubar.add_cascade(label="File", menu=filemenu)

#create menu Edit
editmenu = Menu(menubar, tearoff=0)
editmenu.add_command(label="Cut", command=hello)
editmenu.add_command(label="Copy", command=hello)
editmenu.add_command(label="Paste", command=hello)
menubar.add_cascade(label="Edit",menu=editmenu)
#create menu Help
helpmenu = Menu(menubar, tearoff=0)
helpmenu.add_command(label="About", command=about)
menubar.add_cascade(label="Help", menu=helpmenu)

#show menu
root.config(menu=menubar)

mainloop()