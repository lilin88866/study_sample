import json
import os
import random
import requests

import logging

class UltracallerClient(object):
    def __init__(self, logwriter=None, uri=None, token=None):
        self._logwriter = logwriter
        self._uri = uri
        self._token = token

    def _add_token(self, json_dict=None):
        if json_dict is None:
            json_dict = {}
        json_dict.update({"token": self._token})
        return json_dict

    def _create_raw_request(self, json_dict=None):
        json_dict = self._add_token(json_dict)
        json_string = json.dumps(json_dict, sort_keys=False)
        return json_string

    def set_uri(self, uri=None):
        self._uri = uri

    def set_token(self, token=None):
        self._uri = token

    def start_new_test(self, imei=None, test_type=None, parameters=None):
        parameters = json.loads(parameters)
        json_dict = {'imei': imei,
                     'cmd': "newTest",
                     'type': test_type,
                     'parameters': parameters
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text
    
    def stop_test(self, imei=None, test_ids=None):
        json_dict = {'imei': imei,
                     'cmd': "stopTest",
                     'test': test_ids
                     }
        return requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)

    def get_test_status(self, imei=None, test_id=None):
        json_dict = {'cmd': "testStatus",
                     'imei': imei,
                     'test': test_id
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_available_test_names(self):
        json_dict = {'cmd': 'getAvailableTestNames'}
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def start_test(self, imei=None, tests=None):
        json_dict = {'cmd': "startTest",
                     'imei': imei,
                     'test': tests
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_available_test_sequence_names(self):
        json_dict = {'cmd': 'getAvailableTestSequenceNames'}
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def start_test_sequence(self, test_sequence_name=None, imeis=None):
        json_dict = {'cmd': "startTestSequence",
                     'testSequenceName': test_sequence_name,
                     'imei': imeis
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_test_sequence_status(self, imei=None, test_sequence_id=None):
        json_dict = {'cmd': "testSequenceStatus", 'imei': imei, 'testSequenceId': test_sequence_id}
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def stop_test_sequence(self, imeis=None):
        json_dict = {'imei': imeis,
                     'cmd': "stopTestSequence"
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def stop_all_tests(self, imeis=None):
        json_dict = {'cmd': "stopAllTests",
                     'imei': imeis
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def stop_all(self, imeis=None):
        json_dict = {'cmd': "stopAll",
                     'imei': imeis
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def list_devices(self, group=None, sub_group=None):
        if group and sub_group:
            json_dict = {'cmd': "getClientState",
                         'headGroup': group,
                         'subGroup': sub_group
                         }
        else:
            json_dict = {'cmd': "getClientState",
                         'headGroup': group
                         }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def device_status(self, imeis=None):
        json_dict = {'cmd': "getClientInfo",
                     'imei': imeis
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text
        

    def reset_device(self, imei=None):
        json_dict = {'imei': imei,
                     'cmd': "resetDevice"
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_assigned_tests(self, imei=None):
        json_dict = {'imei': imei,
                     'cmd': "getAssignedTests"
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def enable_airplane_mode(self, imei=None, duration=None):
        json_dict = {'imei': imei,
                     'cmd': "enableAirplaneMode",
                     'duration': duration
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def disable_airplane_mode(self, imei=None):
        json_dict = {'imei': imei,
                     'cmd': "disableAirplaneMode"
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_test_result(self, imei=None, test_id=None):
        json_dict = {'imei': imei,
                     'cmd': "getTestResult",
                     'testId': test_id
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_test_sequence_result(self, imei=None, test_sequence_id=None):
        json_dict = {'imei': imei,
                     'cmd': "getTestSequenceResult",
                     'testSequenceId': test_sequence_id
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def get_stats_network_type(self):
        json_dict = {'cmd': 'getStatsNetworkType'}
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

    def unassignAllTests(self, imei=None):
        json_dict = {'imei': imei,
                     'cmd': "unassignAllTests"
                     }
        response = requests.post(self._uri, self._create_raw_request(json_dict), timeout=60)
        return response.text

