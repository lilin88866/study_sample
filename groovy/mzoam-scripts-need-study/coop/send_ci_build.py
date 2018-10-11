import argparse
import json
import requests
import os
import sys
import time
from coop import CoopClient
# At the moment the idea is that the groovy script calls this script to post the build data into coop.
# We want to give promotion tag only to builds that get published aka no tests fail.
def main():
    parser = argparse.ArgumentParser(description="Script for sending the CI build data to Coop.")
    parser.add_argument("--build_components_json_file", required=True,
                        help="This file needs to be in the workspace!")

    parser.add_argument("--build_result", required=True)
    parser.add_argument("--build_id", required=True)
    parser.add_argument("--start_time", required=True)
    parser.add_argument("--end_time", required=True)
    parser.add_argument("--releasenote_url", required=True)
    parser.add_argument("--build_url", required=True)
    parser.add_argument("--ecl_url", required=True)
    parser.add_argument("--coop_url", default="http://coop.int.net.nokia.com:3001")
    parser.add_argument("--sc", default="mzoam")
    parser.add_argument("--bl", default="HETRAN")
    parser.add_argument("--branch", default="master")
    parser.add_argument("--email", default="I_MBB_HRAN_SW1_SCM_CI_WTF@internal.nsn.com")
    args = parser.parse_args()

    # Convert string unixtimestamps to int
    start_time = int(args.start_time)
    end_time = int(args.end_time)

    coop = CoopClient(url=args.coop_url, sc=args.sc)

    with open(args.build_components_json_file) as json_data:
        try:
            build_components = json.load(json_data)
        except IOError:
            print("Could not read file: %s".format(args.build_components_json_file))
            sys.exit(1)

    print("Build Component Json Data sent: ")
    print(build_components)

    coop.send_ci_build_results(build_components, args.bl, args.branch, args.build_id, start_time,
                           end_time, args.build_result, args.build_url, args.releasenote_url, args.ecl_url, args.email)
if __name__ == "__main__":
    main()

