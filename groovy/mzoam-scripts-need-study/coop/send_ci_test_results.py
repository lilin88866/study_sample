import argparse
import json
import requests
import os
import sys
import time
from coop import CoopClient


# ----------------------------- THIS IS NOT USED ANYWHERE IN MZOAM CURRENTLY --------------------


# CAUTION: This script has not been tested with the new more modular design.
#          Currently do not have a use case to test this with but it's kept here as a placeholder for future
def main():
    parser = argparse.ArgumentParser(description="Test program to post scci data to Coop")
    parser.add_argument("--coop_url", default="http://coop.int.net.nokia.com:3001")
    parser.add_argument("--build_id", required=True)
    parser.add_argument("--start_time", required=True)
    parser.add_argument("--end_time", required=True)
    parser.add_argument("--sc", default="mzoam")
    parser.add_argument("--bl", default="HETRAN")
    parser.add_argument("--branch", default="master")
    parser.add_argument("--test_result_url", required=True, "The url where you can find more detailed test results")
    parser.add_argument("--test_hierarchy", required=True, help="Test hierarchy for example: SCT;UT ")
    parser.add_argument("--test_count", type=int, default=0, help="Amount of testcases ran")
    parser.add_argument("--pass_count", type=int, default=0, help="Amount of testcases passed")
    parser.add_argument("--fail_count", type=int, default=0, help="Amount of testcases failed")
    parser.add_argument("--feature_tested", type=int, default=0, help="Amount of features tested")
    parser.add_argument("--pass_criteria", type=float, default=0.0, help="Percent of test needed to pass in order to success build")
    parser.add_argument("--description", default="", help="Test description")
    parser.add_argument("--exec_frequency", default="buildly", help="buildly, daily, weekly or monthly")

    args = parser.parse_args()
    coop = CoopClient(url=args.coop_url, sc=args.sc)
    coop.send_sci_test_results(args.bl, args.build_id, args.start_time, args.end_time, args.branch, args.test_result_url,
                               args.test_hierarchy, args.test_count, args.pass_count, args.fail_count,
                               args.pass_criteria, args.feature_tested, args.description, args.exec_frequency)

if __name__ == "__main__":
    main()



