'''
Created on 2012-12-29

@author: getao
'''
from Tkinter import *
def add():
    num.set(num.get()+1)
    
app=Tk()
num=IntVar()
num.set(0)
b1=Button(app,text="add",command=add)
b1.pack()
label=Label(app,textvariable=num)
label.pack()
app.mainloop() 