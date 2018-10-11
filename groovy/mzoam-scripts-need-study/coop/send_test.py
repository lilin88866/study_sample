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
    parser = argparse.ArgumentParser(description="Test program to post scci data to Coop")
    parser.add_argument("--component", required=True, help="Specify the software component to publish to. ex. nodeoam, siteoam")
    parser.add_argument("--revision", required=True, help="The revision of the commit made")
    parser.add_argument("--test_url", required=True, help="Url to Jenkins which has the test info")
    parser.add_argument("--start_time", required=True, help="Test start time. Unixtimestamp in String form")
    parser.add_argument("--end_time", required=True, help="Test end time. Unixtimestamp in String form")
    parser.add_argument("--test_result", required=True, help="PASS, FAIL, SKIP")
    parser.add_argument("--test_type", required=True, help="ex. UT, SCT, BAT")

    parser.add_argument("--coop_url", default="http://coop.int.net.nokia.com:3001")
    args = parser.parse_args()
    repo_url = "git@gitlabe1.ext.net.nokia.com:mzoam/" + args.component + ".git"

    # Convert string unixtimestamps to int
    start_time = int(args.start_time)
    end_time = int(args.end_time)


    coop = CoopClient(url=args.coop_url, sc=args.component)
    coop.send_test_results(revision=args.revision, type=args.test_type,
                       test_url=args.test_url, test_result=args.test_result,
                       start_time=start_time, end_time=end_time,
                       repo=args.component, repo_url=repo_url)


if __name__ == "__main__":
    main()



