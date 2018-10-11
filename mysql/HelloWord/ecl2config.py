#!/bin/env python
# Author: Wojciech Knapik <wojciech.knapik@nsn.com>

import sys, re, string

r_ecl_keyval = re.compile(r"^\s*ECL_([^=]*)=([^=]*)\s*$")
r_ecl_keyval_tdd = re.compile(r"^\s*ECL_([^=]*)_TDD=([^=]*)\s*$")
r_cfg_keyval = re.compile(r"^\s*([^\s]*)\s{1,}(.*)\s*$")

def parse_ecl(ecl_filename, prod='FDD'):
  ecl_dict = {}
  with open(ecl_filename, 'r') as f: 
    for line in f:
      kv = False
      if prod == 'TDD':
        kv = r_ecl_keyval_tdd.match(line)
      if not kv:
        kv = r_ecl_keyval.match(line)
      if kv:
        conf_path = re.match(r'/isource/svnroot/[A-Z_]+/(branches|)([\w\@]*)', kv.group(2))
        if conf_path:
            ecl_dict[kv.group(1)] = conf_path.group(2)
        else:
            ecl_dict[kv.group(1)] = kv.group(2)
  return ecl_dict

def ecl2config(ecl_filename, config_filename, prod='FDD'):
  ecl_dict = parse_ecl(ecl_filename, prod)
  with open(config_filename, 'r') as f:
    for line in f:
      new_line = line
      for k, v in ecl_dict.items():
        m = r_cfg_keyval.match(line)
        # We keep the line as is if the value has lower-case letters (e.g. promoted/sct_trunk) - not used
        if m.group(1) == k: # and m.group(2).isupper():
          new_line = '  ' + k + ' ' + v
          break
      print(new_line.rstrip())

if len(sys.argv) == 4:
    ecl2config(sys.argv[1], sys.argv[2], sys.argv[3])
else:
    ecl2config(sys.argv[1], sys.argv[2])

