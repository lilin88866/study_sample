*** Settings ***
Library           String
Library           OperatingSystem
Library           Selenium2Library
Library           XvfbRobot
Library           hran_ncir
Library           SSHLibrary
Library           Collections
Resource          ../resources/ws_monitoring.robot
Resource          ../resources/supportKeywords.robot

Suite Setup
Suite Teardown

Test Setup          Start Wireshark Monitoring    ${TEST NAME}

Test Teardown       Stop Wireshark Monitoring And Take Screenshot    ${OAM.addr}    ${TEST NAME}

*** Variables ***
${CBTS_NAME}                xxxx

${Controller.username}      xxxx
${Controller.password}      xxxx
${Controller.ip}            xxxx
${Controller.auth_url}      https://${Controller.ip}:5000/v2.0/
${Controller.project_id}    xxxx
${OAM.addr}                 xxxx
${OAM.user}                 xxxx
${OAM.pw}                   xxxx
${CCP.addr}                 xxxx
${CES.addr}                 xxxx
${UES.addr}                 xxxx

&{Instance}                 oam_name=${CBTS_NAME}-OAM-0    ccp_name=${CBTS_NAME}-CCP-0    ues_name=${CBTS_NAME}-UES-0    ces_name=${CBTS_NAME}-CES-0    epc_name=EPC    epc_ip_address=extnet-vxlan-0   fronthoul=extnet-vxlan-1

${BROWSER}                  firefox
${SNAPSHOT_TIMEOUT}         10min
${LOCAL_USE}                False


*** Test Cases ***

Snapshot
    [Tags]    CBTS_ST
    Take And Validate Snapshot

*** Keywords ***
Check If Snapshot File Exists
    Log    Check If File Exists.    console=True
    Wait Until Keyword Succeeds    2x    30s    Open SSH Connection And Log In    sshSnapshot
    ${output}=    Execute Command    find /opt/nokia/SS_MzOam/cloud-siteoam/siteoam/logs -name Snapshot_env* | wc -l
    ${first_line}=    Get Line    ${output}    0
    run keyword if    '${first_line}'=='0'    run keywords    Fatal Error
    Check File Content
    Switch Connection       sshSnapshot
    Close Connection
    Log    Connection closed.    console=True

Check File Content
    Log    Check File Content.    console=True
    ${file_list}=     Execute Command    unzip -l /opt/nokia/SS_MzOam/cloud-siteoam/siteoam/logs/Snapshot_env*.zip
    Log    ${file_list}    console=True
    # List below which files should be found in snapshot file.
    Should Contain    ${file_list}    RAC/racoam_snapshot.zip
    Should Contain    ${file_list}    RAP-1/nodeoam_snapshot_FSM1.zip
    Should Contain    ${file_list}    OAMLogs/logs/SiteOAM/startup_SITEOAM.log

Take And Validate Snapshot
    Open Snapshot Page
    Save snapshot
    Log Out
    Megazone close
    Check If Snapshot File Exists

Open Snapshot Page
    run keyword if    '${LOCAL_USE}==True'    Set Local Browser Options
    Wait Until Keyword Succeeds    3x    60s    Megazone Open And Login    ${OAM.addr}    browser=${BROWSER}    wait_load=false
    Log    Megazone open and login called.    console=True
    Go To    https://${OAM.addr}/index.html#tab=snapshot
    ${location}=    Get Location
    run keyword if    '${location}'!='https://${OAM.addr}/index.html#tab=snapshot'    run keywords    Fatal Error

Save snapshot
    Log    Save snapshot called.    console=true
    Wait until Page Contains Element    //div[@class="radio"]    1m
    Log    Selecting BTS only.    console=true
    execute javascript  document.getElementById('snapshot-save-sbts').click()
    Wait until Page Contains Element    //*[contains(text(), "Save")]    1m
    Log    Selecting Save.    console=true
    Click Button    id=snapshot-save-button
    # Wait 2 seconds and give WebUI some time to dimm Save button first.
    sleep    2s
    Wait Until Element Is Enabled       snapshot-save-button     timeout=${SNAPSHOT_TIMEOUT}
    Log    Snapshot saved.    console=true