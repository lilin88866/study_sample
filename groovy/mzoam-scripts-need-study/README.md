# CI and SCM scripts for Megazone

CI is executed in [mzoamci Jenkins](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/)

## Main jenkinsfiles

### [push-event-trigger.groovy](jenkinsfiles/push-event-trigger.groovy)
- Used by [push-event-trigger](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/push-event-trigger/) Jenkins job
- Job is triggered by gitlab webhooks every time there is change pushed to any of the MZ SW modules
- This job serializes the changes and triggers push-event-pipeline for every change
- Publishes the git commit hash to [coop](coop.int.net.nokia.com) for the triggering module.
- Mzoam-scripts merge request changes for this pipeline are tested in [mzoam-scripts-push-event-trigger-merge-request](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/mzoam-scripts/job/mzoam-scripts-push-event-trigger-merge-request/) Jenkins job
- For mzoam-scripts merge requests push-event-pipeline-stub job is build instead of push-event-pipeline job.

### [push-event-pipeline.groovy](jenkinsfiles/push-event-trigger.groovy)
- Used by [push-event-pipeline/](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/push-event-pipeline/) Jenkins job
- Triggered by push-event-trigger.groovy
- Builds all MZ OAM modules from the given git hash id/branch and triggers jobs for UT, Endeavour SCT and HW SCT as part of the pipeline
- Promotes MZ OAM modules by tagging them with the tag name specified in job parameters
- Creates and publishes MZ release note for CBTS CB
- Publishes status to [coop](coop.int.net.nokia.com) for UT and Endeavour SCT
- Mzoam-scripts merge request changes for this pipeline are tested in [mzoam-scripts-push-event-pipeline-merge-request](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/mzoam-scripts/job/mzoam-scripts-push-event-pipeline-merge-request/) Jenkins job
- By default UT, endeavour SCT and building OAM packages are disabled when running CI for the mzoam-scripts merge requests. You can enable those in your merge request by giving these magic words on the description:
    - RUN_UT
    - RUN_ENDEAVOUR_SCT
    - RUN_BUILD_ALL_OAM_PACKAGES
- To test coop data posting in push-event-pipeline add `POST_COOP_DATA` to the merge request description.
- For mzoam-scripts merge requests push-event-hw-sct-stub job is build instead of push-event-hw-sct job.

### [push-event-hw-sct.groovy](jenkinsfiles/push-event-hw-sct.groovy)
- Used by [push-event-hw-sct](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/All/job/push-event-hw-sct/) Jenkins job
- Triggered by push-event-pipeline.groovy
- Fetches built MZ OAM modules tgz from the upstream job and executes HW SCT in the given HW SCT environment
- Mzoam-scripts merge request changes for this pipeline are tested in [mzoam-scripts-push-event-hw-sct-merge-request](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/mzoam-scripts/job/mzoam-scripts-push-event-hw-sct-merge-request/) Jenkins job
- By default HW SCT is disabled when running CI for the mzoam-scripts merge requests. You can enable HW SCT in your merge request by giving following keyword in the merge request description:
    - RUN_HW_SCT
- When RUN_HW_SCT is used for mzoam-scripts merge request, by default HW SCT is run using mzoam modules on master branch. You can set used mzoam module branch for HW SCT in your merge request by giving following keyword in the merge request description:
    - CBTS_HW_SCT_TARGET_BRANCH: MZOAM module branch e.g. cbts18
- Limitations, see issue [111](https://gitlabe1.ext.net.nokia.com/mzoam/mzoam-scripts/issues/111) for more information

### [module-merge-request-HW-SCT.groovy](jenkinsfiles/module-merge-request-HW-SCT.groovy)
- Used by [merge-requests-CBTS-HW-SCT](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/merge-requests-CBTS-HW-SCT/) and
          [merge-requests-HW-SCT](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/merge-requests-HW-SCT/) Jenkins jobs
- Job merge-requests-CBTS-HW-SCT is triggered by MZ OAM modules merge requests from Baltig Gitlab (filtered target branches are 5G_PoC_OAM_1, master)
- Job merge-requests-HW-SCT is triggered by MZ OAM modules merge requests from IT Gitlab
- Builds the MZ OAM module and possible dependent merge requests
- Builds rest of the MZ OAM modules from the latest versions on the target branch
- Executes HW SCT for the build modules
- Mzoam-scripts merge request changes for this pipeline are stested in [mzoam-scripts-module-hw-sct-merge-reques](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/mzoam-scripts/job/mzoam-scripts-module-hw-sct-merge-request/) Jenkins job
- To skip execution of module-merge-request-HW-SCT.groovy for a merge request, either mzoam-scripts or other MZ OAM module, you need to give following keyword in the merge request description:
    - SKIP_CBTS_HW_SCT
- To execute merge request in certain environment, you can give one or more of the following keywords in the merge request description to limit the target environment selection:
    - CBTS_HW_SCT_FSM_VERSION: FSM version e.g. FSM4
    - CBTS_HW_SCT_RF_MODULE_TYPE: RF module type e.g. FHFB
    - CBTS_HW_SCT_UE_REQUIRED
    - CBTS_HW_SCT_BTS_ID: BTS id e.g. 3401, when BTS id is given to specify environment then FSM version, RF module type and UE parameters are not taken into account.
    - CBTS_HW_SCT_TARGET_BRANCH: MZOAM module branch e.g. cbts18, this is useful when merge request is needed to run on other HW SCT environment than default target branch (e.g. in case of mzoam-scripts merge request run on cbts18 environment instead of master)
- Snapshot is not stored to Jenkins artifacts by default, because it would fill Jenkins diskspace. To store snapshot into Jenkins artifacts from HW SCT add this keyword in the merge request description:
    - CBTS_HW_SCT_COLLECT_SNAPSHOT
- HW SCT isn't executed in environments having BROKEN or LOCKED labels by default. When there is selected BTS environment having BROKEN or LOCKED labels by design, add also this keyword in the merge request description:
    - CBTS_HW_SCT_IGNORE_BROKEN_AND_LOCKED_LABELS

### [merge-request-checker.groovy](jenkinsfiles/merge-request-checker.groovy)
- Script used to validate a merge request according to the acceptance criteria
- Used by [merge-request-checker](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/merge-request-checker/) Jenkins job
- To skip all checks and pass successful status to pipeline include this keyword in the merge request description
    - SKIP_PIPELINE_CHECK <reason this keyword was used>

If the file pipelines.json exists in the merge request repository its contents are used as a list of pipelines which will be expected to have passed before merge request can be accepted. Content follows structure similar to:
```json
[
  {
    "name": "CBTS HW SCT",
    "skip_keyword": "SKIP_CBTS_HW_SCT"
  },
  {
    "name": "HW SCT MR",
    "skip_keyword": "SKIP_HW_SCT"
  }
]
```

If skip_keyword associated with given pipeline is found in merge request description the pipeline is considered failed even if status was 'success'

#### HW SCT post checks

Top level MZ OAM modules can add their own post checks to be executed after the merge request HW SCT. To do this a file named `hwSctPost.groovy` needs to be placed on the root folder of the module repository.

Currently only supported post check is `checkLogs`. hwSctPost.groovy has to contain function with following signature:

```groovy
String checkLogs(String target) {}
```

Here is an example of the `hwSctPost.groovy` content.

```groovy
String checkLogs(String target)
{
    String returnString = ''
    try {
        List targetsToCheck = ['oam']
        List allowedErrorLogs = [
            'ERR/RACOAM: Whitelisted error logs are listed in this array'
        ]
        if (targetsToCheck.contains(target)) {
            returnString = hwSctUtil.getFilteredErrorLogs('racoam', allowedErrorLogs, 'startup_RACOAM.log')
        }
    } catch (err) {
        echo "checkLogs failed with $err"
        throw err
    }
    return returnString
}

return this
```

- `target` is the name of the VM (`oam`, `ces`, ..) or in case of RAP it will be `rap`.
- If `checkLogs` returns non-empty String HW SCT result will be set to UNSTABLE.

## Utility jenkinsfiles

### [module-promotion-status.groovy](jenkinsfiles/module-promotion-status.groovy)
- Used by [promotion status jobs](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/) to check whether the latest commit id has been promoted

### [build-oam-packages.groovy](jenkinsfiles/build-oam-packages.groovy)
- Helper functions for building MZ OAM modules

### [hw-sct.groovy](jenkinsfiles/hw-sct.groovy)
- HW SCT functions used by push-event-hw-sct.groovy and module-merge-request-HW-SCT.groovy

### [coop.groovy](jenkinsfiles/coop.groovy)
- Helper functions for [coop](coop.int.net.nokia.com) used by main Jenkinsfiles

### [ue-test.groovy](jenkinsfiles/ue-test.groovy)
- For triggering separate [Execute-UE-tests](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/Tools/job/Execute-UE-tests/) Jenkins job
- Not triggered automatically

### [collect-logs.groovy](jenkinsfiles/collect-logs.groovy)
- For triggering separate [Collect-logs](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/Tools/job/Collect-logs/) Jenkins job
- Not triggered automatically

### [update-env-from-ecl.groovy](jenkinsfiles/update-env-from-ecl.groovy)
- For updating [env](https://gitlabe1.ext.net.nokia.com/mzoam/env) automatically from the ECL changes
- Used in [update-env-from-ECL](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/view/all/job/MZOAM/job/update-env-from-ECL/) job, which is triggered by [ECL-trigger](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/job/ECL-trigger/).

### [create_images_and_stack_to_cloud.groovy](jenkinsfiles/tools/create_images_and_stack_to_cloud.groovy)
- For [Create-cbts-images-and-stack-to-cloud](http://mzoamci.eecloud.dynamic.nsn-net.net:8080/job/MZOAM/view/Tools/job/Create-cbts-images-and-stack-to-cloud/) Jenkins job
- Not triggered automatically
- This module does not have it's own mzoam-scripts merge request job. Testing needs to be done with replying build.

## Robot tests

Robot tests and libraries used in HW SCT are in [robot](robot) folder.

SCF files for each testline are in siteoam site_conf/CBTS_HW_SCT

Other testline parameters are stored in [site_conf](site_conf) folder json parameter files

