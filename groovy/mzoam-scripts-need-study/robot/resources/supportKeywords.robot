*** Settings ***
Library           String
Library           OperatingSystem
Library           Selenium2Library
Library           XvfbRobot
Library           hran_ncir
Library           SSHLibrary
Library           Collections
Resource          ws_monitoring.robot
Resource          commonKeywords.robot


*** Keywords ***
Pre Commission
    Log    Pre cbts commission    console=True
    Wait until Keyword succeeds    30m    20s    Open SSH Connection And Log In    PreCom
    Wait until Keyword succeeds    2m    10s    Check Siteoam Is Started
    Switch Connection       PreCom
    Close Connection

Check Siteoam Is Started
    Log    Check Siteoam Is Started    console=True
    ${output}=    Execute Command    pgrep siteoam
    log    ${output}
    Should Not Be Empty    ${output}    msg=process not found

Set Local Browser Options
    Log    Set Local Browser Options    console=True
    ${ff default caps}    Evaluate    sys.modules['selenium.webdriver'].common.desired_capabilities.DesiredCapabilities.FIREFOX    sys,selenium.webdriver
    Set To Dictionary    ${ff default caps}    marionette=${False}

Init Suite
    Log    Init Suite    console=True
    Pre Commission
    Open BIM Reading
    Log    Init Suite complete    console=True
    # Print below separation line to console so that actual test execution place is more visible.
    Log    ------------------------------------------------------------------------------    console=True

Start Wireshark Monitoring
    [Arguments]    ${dump_log_name}
    log    OAM_IP:${OAM.addr}    console=True
    ${fixed_dump_name}=      Replace String      ${dump_log_name}    ${SPACE}     _
    Wait Until Keyword Succeeds    3x    1min    Start sctp dump with ${fixed_dump_name} on ${CCP.addr} via oam ${OAM.addr} with ${OAM.user} and ${OAM.pw}
    Wait Until Keyword Succeeds    3x    1min    Start sctp dump with ${fixed_dump_name} on ${CES.addr} via oam ${OAM.addr} with ${OAM.user} and ${OAM.pw}
    Wait Until Keyword Succeeds    3x    1min    Start sctp dump with ${fixed_dump_name} on ${UES.addr} via oam ${OAM.addr} with ${OAM.user} and ${OAM.pw}
    Wait Until Keyword Succeeds    3x    1min    Start sctp dump with ${fixed_dump_name} on oam ${OAM.addr} with ${OAM.user} and ${OAM.pw}

Teardown Suite
    Log    Teardown Suite    console=True
    Close BIM Reading
    # Below command ensure that all connections will be closed also in error situation.
    Close All Connections

Stop Wireshark Monitoring
    Wait Until Keyword Succeeds    1x    1min    Stop sctp dump on ${CCP.addr} via oam
    Wait Until Keyword Succeeds    1x    1min    Stop sctp dump on ${CES.addr} via oam
    Wait Until Keyword Succeeds    1x    1min    Stop sctp dump on ${UES.addr} via oam
    Wait Until Keyword Succeeds    1x    1min    Stop sctp dump on oam

Log Out
    Log    Log out started.    console=true
    execute javascript  document.getElementById('logout-link').click()
    Wait Until Keyword Succeeds    10x    1s    Validate Browser Location    'https://${OAM.addr}/login.html'
    Log    Log Out complete.    console=true

Validate Browser Location
    [Arguments]    ${validated_location}
    [Documentation]    This keyword validates given web browser location.
    ...    | Input Parameters | Man. | Description |
    ...    | validated_location | Yes | Validated location of web browser |
    ${location}=    Get Location
    Should Be Equal    '${location}'    ${validated_location}

Megazone Open And Login
    [Arguments]    ${btsip}    ${user}=Nemuadmin    ${password}=nemuuser    ${browser}=firefox    ${wait_load}=true
    [Documentation]    open megazone by firefox and login by specific username and password
    ...    | Input Parameters | Man. | Description |
    ...    | btsip | Yes | IP Address of BTS |
    ...    | user | No | login username of Megazone, default is Nemuadmin |
    ...    | password | No | login password of Megazone, default is nemuuser |
    ...
    ...    *RETURN VALUE*
    ...    None
    ...
    ...    Example
    ...    | Megazone open and login | 10.69.85.18 |
    log    starting browser   console=True
    Open Browser    https://${btsip}/index.html    browser=${browser}
    #Maximize Browser Window doesn't work under XVFB
    Set Window Size     1920    1080
    Log    Set Window Size called.    console=True
    Wait Until Keyword Succeeds    10x    1s    Validate Browser Location    'https://${btsip}/login.html'
    Log    Validated Browser Location called.    console=True
    ${location}=    Get Location
    run keyword if    '${location}'=='https://${btsip}/login.html'    Megazone login    ${user}    ${password}    ${wait_load}

Megazone Login
    [Arguments]    ${user}=Nemuadmin    ${password}=nemuuser    ${wait_load}=true
    [Documentation]    login Megazone by specific username and password
    ...    | Input Parameters | Man. | Description |
    ...    | user | No | login username of Megazone, default is Nemuadmin |
    ...    | password | No | login password of Megazone, default is nemuuser |
    ...
    ...    *RETURN VALUE*
    ...    None
    ...
    ...    Example
    ...    | Megazone login |
    Wait Until Element Is Visible       applicationLoginUsername                    timeout=10s
    Input Text    id=applicationLoginUsername    ${user}
    Input Text    id=applicationLoginPassword    ${password}
    Click Button    id=applicationLoginButton
    Log    Click Button called.    console=True
    Wait Until Page Does Not Contain Element    id=applicationLoginUsername    1min    login megazone failed!!!
    Log    Page contains element.    console=True
    Wait until Page Contains Element    id=user-name    1m
    Log    Page contains element2.    console=True
    Wait Until Element Contains    id=user-name   Nemuadmin    timeout=1m
    Log    user-name element contains correct username    console=True

Megazone Close
    [Documentation]    close Megazone Web
    Close Browser
    log    Browser closed.    console=true

Wait Until Cells Online Enabled Configured
    [Arguments]         ${cbts_uri}    ${timeout}    ${interval}
    ${cbts}=    Get BIM and Return MO as JSON Dictionary    ${cbts_uri}
    @{planned_localCells}=    find_planned_objects    ${cbts}    localCell
    :FOR     ${localCell}    IN      @{planned_localCells}
    \   ${localCell_uri}=   Evaluate    ${localCell}['moAddress']['uri']
    \   Wait Until Keyword Succeeds         ${timeout}   ${interval}  Check Status Parameters  ${localCell_uri}

Check Status Parameters
    [Arguments]         ${uri}
    ${result}=    Get BIM and Return MO as Json Data        ${uri}
    ${jsonValueAvailabilityStatus}=    Get Json Value       ${result}    /availabilityStatus
    ${jsonValueProceduralStatus}=      Get Json Value       ${result}    /proceduralStatus
    ${jsonValueOperationalState}=      Get Json Value       ${result}    /operationalState
    Should Be Equal      ${jsonValueAvailabilityStatus}     "online"
    Should Be Equal      ${jsonValueProceduralStatus}       "configured"
    Should Be Equal      ${jsonValueOperationalState}       "enabled"

Open BIM Reading
    log    Open BIM Reading.    console=true

    # Two below lines are added to avoid some warnings during test run
    Import Library    urllib3
    Disable Warnings

    Set Suite Variable    ${OAMVM_HOST}    ${OAM.addr}
    Set Suite Variable    ${RCP_USERNAME}    ${OP_NAME}
    Set Suite Variable    ${RCP_PASSWORD}    ${OP_PASS}
    # Needed to open REST API session
    Login For BIM Reading

Close BIM Reading
    log    Close BIM Reading.    console=true
    Logout From BIM Reading

Open SSH Connection And Log In
    [Arguments]         ${alias}
    Log    Open SSH Connection And Log In    console=True
    Open Connection    ${OAM.addr}    alias=${alias}    timeout=1min
    Login    ${OP_NAME}    ${OP_PASS}
    Set Client Configuration    prompt=#
    Set Client Configuration    timeout=30 seconds
    Log    Connection open.    console=True

Capture Cloud BTS Element Manager Webui Page Screenshot
    [Arguments]    ${oam_vm_address}    ${screenshot_file_name}    ${browser}=firefox
    wait until keyword succeeds    3x    30s    Megazone Open And Login    ${oam_vm_address}    browser=${browser}    wait_load=false
    sleep    5s
    #Todo animation end needs to waited.
    sleep    5s
    Wait Until Page Contains Element    cloud-site-swm    timeout=10s
    Wait Until Element Is Visible       cloud-site-swm    timeout=10s
    Click Element    cloud-site-swm
    Wait Until Page Contains Element    commissioning    timeout=10s
    Wait Until Element Is Visible       commissioning    timeout=10s
    Click Element                       commissioning
    Wait Until Page Contains Element    alarms    timeout=10s
    Wait Until Element Is Visible       alarms    timeout=10s
    Click Element    alarms
    Wait Until Page Contains Element    bts    timeout=10s
    Wait Until Element Is Visible       bts    timeout=10s
    Click Element    bts
    Capture Page Screenshot    ${screenshot_file_name}
    Log Out
    Megazone close

Stop Wireshark Monitoring And Take Screenshot
    [Arguments]    ${oam_vm_address}    ${screenshot_file_name}
    Stop Wireshark Monitoring
    ${test_name}=    Replace String      ${screenshot_file_name}    ${SPACE}     _
    Capture Cloud BTS Element Manager Webui Page Screenshot    ${oam_vm_address}    webui_screenshot_after_${test_name}_test.png