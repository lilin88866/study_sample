On Error Resume Next
'launch manually GPOlogon script if it is reachable

Set objFSO = CreateObject("Scripting.FileSystemObject")
Set oShell = CreateObject("WScript.Shell")
gpologon = "\\nsn-intra.net\netlogon\programs\GPOLogon\ManualLogon.vbs"

If objFSO.FileExists(gpologon) Then
    Call oShell.Run("wscript.exe " & gpologon, 1, True)
Else
'	Put here an action in case file is not found as message "You are not connected to corporate network", etc.
End If