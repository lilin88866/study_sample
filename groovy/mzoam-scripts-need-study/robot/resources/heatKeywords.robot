*** Settings ***

Library     OperatingSystem
Library     Collections
Library     String
Resource    supportKeywords.robot
Resource    commonKeywords.robot

*** Variables ***
${OP_NAME}                  root
${OP_PASS}                  root_pass
${LOCAL_USE}                False
${CBTS_NAME}                xxxx


*** Keywords ***

Get IP addresses from HEAT
    Log    Get IP addresses from HEAT    console=True
    run keyword if    '${LOCAL_USE}==True'    Set Local Browser Options
    Set Suite Variable    ${OAMVM_HOST}    ${OAM.addr}
    Set Suite Variable    ${RCP_USERNAME}    ${OP_NAME}
    Set Suite Variable    ${RCP_PASSWORD}    ${OP_PASS}
    Set Suite Variable    ${LOGIN URL}    https://${OAM.addr}/login.html
    Set Suite Variable    ${BTS_HW_PROBLEM}    7106
    Set Suite Variable    ${BTS_HW_PROBLEM_TEXT}    SINGLE RAN BASE STATION PROBLEM
    Set Suite Variable    ${NoConnectionToUnitAl}    29
    Set Suite Variable    ${NoConnectionToUnitAl_TEXT}    29 BTS SW download or activation failed
    Set Suite Variable    ${RatTEXT}    Common
    Set Suite Variable    ${RatTextLTE}    LTE
    
    # Set BTS depended variables
    run keyword if    '${FSM_VERSION}'=='fsm4'    Set Variables For FSM4
    run keyword if    '${FSM_VERSION}'=='fsm3'    Set Variables For FSM3

    # Needed to open REST API session
    Login For BIM Reading

    # Two below lines are added to avoid some warnings during test run
    Import Library    urllib3
    Disable Warnings

    # Take Wireshark logs during test run
    Collect Wireshark Logs From VMs

Collect Wireshark Logs From VMs
    ${lined_name}=    Replace String    ${SUITE NAME}    .    ${\n}
    Log    ${lined_name}
    ${line_count}=    Get Line Count    ${lined_name}
    Log    ${line_count}
    ${line_index}=    Evaluate    ${line_count} - 1
    ${dump_name}=    Get Line    ${lined_name}    ${line_index}
    Log    ${dump_name}
    Start Wireshark Monitoring    ${dump_name}

Set Variables For FSM4
    Log    Set Variables For FSM4    console=True
    Set Suite Variable    ${SourceText}    RAP 1/ASIA
    Set Suite Variable    ${SourceTextLTE}    RAP 1/ASIA 1

Set Variables For FSM3
    Log    Set Variables For FSM3    console=True
    Set Suite Variable    ${SourceText}    RAP 1/CORE_FSMF
    Set Suite Variable    ${SourceTextLTE}    RAP 1/FSM 1