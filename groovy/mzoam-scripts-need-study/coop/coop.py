import json
import requests
import os
import sys
import logging

class CoopClient:
    """
    @url  : Coop url for example http://testcoop.china.nsn-net.net
    @sc   : Software component for example mzoam in our case.
    """
    def __init__(self, url, sc):
        self.url = url
        self.sc = sc

    # Used to post commit information of separate components ex. nodeoam.
    def get_sc_builds_api_url(self):
        return "{}/api/scbuilds/{}".format(self.url, self.sc)

    # Used to post ci build information.
    def get_scm_build_update_api_url(self):
        return "{}/api/scm/build/update".format(self.url)

    # Used to post ci build test information.
    def get_pci_data_api_url(self):
        return "{}/api/pci/data".format(self.url)

    def post(self, url, data):
        headers = {"Content-Type" : "application/json"}
        try:
            r = requests.post(url, data=json.dumps(data), headers=headers, timeout=300)
            if r.status_code == 200 or r.status_code == 201:
                print("Posting data to Coop was successful with HTTP status code: " + str(r.status_code))
            else:
                print("Posting data to Coop failed with HTTP status code: " + str(r.status_code))
                sys.exit(1)
        # Dns failure, refused connection, etc
        except requests.Timeout:
            print("Post request to Coop timed out.")
            sys.exit(1)
        except requests.HTTPError:
            print("HTTPError, while trying to post data to Coop")
            sys.exit(1)
        except requests.ConnectionError:
            print("ConnectionError while trying to post the build data to Coop.")
            sys.exit(1)
        except requests.RequestException:
            print("General Error while trying to post data to Coop")
            sys.exit(1)

    def send_commit(self, revision, parent_revision, repo_url, time, commit_message, author, mail, branch, loc):
        data = {
            "revision"   : revision,
            "parents"    : [parent_revision],
            "sc"         : repo_url,
            "commitrepo" : repo_url,
            "date"       : time,
            "message"    : commit_message,
            "author"     : author,
            "mail"       : mail,
            "branch"     : branch,
            "loc"        : loc
           }

        url = self.get_sc_builds_api_url()
        self.post(url, data)
        print("Sending commit data to Coop [OK]")

    def send_promotion(self, revision, repo, repo_url, time, promotion_url):
        data = {
            "revision" : revision,
            "sc" : repo,
            "commitrepo" : repo_url,
            "promotedrev" : revision,
            "promotedtime" : time,
            "promotedrepo" : repo_url,
            "promotedurl"  : promotion_url,
            "promotedauto" : True,
            "tag" : revision
           }

        url = self.get_sc_builds_api_url()
        self.post(url, data)
        print("Sending promotion data to Coop [OK]")

    def send_ci_build_results(self, build_components, bl, branch, build_id, start_time,
                              end_time, build_result, build_url, releasenote_url, ecl_url,
                              provider_email):
        data = {
            "provider_email" : provider_email,
            "bl" : bl,
            "product" : self.sc,
            "type" : "scbuild",
            "branch" : branch,
            "buildid" : build_id,
            "buildstart" : start_time,
            "buildend" : end_time,
            "buildresult" : build_result,
            "buildurl" : build_url,
            "buildlinks" :
            [
                {
                    "name" : "Link to Releasenote",
                    "link" : releasenote_url,
                },
                {
                    "name" : "Link to ECL",
                    "link" : ecl_url,
                }
            ],
            "promotion" : build_components,
            "rollback" : "no",
            "rollbackInfo" : {},
            "buildhighlightissue" : {},
            "clean_build" : "yes"
        }
        url = self.get_scm_build_update_api_url()
        self.post(url, data)
        print("Sending Ci build results to Coop [OK]")

    # NOTE: This is not used anywhere currently
    def send_sci_test_results(self, bl, build_id, start_time, end_time, branch, test_result_url, test_hierarchy,
                                test_count, pass_count, fail_count, pass_criteria, feature_tested, description, exec_frequency):
        data = [
                {
                    "bl" : bl,
                    "product" : self.sc,
                    "branch" : branch,
                    "type" : "scbuild",
                    "buildid" : build_id,
                    "test_hierarchy" : test_hierarchy,
                    "start" : start_time,
                    "planned_count" : test_count,
                    "pass_count" : pass_count,
                    "fail_count" : fail_count,
                    "feature_tested" : feature_tested,
                    "end" : end_time,
                    "result_url" : test_result_url,
                    "provider_email" : "I_MBB_HRAN_SW1_SCM_CI_WTF@internal.nsn.com",
                    "pass_criteria": pass_criteria,
                    "exec_frequency" : exec_frequency,
                    "description" : description


                }
               ]
        url = self.get_pci_data_api_url()
        self.post(url, data)

    # TODO: Add branch parameter and test if it works.
    def send_test_results(self, revision, type, test_url, test_result, start_time, end_time, repo, repo_url):
        data = {
            "revision" : revision,
            "sc" : repo,
            "commitrepo" : repo_url,
            type + "start" : start_time,
            type + "end" : end_time,
            type + "result" : test_result,
            type + "url" : test_url,
           }
        url = self.get_sc_builds_api_url()
        self.post(url, data)
        print("Sending test data to Coop [OK]")



