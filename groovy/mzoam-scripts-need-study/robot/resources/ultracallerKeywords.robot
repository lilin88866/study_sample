# This implementation based on similar implementation in PET testing.
# Original implementation is taken from the UC_skw.robot file.

*** Settings ***
Library           String
Library           Collections
Library           ../libraries/UltracallerClient.py    uri=http://${ULTRACALLER_IP}/uc/taf.php    token=${API_TOKEN}
		
*** Variables ***

*** Keywords ***

Check Device Online
    [Arguments]    ${imei}
    ${json}=    device_status    ${imei}
    Log    ${json}
    ${json}=    evaluate    json.loads('''${json}''')    json
    ${key}=	Get Dictionary Keys	${json}
    Log Many    &{json}[deviceInfo]
    ${json}=    Set Variable    &{json}[deviceInfo]
    Log    @{json}[0]
    ${json}=    Set Variable   	@{json}[0]	
    Log    &{json}[lastSeen]
    ${last_seen}=    	Set Variable    &{json}[lastSeen]
    ${status}=    Evaluate	-1 < ${last_seen} < 22
    Log    ${status}
    Should Be True    ${status}    msg=UE is not Online! Last seen ${last_seen} seconds ago...

Check Test Exists
    [Arguments]    ${ultracaller_test_name}
    ${json}=    get_available_test_names
    ${json}=    evaluate    json.loads('''${json}''')    json
    ${keys} =	Get Dictionary Keys	${json}
    :FOR    ${key}    IN    @{keys}
    \    ${values} =	Get From Dictionary	${json}   ${key}
    \    ${status}=    For Loop Testcase    ${values}    ${ultracaller_test_name}
    \    Return From Keyword If    '${status}' == 'True'    True
    [return]    False

For Loop Testcase
    [Arguments]    ${values}    ${ultracaller_test_name}
    :FOR    ${value}    IN    @{values}
    \    Log    ${value}
    \    Log    &{value}[name]
    \    Return From Keyword If    '&{value}[name]' == '${ultracaller_test_name}'    True
    [return]    False

Run UC Test Case
     [Arguments]    ${imei}    ${ultracaller_test_name}	
     ${json}=    start_test    ${imei}     ${ultracaller_test_name}
     Log    ${json}
     Should Contain     ${json}     ${ultracaller_test_name} 
     ${json}=    evaluate    json.loads('''${json}''')    json
     ${key}=	Get Dictionary Keys	${json}
     Log Many    &{json}[test]
     ${json}=    Set Variable    &{json}[test]
     Log    @{json}[0]
     ${json}=    Set Variable   	@{json}[0]	
     Log    &{json}[testId]
     ${test_id}=    	Set Variable    &{json}[testId]
     [return]    ${test_id}

Get UC Test Status
     [Arguments]    ${imei}    ${test_id}
     ${json}=    get_test_status    ${imei}     ${test_id}
     Log    ${json} 
     Should Contain     ${json}     completed

Get UC Test Result
     [Arguments]    ${imei}    ${test_id}
     ${json}=    get_test_result    ${imei}     ${test_id}
     Log    ${json}
     Should Contain     ${json}     testResult    msg=Response from UltraCaller didn't contain testResult - check case
     Should Not Contain    ${json}    "status":"error"    mgs=Response from UltraCaller contains status:error - check case!!
     ${json}=    evaluate    json.loads('''${json}''', strict=False)    json
     ${key}=	Get Dictionary Keys	${json}
     Log Many    &{json}[testResult]
     ${json}=    Set Variable    &{json}[testResult]
     Set Global Variable    ${UC_TEST_RESULT}    ${json}
     :FOR    ${value}    IN    @{json}
     \    Log    ${value}
     \    Log    &{value}[status]
     \    Return From Keyword If    '&{value}[status]' == 'success'    &{value}
     [return]    False

Unassign All UltraCaller Tests
     [Arguments]    ${imei}
     ${json}=    unassignAllTests    ${imei}
     Log    ${json}