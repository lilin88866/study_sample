#!/usr/bin/env bash
if [[ $G_LIBRARY_adb = sourced ]]; then
  echo "${BASH_SOURCE[0]}: Second attempt of sourcing me, skipping" >&2
  return 0
fi

##
## @fn adb::exec()
## @brief wrap adb to retry adb command if it fails due to connection errors
## @param command to run
## @stdout Prints exit code of adb command or nothing
##
adb::exec() {
  local -i attempt_limit=5
  local -i attempt_nbr=1
  local ret_val
  until ((attempt_nbr > attempt_limit)) \
  || ret_val=$(timeout --preserve-status 10 adb "$@" 2>/dev/null); do
    : $((attempt_nbr++))
    sleep 2
  done
  ((attempt_nbr <= attempt_limit)) && echo "$ret_val"
}

##
## @fn adb::get_connected_devices_ids()
## @brief get id of all conected devices.
## @stdout Prints devices string separated by new line
##
adb::get_connected_devices_ids() {
  local id_array
  id_array=$(adb devices | grep --line-buffered -w "device" | awk '{print $1}')
  echo "$id_array"
}

##
## @fn adb::is_device_connected()
## @brief check if device is connected via adb
## @param device_id  Devide id
## @retval 0 if device was found
##         1 if device wasn't found
##         1 if param wasn't passed
##
adb::is_device_connected() {
  local device_id=${1:?}
  local is_device_connected
  is_device_connected="$(adb::exec -s "$device_id" get-state)"
  [[ $is_device_connected == "device" ]]
}

##
## @fn adb::exec_on_all_devices
## @brief perform given adb command on every connected device
## @param command to be executed
##
adb::exec_on_all_devices() {
  local -a id_array
  id_array=($(adb::get_connected_devices_ids))
  for device in "${id_array[@]}"; do
      adb::exec -s "$device" "$@"
  done
}

##
## @fn adb::get_device_rat_info
## @brief gets technology in which device is working
## @param device_id  Devide id
## @stdout technology used by device. One of: UMTS, GSM, LTE
##
adb::get_device_rat_info() {
  local device_id=${1:?}
  local ss
  local rat
  ss=$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState)
  ss=${ss%% CSS*}
  rat=${ss##*home}
  rat=${rat##*\(manual\)}
  rat=${rat//Unknown:0/}
  rat=${rat//Unknown/}
  rat=${rat%%:*}
  rat="${rat#"${rat%%[![:space:]]*}"}"
  rat="${rat%"${rat##*[![:space:]]}"}"
  echo "$rat"
}

##
## @fn __get_device_service_state()
## @brief get single state parameter for given devive
## @param device_id Devide id
## @param service_info_to_check  Index of state to check
## @retval 1 if param1 not passed
##         1 if service state wasn't found
## @stdout Service state of given device or empty string if service state not found
##
__get_device_service_state() {
  local device_id=${1:?}
  local rat_type=${2:?}
  local service_info_to_check=$3
  local ss
  if [[ $rat_type == "WCDMA" ]]; then
   rat_type="UMTS"
  fi
  ss=$(adb::exec -s "$device_id" shell dumpsys telephony.registry | grep --line-buffered mServiceState.*$rat_type)
  ss=${ss%% CSS*}
  ss=${ss##*mServiceState=}
  ss=${ss%% home*}
  local -a service_state_array=($ss)
  local state="${service_state_array[$service_info_to_check]}"
  [[ -n $state ]] && echo "$state"
}

##
## @fn adb::can_device_made_voice_call()
## @brief check if device can perform voice call
## @param devide id
## @retval 0 if device service state was found
##         1 if device service state wasn't found
##         1 if wrong number of parameters were passed
##
adb::can_device_made_voice_call() {
  [[ $# -eq 2 ]] || {
    echo "Arg number mismatch. Given: $# Expected: 2." >&2
    return 1
  }
  local out; out=$(__get_device_service_state "$@" 0)
  [[ $? -eq 0 && $out = "0" ]]  
}

##
## @fn adb::can_device_download_data()
## @brief check if device can perform data download operation
## @param devide id
## @retval 0 if device service state was found
##         1 if device service state wasn't found
##         1 if wrong number of parameters were passeds
##
adb::can_device_download_data() {
  [[ $# -eq 2 ]] || {
    echo "Arg number mismatch. Given: $# Expected: 2." >&2
    return 1
  }
  local out; out=$(__get_device_service_state "$@" 1)
  [[ $? -eq 0 && $out = "0" ]]  
}

declare -r G_LIBRARY_adb=sourced # Mark that library as sourced.
