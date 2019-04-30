On Error Resume Next

DIM objSysInfo, objUser, objFSO, objFile
DIM strDate, strFormatDate, strLogFile, strNewmsEEA34
DIM msgResult

SET objSysInfo = CreateObject("ADSystemInfo")
SET objUser = GetObject("LDAP://" & objSysInfo.UserName)
SET objFSO = CreateObject("Scripting.FileSystemObject")

' Format date
strDate = Now
strFormatDate = Year(strDate) & Right("0" & Month(strDate), 2) & Right("0" & Day(strDate), 2)

' Create log file in C:\temp
strLogFile = "C:\temp\FMOUserSwitch.log"
If Not objFSO.FileExists(strLogFile) Then
   SET objFile = objFSO.CreateTextFile(strLogFile, True)
Else
   SET objFile = objFSO.OpenTextFile(strLogFile, 8, True)
End If

' Write logged on user info
objFile.WriteLine "Date: " & now()
objFile.WriteLine "Domain: " & objSysInfo.DomainDNSName
objFile.WriteLine "Computer: " & objSysInfo.ComputerName
objFile.WriteLine "User DN: " & objSysInfo.UserName

If InStr(UCase(objUser.extensionAttribute10), "EX-ALU") <> 0 Then
   ' extensionAttribute10 contains "EX-ALU"
   objFile.WriteLine "EX-ALU: Yes"
   ' msExchExtensionAttribute34 contains "USR_SWITCHED"
   If InStr(UCase(objUser.msExchExtensionAttribute34), "USR_SWITCHED") <> 0 Then
      objFile.WriteLine "USR_SWITCHED: Yes"
   Else
      objFile.WriteLine "USR_SWITCHED: No"
      objFile.WriteLine "Old msEEA34: " & objUser.msExchExtensionAttribute34
      
      ' Prompt to get user confirmation before update msEEA34
		msgResult = MsgBox ("We noticed that you are logging into Nokia-INTRA domain with your Nokia-INTRA username while your primary account is still within EMEA / NA02 /AP01 domain." & vbCrLf & vbCrLf & _
		"If this is your only PC, please press Ok to proceed with changing your Nokia-INTRA account as your primary account." & vbCrLf & vbCrLf & _
		"If you have additional PCs which are not yet migrated to Nokia-INTRA, please choose one of the following:" & vbCrLf & _
		"-Press Ok to proceed with changing your Nokia-INTRA account as your primary account. In this case you will not be able to use O365 applications (like Outlook and OWA) on your additional PCs connected to Nokia network until they are migrated." & vbCrLf & _
		"-Press Cancel to abort this process. In this case your primary account will not be switched. You can continue to use O365 applications on this PC. Please click Ok as soon as possible to complete the account switch.", vbOKCancel, "Confirmation")
		Select Case msgResult
         Case vbOK
            ' Overwrite msEEA34 value
            strNewmsEEA34 = "WS_MIGRATION NONSTD_FMO " & strFormatDate
            objUser.Put "msExchExtensionAttribute34", strNewmsEEA34
            objUser.SetInfo
            
            objFile.WriteLine "Confirmation: Yes"
            objFile.WriteLine "New msEEA34: " & strNewmsEEA34
         Case vbCancel
            objFile.WriteLine "Confirmation: Cancelled"
      End Select
   End If
Else
   objFile.WriteLine "EX-ALU: No"
End If

objFile.WriteLine ""
objFile.Close