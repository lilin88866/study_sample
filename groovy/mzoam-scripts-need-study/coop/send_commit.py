import argparse
import json
import requests
import os
import sys
import time
import logging
from coop import CoopClient
from subprocess import Popen, PIPE


# TODO: Study using GitPython here
def git_clone(repo_url):
    logger = logging.getLogger(__name__)
    command = "git clone " + repo_url
    p = Popen(command, shell=True, stdout=PIPE, stderr=PIPE)
    output, error = p.communicate()
    if p.returncode is not 0:
        logger.error("Git clone failed: \n%s" % (error))
        sys.exit(1)
    else:
        logger.info("Git clone worked [OK]")


# TODO: Study using GitPython here
def get_git_merge_data(commit_count):
    logger = logging.getLogger(__name__)
    GIT_COMMIT_FIELDS = ["id", "author_name", "author_email", "date", "message"]
    GIT_LOG_FORMAT = ["%H", "%an", "%ae", "%ct", "%B"]
    GIT_LOG_FORMAT = "%x1f".join(GIT_LOG_FORMAT) + "%x1e"
    p = Popen("git log -n '%s' --format='%s'" % (commit_count, GIT_LOG_FORMAT), shell=True, stdout=PIPE)
    (log, error) = p.communicate()
    if p.returncode is not 0:
        logger.error("Git log failed: \n%s" % (error))
        sys.exit(1)
    else:
        log = log.strip("\n\x1e").split("\x1e")
        log = [row.strip().split("\x1f") for row in log]
        log = [dict(zip(GIT_COMMIT_FIELDS, row)) for row in log]
        return log

# This script sends the commit data of given repo to coop visualisation service.
# It gets the repourl and component name from the commandline arguments specified
# in the jenkins jobs. Then it parses the git log for commit data and posts the data to coop.
def main():
    parser = argparse.ArgumentParser(description="This script posts the commit data of specific repo to Coop")
    parser.add_argument("--component", help="Software component name which commit data we want to post to Coop. ex. nodeoam")
    parser.add_argument("--repo", help="The software component git repo URL, ex git@gitlabe1.ext.net.nokia.com:mzoam/nodeoam")
    parser.add_argument("--coop_url", default="http://coop.int.net.nokia.com:3001")
    parser.add_argument("--branch", default="master")
    parser.add_argument("--commit_count", type=int, default=5, help="How many commits are parsed from the git log and sent to Coop")
    args = parser.parse_args()

    logging.basicConfig(level=logging.INFO)
    logger = logging.getLogger(__name__)
    logger.info("Started logging")

    coop = CoopClient(url=args.coop_url, sc=args.component)

    # Clone the repo so we can get the commit data.
    git_clone(args.repo)

    # Change dir to the SC git repo, since we also clone the scm scripts repo
    # in the jenkins job and we only want the git log of the SC repo.
    old_path = os.getcwd()
    new_path = old_path + "/" + args.component
    os.chdir(new_path)

    git_log = get_git_merge_data(args.commit_count)

    for i, commit in enumerate(git_log):
        if i > len(git_log)-2:
            break
        coop.send_commit(revision=commit["id"], parent_revision=git_log[i+1]["id"],
                     repo_url=args.repo, time=commit["date"],
                     commit_message=commit["message"], author=commit["author_name"],
                     mail=commit["author_email"], branch=args.branch, loc=0)

    logger.info("Sending commit data to Coop [OK]")

if __name__ == "__main__":
    main()

