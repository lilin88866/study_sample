*** Settings ***
Library    hran_ncir
Library	   OperatingSystem
Library    ArchiveLibrary
Library    ../libraries/update_cbts_heat_template_env_file.py

Suite setup    Test Suite Setup
Test setup     Test Case Setup

*** Variables ***
${CBTS_NAME}                XXXX
${CBTS_NUMBER}              XXXX

${CBTS_RELEASE}             XXXXXX
${FSM_VERSION}              XXXX
${BUILD_TYPE}               XXXX
${BUILD_NUMBER}             XXXXXX
${KNIFE_NUMBER}             000000

${BUILD_NAME}               ${CBTS_RELEASE}_${FSM_VERSION}_${BUILD_TYPE}_${BUILD_NUMBER}_${KNIFE_NUMBER}
${IMAGE_NAME}               ${CBTS_NAME}_${CBTS_RELEASE}_${FSM_VERSION}_${BUILD_TYPE}

${Controller.username}      YYYYYYYYY
${Controller.password}      YYYYYYYYY
${Controller.ip}            YY.YY.YY.YYY
${Controller.auth_url}      https://${Controller.ip}:5000/v2.0/
${Controller.project_id}    YYYYY

@{IMAGE_NAMES}              ${IMAGE_NAME}_OAM   ${IMAGE_NAME}_cCP    ${IMAGE_NAME}_UE    ${IMAGE_NAME}_Cell
@{IMAGES_FILE_NAME}         ${BUILD_NAME}_OAM   ${BUILD_NAME}_cCP    ${BUILD_NAME}_UE    ${BUILD_NAME}_Cell

${CBTS_BUILDS_REPOSITORY_BASE_URL}    XXXXXX
${CBTS_BRANCH}              ZZZZZZ_ZZ_ZZZ
${CBTS_BUILD_FILES_URL}     ${CBTS_BUILDS_REPOSITORY_BASE_URL}/${CBTS_BRANCH}/${FSM_VERSION}/${BUILD_NAME}/Internal_Use

${STACK_NAME}                                 cbts${CBTS_NUMBER}
${CBTS_BUILD_HEAT_TEMPLATE_TAR_FILE_NAME}     cbts_heat_${BUILD_NAME}.tar.gz
${CBTS_BUILD_HEAT_TEMPLATE_FILE_URL}          ${CBTS_BUILD_FILES_URL}/CBAM/HEAT
${HEAT_TEMPLATE_FILE_NAME}                    CloudBTS_heat.yaml
${HEAT_TEMPLATE_ENV_SOURCE_FILE_NAME}         CloudBTS_heat_Admin.env
${HEAT_TEMPLATE_ENV_DESTINATION_FILE_NAME}    CloudBTS_heat_Admin_${CBTS_NAME}.env
@{HEAT_TEMPLATE_ENV_FILE_NAMES_LIST}          ${HEAT_TEMPLATE_ENV_DESTINATION_FILE_NAME}

${HW_SCT_ENVIRONMENT_JSON_FILE_PATH}    ${EXECDIR}${/}..${/}site_conf${/}cbts${CBTS_NUMBER}HwSctEnvironmentParameters.json

${TEST_EXECUTION_TIME_OUT_IN_MINUTES}    60

*** Test Cases ***
Recreate Images And Stack
    Delete And Create Images    ${CBTS_BUILD_FILES_URL}    ${IMAGE_NAMES}    ${IMAGES_FILE_NAME}
    Client Delete Stack    ${STACK_NAME}    ${TEST_EXECUTION_TIME_OUT_IN_MINUTES}
    Modify Heat Template Env file    ${CBTS_BUILD_HEAT_TEMPLATE_FILE_URL}
    ...                              ${CBTS_BUILD_HEAT_TEMPLATE_TAR_FILE_NAME}
    ...                              ${HW_SCT_ENVIRONMENT_JSON_FILE_PATH}
    ...                              ${HEAT_TEMPLATE_ENV_SOURCE_FILE_NAME}
    ...                              ${HEAT_TEMPLATE_ENV_DESTINATION_FILE_NAME}
    ...                              ${IMAGE_NAME}
    Client Create Stack    ${STACK_NAME}
    ...                    ${EXECDIR}
    ...                    ${HEAT_TEMPLATE_FILE_NAME}
    ...                    ${HEAT_TEMPLATE_ENV_FILE_NAMES_LIST}
    ...                    ${TEST_EXECUTION_TIME_OUT_IN_MINUTES}

Recreate Images
    Delete And Create Images    ${CBTS_BUILD_FILES_URL}    ${IMAGE_NAMES}    ${IMAGES_FILE_NAME}

Recreate Stack
    Client Delete Stack    ${STACK_NAME}    ${TEST_EXECUTION_TIME_OUT_IN_MINUTES}
    Modify Heat Template Env file    ${CBTS_BUILD_HEAT_TEMPLATE_FILE_URL}
    ...                              ${CBTS_BUILD_HEAT_TEMPLATE_TAR_FILE_NAME}
    ...                              ${HW_SCT_ENVIRONMENT_JSON_FILE_PATH}
    ...                              ${HEAT_TEMPLATE_ENV_SOURCE_FILE_NAME}
    ...                              ${HEAT_TEMPLATE_ENV_DESTINATION_FILE_NAME}
    ...                              ${IMAGE_NAME}
    Client Create Stack    ${STACK_NAME}
    ...                    ${EXECDIR}
    ...                    ${HEAT_TEMPLATE_FILE_NAME}
    ...                    ${HEAT_TEMPLATE_ENV_FILE_NAMES_LIST}
    ...                    ${TEST_EXECUTION_TIME_OUT_IN_MINUTES}

*** Keywords ***
Test Suite Setup
    #Workaround for usr/lib/python2.7/site-packages/urllib3/connectionpool.py:858: InsecureRequestWarning: Unverified HTTPS request is being made.
    Import Library    urllib3
    Disable Warnings

Test Case Setup
    Create Client    ${Controller.username}    ${Controller.password}    ${Controller.auth_url}    ${Controller.project_id}

Delete And Create Images
    [Arguments]    ${cbts_build_files_url}    ${image_names}    ${images_file_name}
    Delete Images    ${image_names}
    Create Images    ${cbts_build_files_url}    ${image_names}    ${images_file_name}

Delete Images
    [Arguments]    ${image_names}    # is a List
    Log    \nDeleting Images ${image_names}.    console=True
    Client Delete Images    ${image_names}
    Client Images Should Not Exist    ${image_names}

Create Images
    [Arguments]    ${http_path}    ${image_names}    ${images_file_name}    #${http_path} is a Scalar. ${image_names} and ${images_file_name} are List
    Log    \nCreating Images ${image_names} from image repository ${http_path} using images ${images_file_name}.    console=True
    Client Create Images    ${http_path}    ${image_names}    ${images_file_name}
    Client Images Should Exist    ${image_names}

Client Delete Images
    [Arguments]    ${image_names}    # is a List
    ${length}=    Get Length    ${image_names}
    : FOR    ${n}    IN RANGE    ${length}
    \    ${image_exists}=    Run Keyword And Return Status    Client Image Should Exist    ${image_names[${n}]}
    \    Run Keyword If    ${image_exists} == True    Glance Image Delete    ${image_names[${n}]}

Client Create Images
    [Arguments]    ${http_path}    ${image_names}    ${images_file_name}    #${http_path} is a Scalar. ${image_names} and ${images_file_name} are List
    ${length}=    Get Length    ${image_names}
    : FOR    ${n}    IN RANGE    ${length}
    \    Client Image Should Not Exist    ${image_names[${n}]}
    \    Glance Image Create From Url    name=${image_names[${n}]}    location=${http_path}/${images_file_name[${n}]}.qcow2    is_public=False

Client Image Should Not Exist
    [Arguments]    ${image_name}
    @{existing_images_list}=    Glance Image List
    Should Not Contain    ${existing_images_list}    ${image_name}

Client Image Should Exist
    [Arguments]    ${image_name}
    @{existing_images_list}=    Glance Image List
    Should Contain    ${existing_images_list}    ${image_name}

Client Images Should Not Exist
    [Arguments]    ${image_names}
    @{existing_images_list}=    Glance Image List
    Should Not Contain Any    ${existing_images_list}    @{image_names}

Client Images Should Exist
    [Arguments]    ${image_names}
    @{existing_images_list}=    Glance Image List
    ${length}=    Get Length    ${image_names}
    : FOR    ${n}    IN RANGE    ${length}
    \    Should Contain    ${existing_images_list}    ${image_names[${n}]}


Client Delete Stack
    [Arguments]    ${stack_name}    ${timeout_for_stack_operation}
    Log    \nDeleting stack ${stack_name}.    console=True
    Run Keyword And Ignore Error    Heat Stack Delete    ${stack_name}
    Wait until Keyword succeeds    ${timeout_for_stack_operation}m    30s    Stack Should Not Exist    ${stack_name}

Stack Should Not Exist
    [Arguments]    ${stack_name}    # It is a Scalar
    ${res}=    Heat Stack Deletion Complete Check    ${stack_name}
    Log    \nDeleting stack result = ${res}.    console=True
    Should Be True    ${res}


Client Create Stack
    [Arguments]    ${stack_name}    ${heat_template_files_path}    ${heat_template_file}    ${heat_env_file_list}    ${timeout_for_stack_operation}
    Log    \Creating stack ${stack_name}, heat_template_files_path=${heat_template_files_path}, heat_template_file=${heat_template_file}, heat_env_file_list=${heat_env_file_list}.    console=True
    Heat Stack Create    ${stack_name}    ${heat_template_files_path}    ${heat_template_file}    environment_file=${heat_env_file_list}
    Wait Until Keyword Succeeds    ${timeout_for_stack_operation}m    30s    Stack Should Exist    ${stack_name}

Stack Should Exist
    [Arguments]    ${stack_name}    # It is a Scalar
    ${stack_status}=    Heat Stack Status List    ${stack_name}
    Log    Stack status=${stack_status}    console=True
    Run Keyword If    '${stack_status}' <> 'CREATE_FAILED'    Should Contain    ${stack_status}    CREATE_COMPLETE
    ...    ELSE IF    '${stack_status}' == 'CREATE_FAILED'    Run Keywords    Log    Create Stack Failed    console=True
    ...    AND    Fail

Modify Heat Template Env file
    [Arguments]    ${heat_template_file_url}
    ...            ${heat_template_tar_file_name}
    ...            ${hw_sct_environment_json_file_path}
    ...            ${heat_template_env_source_file_name}
    ...            ${heat_template_env_destination_file_name}
    ...            ${image_name}
    Get Cbts Build Heat Template Files    ${heat_template_file_url}    ${heat_template_tar_file_name}
    ${heat_template_env_parameters}=    Get Heat Template Environment Parameters    ${hw_sct_environment_json_file_path}
    Update Cbts Heat Template Env File    ${EXECDIR}${/}${heat_template_env_source_file_name}
    ...                                   ${EXECDIR}${/}${heat_template_env_destination_file_name}
    ...                                   ${image_name}
    ...                                   ${heat_template_env_parameters}

Get Cbts Build Heat Template Files
    [Arguments]    ${heat_template_file_url}    ${heat_template_tar_file_name}
    Log    \nGetting Cbts Build Heat Template Files, heat_template_file_url=${heat_template_file_url}, heat_template_tar_file_name=${heat_template_tar_file_name}.    console=True
    Run    wget -T 120 -e http_proxy\=http://10.158.100.1:8080/ -O ${heat_template_tar_file_name} ${heat_template_file_url}/${heat_template_tar_file_name}
    Extract Tar File    ${heat_template_tar_file_name}    dest=${EXECDIR}

Get Heat Template Environment Parameters
    [Arguments]    ${hw_sct_environment_json_file_path}
    Log    \nGetting Heat Template Environment Parameters from file ${hw_sct_environment_json_file_path}    console=True
    ${json}=    Get file    ${hw_sct_environment_json_file_path}
    ${object}=    Evaluate    json.loads('''${json}''')    json
    Log    heatTemplateEnvParameters=${object["heatTemplateEnvParameters"]}
    [return]    ${object["heatTemplateEnvParameters"]}
