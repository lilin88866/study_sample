'''
Created on 2012-11-25

@author: getao
'''
from ctypes import *
class MainWindow(QtGui.QMainWindow): 
    def __init__(self, parent=None): 
        super(MainWindow, self).__init__(parent) 
        self.yjs = StockInterface.yjInterface(self.winId(), StockInterface.WM_STOCKARRIVE, StockInterface.RCV_WORK_SENDMSG) 
    def closeEvent(self, evt): 
        self.yjs.close() 
        super(MainWindow, self).closeEvent(evt) 
  
    def winEvent(self, msg): 
        if(msg.message != StockInterface.WM_STOCKARRIVE): 
            return False, id(msg) 
        pHeader = cast(msg.lParam, POINTER(StockInterface.RCV_DATA)) 
        dataObject = pHeader.contents 
        if(msg.wParam == StockInterface.RCV_REPORT): 
            for i in range(0, dataObject.m_nPacketNum):             
                f = open('D:\\test.txt', 'w+') 
                f.write(str(dir(dataObject.m_pReportV3.contents))) 
        elif(msg.wParam == StockInterface.RCV_FILEDATA): 
            if(dataObject.m_wDataType == StockInterface.FILE_HISTORY_EX): 
                pass
            elif(dataObject.m_wDataType == StockInterface.FILE_MINUTE_EX): 
                pass
            elif(dataObject.m_wDataType == StockInterface.FILE_POWER_EX): 
                pass
            elif(dataObject.m_wDataType == StockInterface.FILE_BASE_EX): 
                pass
            elif(dataObject.m_wDataType == StockInterface.FILE_NEWS_EX): 
                pass
        elif(msg.wParam == StockInterface.RCV_FENBIDATA): 
            pFb = POINTER(RCV_FENBI) 
            pFb = pointer(lParam) 
            for i in range(0, pFb.m_nCount): 
                pass
        else: 
            return False, id(msg) 
        return True, id(msg) 
  
app = QtGui.QApplication(sys.argv) 
mw = MainWindow() 
mw.show() 
  
sys.exit(app.exec_())
