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

Suite Setup         Init Suite
Suite Teardown      Teardown Suite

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

${commissioning_file}       commission_${CBTS_NAME}
${profile_file}             lte_pid1
${commission_path}          ${EXECDIR}${/}configurations

${Cell_Num}                 1
${BROWSER}                  firefox
${CELL_ON_AIR_TIMEOUT}      10min
${LOCAL_USE}                False
${CBTS_URI}                 /mz/c/v1/cbts/1
${OP_NAME}                  root
${OP_PASS}                  root_pass


*** Test Cases ***
Commission
    [Tags]    CBTS_ST
    Commission    ${BROWSER}

Cell On Air
    [Tags]    CBTS_ST
    Test Cell On Air    ${CELL_ON_AIR_TIMEOUT}    ${CBTS_URI}

*** Keywords ***

Commission
    [Arguments]    ${BROWSER}
    Log    Cbts commission.    console=True
    wait until keyword succeeds    3x    30s    Megazone Open And Login    ${OAM.addr}    browser=${BROWSER}    wait_load=false
    Log    Megazone open and login called.    console=True
    Comment    reload page
    #Todo animation end needs to waited.
    sleep    5s
    Megazone Send Commission    ${commissioning_file}    ${profile_file}
    Log    Megazone Send Commission called.    console=True
    Log Out
    Megazone close

Upload Commissioning File
    Wait Until Element Is Visible       start-update                    timeout=10s
    Wait Until Element Is Enabled       start-update                    timeout=10s
    Click Button                        start-update
    Wait Until Page Contains            Validating configuration...     timeout=120s
    Wait Until Page Contains            Activating configuration...     timeout=120s

Select Commissioning File
    [Arguments]    ${scf_file}
    Wait Until Page Contains Element    commissioning       timeout=10s
    Wait Until Element Is Visible       commissioning       timeout=10s
    Click Element                       commissioning
    Wait Until Page Contains Element    select-scf-file     timeout=10s
    Wait Until Element Is Enabled       select-scf-file     timeout=10s
    Execute Javascript                  $('#select-scf-file').show();       # Set the file input element temporarily visible, so that Choose File can modify it.
    Wait Until Element Is Visible       select-scf-file     timeout=10s
    Choose File                         select-scf-file     ${scf_file}
    Execute Javascript                  $('#select-scf-file').hide();

Megazone Send Commission
    [Arguments]    ${scf_path}    ${profile}
    [Documentation]    send commission
    ...    | Input Parameters | Man. | Description |
    ...    | scf_path | Yes | scf file path |
    ...    | profile path | No | profile file path, default is empty, if set empty, means needn't set profile |
    ...    *RETURN VALUE*
    ...    None
    ...
    ...    Example
    ...    | Megazone Send Commission | ${scf_path} | ${profile} |
    log    Start to commission    console=True
    sleep    10s
    Capture Page Screenshot     comission1.png
    Select Commissioning File    ${commission_path}/${scf_path}.xml
    log    Choosing file ${commission_path}/${scf_path}.xml
    Capture Page Screenshot     comission2.png
    sleep    10s
    #Capture Page Screenshot     comission3.png
    #choose file    xpath=//input[@id="select-profile-file"]    ${commission_path}/${profile}.json
    #sleep    10s
    Capture Page Screenshot     comission4.png
    Upload Commissioning File

Test Cell On Air
    [Arguments]    ${timeout}    ${uri}
    Log    Test Cell On Air    console=True
    Wait Until Cells Online Enabled Configured     ${uri}    ${timeout}    10s