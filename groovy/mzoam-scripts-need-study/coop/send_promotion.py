import argparse
import json
import requests
import os
import sys
import time
from coop import CoopClient


def main():
    parser = argparse.ArgumentParser(description="Test program to post scci data to Coop")
    parser.add_argument("--component", required=True, help="Specify the software component to publish to.")
    parser.add_argument("--revision", required=True, help="The revision of the commit made")

    #TODO: Remove default argument for this argument and get some proper urls
    parser.add_argument("--promotion_url", default="http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/push-event-pipeline/",
                        help="Url to the job that performed  the promotion")
    parser.add_argument("--coop_url", default="http://coop.int.net.nokia.com:3001")
    args = parser.parse_args()

    repo_url = "git@gitlabe1.ext.net.nokia.com:mzoam/" + args.component + ".git"
    current_time = int(time.time())

    coop = CoopClient(url=args.coop_url, sc=args.component)
    coop.send_promotion(revision=args.revision, repo=args.component, repo_url=repo_url,
                            time=current_time, promotion_url=args.promotion_url)

if __name__ == "__main__":
    main()



