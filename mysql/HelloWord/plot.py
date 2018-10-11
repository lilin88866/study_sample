'''
Created on 2012-12-23

@author: getao
'''

# -*- coding: cp936 -*-
#_*_encoding:utf-8_*_
# -*- coding:utf-8 -*-
import matplotlib.pyplot as plt
def main():

        colorList = ['b','g','r','c','m','y','k']

        threadList = [1,2,4,8,10]
        # -*- coding: UTF-8 -*- 
        # -*- coding: gbk -*-
        # -*- coding: utf-8 -*-
        
        #_*_encoding:utf-8_*_
        #_*_coding:utf-8_*_
            
        # x,y×ø±êµÄÃû×Ö
        plt.xlabel('threads')
        plt.ylabel('concurrent')

        plt.title('concurrent test')

        lines = []

        titles = []

        dataList1 = [2,5,7,15,30]

        line1 = plt.plot(threadList, dataList1)
        # set line color and linewidth
        plt.setp(line1, color=colorList[0], linewidth=2.0)
        # line name
        titles.append('Linux')
        lines.append(line1)
        #plot 2# figure
        dataList2 = [2,4,6,18,35]
        line2 = plt.plot(threadList, dataList2)
        plt.setp(line2, color=colorList[1], linewidth=2.0)
        titles.append('FreeBSD')
        lines.append(line2)
        plt.legend(lines, titles)
        plt.show()
        plt.savefig('D:\userdata\getao\My Documents\workspace\Eclipse\HelloWord\test.png', dpi=120)
        #if it is pdf,plt.savefig('/home/workspace/test.pdf')
if __name__ == '__main__':
    main()
    
