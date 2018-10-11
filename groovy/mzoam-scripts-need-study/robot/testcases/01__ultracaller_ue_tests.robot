*** Settings ***
Library           String
Library           Collections
Resource          ../resources/ultracallerKeywords.robot
Resource          ../resources/supportKeywords.robot

Suite Setup       Make Needed Prechecks
Suite Teardown    Unassign Used Tests


*** Variables ***
${IMEI}                     xxxx
${ULTRACALLER_IP}           xxxx
${API_TOKEN}                xxxx
${UE_WAIT_TIME}             5min


*** Test Cases ***
Load Web Page
    [Tags]    CBTS_ST    UltraCaller
    Load Web Page Test    MZ-load-web-page


*** Keywords ***
Unassign Used Tests
    Log    Unassign Used Tests    console=True
    Unassign All UltraCaller Tests    ${IMEI}
    Stop Wireshark Monitoring

Make Needed Prechecks
    Log    Make Needed Prechecks    console=True
    Start Wireshark Monitoring    UltraCaller
    ${status}=    Check Test Exists    MZ-load-web-page
    Should Be True    ${status}     msg=Testcase 'MZ-load-web-page' not found from UltraCaller!
    wait until keyword succeeds    ${UE_WAIT_TIME}    10s    Check Device Online    ${IMEI}
    Log    Prechecks done    console=True

Load Web Page Test
    [Arguments]    ${test_name}
    Log    \nLoad Web Page Test    console=True
    ${test_id}=    wait until keyword succeeds    2x    150s    Run Load Web Page Test Case    ${test_name}
    &{value}=    Get UC Test Result    ${IMEI}    ${test_id}
    Log    ${value}
    Should Not Contain    ${value}    False
    Log    &{value}[status]
    Should Contain    &{value}[status]    success    msg=Web page loading failed!
    Log    Load Web Page Test complete   console=True

Run Load Web Page Test Case
    [Arguments]    ${test_name}
    ${test_id}=    Run UC Test Case    ${IMEI}    ${test_name}
    wait until keyword succeeds    2min    10s    Get UC Test Status    ${IMEI}    ${test_id}
    [return]    ${test_id}