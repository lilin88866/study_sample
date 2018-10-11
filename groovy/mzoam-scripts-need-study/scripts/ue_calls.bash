#!/usr/bin/env bash
# shellcheck source=smoketest.conf
. /dev/null #add for linting purpose

set -x

suite_setup() {
  readonly g_SMOKETEST_PATH_TO_UE_LOGGER="$g_ST_ROOT_DIR/UE__logs.log"
  export g_SMOKETEST_PATH_TO_UE_LOGGER
  readonly g_SCREENSHOT_DIR="$g_ST_ROOT_DIR"; export g_SCREENSHOT_DIR
  readonly g_LOGCAT_RESULT_DIR="$g_ST_ROOT_DIR"; export g_LOGCAT_RESULT_DIR
  readonly g_UE_CONFIG_PATH="$g_ST_ROOT_DIR/resources/test_line_confs/config_bts${BTS_ID}.json"
  export g_UE_CONFIG_PATH
  [[ -f $g_UE_CONFIG_PATH ]] || {
    flog "ERR" "$g_UE_CONFIG_PATH is not a file"
    return 1
  }
  flog "INF" "Device states before UE tests"
  flog "INF" "$(adb::exec_on_all_devices shell dumpsys telephony.registry | grep mServiceState | parse_service_state_info)"
  adb::exec_on_all_devices shell dumpsys telephony.registry | grep mServiceState | parse_service_state_info
  set_up_devices
  flog "INF" "#####Starting UE tests#####"
}

suite_teardown() {
  flog "INF" "#####Finish#####"
  flog "INF" "Device states after UE tests"
  flog "INF" "$(adb::exec_on_all_devices shell dumpsys telephony.registry | grep mServiceState | parse_service_state_info)"
  adb::exec_on_all_devices shell dumpsys telephony.registry | grep mServiceState | parse_service_state_info
  store_artifacts
}

parse_service_state_info() {
  while read -r ss; do
    ss=${ss%% CSS*}
    ss=${ss##*mServiceState=}
    ss=${ss/home/}
    local voice_info="voice=${ss%% *}"
    local data_info="data=${ss#* }"
    echo "$voice_info $data_info"
  done
}

flog() {
  local log_severity="$1"
  local log_msg="$2"
  local date; date=$(date +%Y-%m-%d-%H:%M:%S)
  echo "<$date> $log_severity: $log_msg" >> "$g_SMOKETEST_PATH_TO_UE_LOGGER"
}

store_artifacts() {
  pushd "$g_ST_ROOT_DIR" >/dev/null
  mkdir ue_tests
  mv UE_* ue_tests
  popd >/dev/null
}

#
# @brief make snapshot in given device
# @param device_id
# @param screnshot destination path
#
make_screenshot() {
  local device_id=${1:?}
  local output=${2:?}
  flog "INF" "Execute screenshot for $device_id"
  adb::exec -s "$device_id" shell screencap -p "/sdcard/tmp.png"
  flog "INF" "Copy screenshot to PC: $output"
  adb::exec -s "$device_id" pull "/sdcard/tmp.png" "$output"
  sleep 3
}

back_main_menu() {
  local device_id=${1:?}
  adb::exec -s "$device_id" shell input keyevent 4
  sleep 1
  adb::exec -s "$device_id" shell input keyevent 4
}

#
# @brief end call for given device
# @param device_id
#
end_call() {
  local device_id=${1:?}
  local rat_type=${2:?}
  local call_state
  local counter=0
  local counter_max=2

  while ((counter < counter_max )); do
    call_state=$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 2 $rat_type | grep --line-buffered mCallState | tr -d '\r')
    call_state=${call_state##*=}
    if [[ $call_state -eq 2 && $counter -eq 0 ]]; then
      flog "INF" "$device_id Call will be disconnected"
      adb::exec -s "$device_id" shell input keyevent KEYCODE_ENDCALL
      sleep 2
      adb::exec -s "$device_id" shell input keyevent 4 4
    elif [[ $call_state -eq 2 && $counter -ne 0 ]]; then
      flog "ERROR" "$device_id Call wasn't disconnected properly"
      make_screenshot "$device_id" "$g_SCREENSHOT_DIR/UE_${device_id}_disconnect_screenshot_${counter}.png"
      return 0
    elif [[ $call_state -eq 0 && $counter -eq 0 ]]; then
      flog "ERROR" "$device_id Call was disconnected - before expected time"
      make_screenshot "$device_id" "$g_SCREENSHOT_DIR/UE_${device_id}_disconnect_screenshot_${counter}.png"
      return 0
    elif [[ $call_state -eq 0 && $counter -eq 1 ]]; then
      flog "INF" "$device_id Call was disconnected"
      return 0
    else
      flog "ERROR" "$device_id - unexpected call state - counter value: ${counter}"
      return 0
    fi
    sleep 1
    : $(( counter++ ))
  done
}

#
# @brief check n times every x seconds if call is ongoing on given device
# @param device id
# @param number of checks to be done
# @param time before two checks in seconds
#
check_call_state() {
  local device_id=${1:?}
  local rat_type=${2:?}
  local -i check_interval=${3:-30}
  local is_call_ok

  sleep "$check_interval"
  is_call_ok="$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 2 $rat_type | grep --line-buffered mCallState | tr -d '\r')"
  is_call_ok="${is_call_ok##*=}"
  flog "INF" "UE state during call:"
  flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 2 $rat_type | grep --line-buffered mCallState)"
  flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)"

  if [[ $is_call_ok -eq 2 ]]; then
    flog "INF" "$device_id Call is ongoing"
  else
    flog "ERROR" "$device_id Call is NOT executed, value: $is_call_ok"
  fi
}

#
# @brief read call disconnect cause from logcat file
# @param logcat file
#
get_disconect_cause() {
  local logcat_file=$1
  local dis_cause
  dis_cause=$(grep --line-buffered -ioE "disconnect[[:space:]]*:*[[:space:]]*cause[[:space:]]*=.*" "$logcat_file" | tail -n 1)
  flog "DBG" "Disconnect cause: $dis_cause"
  dis_cause=${dis_cause#*=}
  dis_cause=${dis_cause%%,*}
  dis_cause="${dis_cause#"${dis_cause%%[![:space:]]*}"}"
  dis_cause="${dis_cause%"${dis_cause##*[![:space:]]}"}"
  flog "DBG" "Disconnect cause: $dis_cause"
  echo "$dis_cause"
}

#
# @brief make call from given device to given number
# @param rat_type (GSM/WCDMA/LTE)
# @param device id
# @param number to call
# @throw 0 on success, 1 on error
#
execute_call() {
  local rat_type=${1:?}
  local device_id=${2:?}
  local number_to_call=${3:?}
  local -i call_attempts=2
  local -i call_counter=0

  if [[ $rat_type == "WCDMA" ]]; then
     rat_type="UMTS"
  fi
  is_device_state_correct "$device_id"
  # in case some call is started before test
  adb::exec -s "$device_id" shell input keyevent KEYCODE_ENDCALL

  while ((call_counter < call_attempts )); do
    adb::exec -s "$device_id" logcat -c
    flog "INF" "$rat_type UE $device_id state before call number: $number_to_call"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 2 $rat_type | grep --line-buffered mCallState)"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)"

    #CALL & DISABLE proximity_sensor
    adb::exec -s "$device_id" shell am start -a android.intent.action.CALL -d "tel:$number_to_call"
    #adb::exec -s "$device_id" shell su -c 'echo 99999 > /sys/class/sensors/proximity_sensor/prox_thresh'
    #flog "INF" "Proximity sensor value: $(adb::exec -s "$device_id" shell cat /sys/class/sensors/proximity_sensor/prox_thresh)"
    flog "INF" "Call is staring"
    check_call_state "$device_id" "$rat_type" 40

    #SCREENSHOT
    make_screenshot "$device_id" "$g_SCREENSHOT_DIR/UE_${rat_type}_${device_id}_call_screenshot_${call_counter}.png"

    #END CALL
    end_call "$device_id" "$rat_type"

    #BACK TO MAIN MENU
    back_main_menu "$device_id"

    #INFO LOGS
    flog "INF" "$rat_type UE state after call"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 2 $rat_type | grep --line-buffered mCallState)"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)"
    adb::exec -s "$device_id" logcat -d -v time > "$g_LOGCAT_RESULT_DIR/UE_${rat_type}_${device_id}_call_${call_counter}.log"

    local dis_cause
    dis_cause=$(get_disconect_cause "$g_LOGCAT_RESULT_DIR/UE_${rat_type}_${device_id}_call_${call_counter}.log")

   #CHECK LOGS & REPEAT TEST IF NEEDED
    local -a allowed_disconnect_cuses=(2 3 LOCAL REMOTE NORMAL)
    if adb::exec -s "$device_id" shell dumpsys telephony.registry \
        | grep -C 2 $rat_type | grep --line-buffered -q "mCallState=0" \
    && [[ -n $dis_cause && "${allowed_disconnect_cuses[*]}" = *"$dis_cause"* ]]; then
      flog "INF" "###$rat_type call PASSED###"
      return 0
    else
      : $(( call_counter++ ))
      if [[ $call_counter -eq $call_attempts ]]; then
        flog "ERROR" "###$rat_type call FAILED - max call attempts: ${call_counter}###"
        return 1
      else
        flog "ERROR" "###$rat_type call FAILED - call attempt: ${call_counter} - call will be repeated###"
        sleep 5
      fi
    fi
  done
}

#
# @brief download page from given url by given device
# @param rat_type (GSM/WCDMA/LTE)
# @param device id
# @param url to download
# @throw 0 on success, 1 on error
#
execute_http() {
  local rat_type=${1:?}
  local device_id=${2:?}
  local url_to_load=${3:?}
  local http_head_file_path="/sdcard/tmp/head.txt"
  local http_status
  local -i http_attempts=2
  local -i http_counter=0

  if [[ $rat_type == "WCDMA" ]]; then
     rat_type="UMTS"
  fi

  is_device_state_correct "$device_id"

  while ((http_counter < http_attempts )) && [[ http_status -ne 200 ]]; do
    adb::exec -s "$device_id" logcat -c
    flog "INF" "$rat_type UE $device_id state before load page: $url_to_load"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 5 $rat_type | grep --line-buffered mDataConnectionState)"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)"

    #PAGE DOWNLOAD TEST
    adb::exec -s "$device_id" shell "curl -s --head $url_to_load > $http_head_file_path"
    adb::exec -s "$device_id" pull "$http_head_file_path" head.txt
    http_status="$(grep --line-buffered HTTP head.txt | awk '{ print $2 }')"
    flog "INF" "HTTP REQ STATUS: $http_status"
    rm head.txt

    #SCREENSHOT
    go_to_service_mode "$device_id"
    make_screenshot "$device_id" "$g_SCREENSHOT_DIR/UE_${rat_type}_${device_id}_http_screenshot_${http_counter}.png"

    #BACK TO MAIN MENU
    back_main_menu "$device_id"

    #LOG INFO
    flog "INF" "$rat_type UE state after load page"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep -C 5 $rat_type | grep --line-buffered mDataConnectionState)"
    flog "INF" "$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)"
    adb::exec -s "$device_id" logcat -d -v time > "$g_LOGCAT_RESULT_DIR/UE_${rat_type}_${device_id}_http_${http_counter}.log"

    : $(( http_counter++ ))
    sleep 5
  done

  #CHECK HTTP STATUS
  if [[ $http_status -eq 200 ]]; then
    flog "INF" "###$rat_type http is PASSED - attempt: ${http_counter}###"
    return 0
  else
    flog "ERROR" "###$rat_type http is FAILED - max http attempts: ${http_counter}###"
    return 1
  fi
}

#
# @brief check if given device technology is known
# @param device id
#
is_device_active() {
  local device_id=${1:?}
  local rat_info; rat_info=$(adb::get_device_rat_info "$device_id")
  flog "DBG" "rat info: >$rat_info<"
  [[ -n $rat_info ]]
}

go_to_service_mode() {
  local device_id=${1:?}
  adb::exec -s "$device_id" shell input keyevent 4 4 4 5
  flog "INF" "Open service menu"
  adb::exec -s "$device_id" shell input text "*#0011#"
  sleep 4
}

#
# @brief reboot given device
# @param device id
#
recover_device() {
  local device_id=${1:?}
  flog "INF" "Rebooting device $device_id: START"
  adb::exec -s "$device_id" "reboot"
  sleep 30
  flog "INF" "Rebooting device $device_id: OVER"
}

#
# @brief try to recover device given amount of times
# @param device id
# @param number of tries
# @throw 0 on success, 1 on error
#
try_recovery_action() {
  local device_id=${1:?}
  local -i attempt_limit=${2:-2}
  local -i attempt_nbr=0
  until is_device_active "$device_id" || (( attempt_nbr > attempt_limit )); do
    flog "INF" "Device $device_id is not working. Recovering device, attempt no. $attempt_nbr"
    recover_device "$device_id"
    : $(( attempt_nbr++ ))
  done
  (( attempt_nbr <= attempt_limit ))
}

#
# @brief try to recover given device if it's not active 5 times
# @param devide id
# @throw 0 on success, 1 on error
#
recover_device_if_needed() {
  local device_id=${1:?}
  if try_recovery_action "$device_id" 1; then
    flog "INF" "Recovery for $device_id: SUCCESS"
  else
    flog "ERR" "Recovery for $device_id: FAILED"
  fi
}

#
# @brief put curl binary on all devices and try to recover not active devices
# @throw 0 on success, 1 on error
#
set_up_devices() {
  local -a device_id_array=( $(adb::get_connected_devices_ids) )
  for device_id in "${device_id_array[@]}"; do
    if ! recover_device_if_needed "$device_id"; then
      flog "ERROR" "DEVICE $device_id RECOVERY FAIL."
      return 1
    fi
  done
}

#
# @brief try to check if device is connected via adb
# @param devide id
# @throw 0 on success, 1 on error
#
is_device_state_correct() {
  local device_id=${1:?}
  if adb::is_device_connected "$device_id"; then
    flog "INF" "$device_id is connected"
  else
    flog "ERROR" "$device_id is NOT connected via adb."
    return 1
  fi
}

check_RF_power(){
  local configuration=${1:?}

  # shellcheck source=resources/hwcfg_3RAT.conf
  source "$g_ST_ROOT_DIR/resources/hwcfg_${configuration}.conf" || {
    echo "Could not find hwcfg_${configuration}.conf" >&2
    return 1
  }

  local -i wrong_count=0
  local -i n=${#RF_IPS[@]}
  local -i it
  local rf m
  for ((it=0;it<n;it++)); do
    rf=${RF_IPS[$it]##*=}
    m=${RF_IPS[$it]%%=*}
    flog "INF" "Check RF power for $rf - $m"

    # shellcheck disable=SC2029
    txp_count=$(ssh -q "$m" "{ echo tx -power; sleep 1; } | telnet $rf 2323" \
      | tee -a "$g_SMOKETEST_PATH_TO_UE_LOGGER" \
      | awk 'BEGIN {c=0} /^TX[0-9 \-\.\r]+$/{ if ($3 > 0.0) c++ } END { print c }')

    # shellcheck disable=SC2029
    flog "INF" "$(ssh -q "$m" "{ echo tx -stat; sleep 1; } | telnet $rf 2323")"

    if [[ $txp_count -lt ${EXPECTED_TXC[$it]} ]]; then
      flog "ERR" "On $rf RF there is unexpected number of pipes with power \
                 (is: $txp_count; expected: ${EXPECTED_TXC[$it]}"
      : $(( wrong_count++ ))
    else
      flog "INF" "TX power for $rf RF - OK"
    fi
  done

  [[ $wrong_count -eq 0 ]]
}
