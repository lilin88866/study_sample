#!/bin/bash
echo "url,bodyCheck,reviewAdd2Check,reviewerCheck,replyCommentCheck" > $WORKSPACE/checkResult
if [ ! -d l1sw ]; then
    GIT_LFS_SKIP_SMUDGE=1 git clone "ssh://phyrxciman@gerrit.ext.net.nokia.com:29418/MN/L1/l1sw"
fi
cd l1sw
git fetch origin
git reset --hard origin/master
hashs=$(git log --since=$sinceDate --until=$untilDate --pretty=format:"%h")
for hash in $hashs
do
    echo $hash
    query=$(ssh -p 29418 phyrxciman@gerrit.ext.net.nokia.com gerrit query --format=JSON project:MN/L1/l1sw $hash)
    
    owner=${query#*'"owner":{'}
    owner=${owner%%'}'*}
    isHangzhou=$(echo $owner | grep -c "Hangzhou")
    if [[ $isHangzhou -eq 0 ]]; then
        continue
    fi
    
    changenumber=${query#*'"number":'}
    changenumber=${changenumber%%','*}
    url=${query#*'"url":"'}
    url=${url%%'"'*}
    
    #body check
    gerrit_query_msg=$(ssh -p 29418 phyrxciman@gerrit.ext.net.nokia.com gerrit query --format=JSON --current-patch-set --submit-records --all-reviewers project:MN/L1/l1sw change:$changenumber)
    commit_message=${gerrit_query_msg#*'"commitMessage":"'}
    commit_message=${commit_message%%'"'*}
    num=$(echo $commit_message | grep -o '\\n\\n' | wc -l)
    bodyCheck="OK"
    if [[ $num -ge 2 ]]; then
        bodyCheck="OK"
    else
        bodyCheck="NOK"
    fi
    
    #review +2 check
    owner_email=${owner#*'"email":"'}
    owner_email=${owner_email%%'"'*}

    owner_name=${owner#*'"name":"'}
    owner_name=${owner_name%%'"'*}

    reviewAdd2Check="OK"
    approver_num=`echo $gerrit_query_msg | grep -o '"Code-Review","value":"2"' | wc -l`
    if [[ ${approver_num} -eq 1 ]];then
        reviewAdd2=${gerrit_query_msg#*'"Code-Review","value":"2"'*'"email":"'}
        reviewAdd2=${reviewAdd2%%'"'*}
        if [[ $reviewAdd2 == ${owner_email} ]]; then
            reviewAdd2Check="NOK"
        fi
    fi

    #reviewers >=2 check
    reviewers=${gerrit_query_msg#*'"allReviewers":['}
    reviewers=${reviewers%%']'*}
    reviewer_num=$(echo $reviewers | sed 's/5g_l1_lf.jira@nokia.com//g' | sed 's/go@upgo.eecloud.dynamic.nsn-net.net//g' | sed "s/${owner_email}//g" | grep -o ".com" | wc -l)
    reviewerCheck="OK"
    if [[ $reviewer_num -lt 2 ]]; then
        reviewerCheck="NOK"
    fi

    #comment reply check
    replyCheck="OK"
    gerrit_query_comment=$(ssh -p 29418 phyrxciman@gerrit.ext.net.nokia.com gerrit query --format=JSON --comments --patch-sets project:MN/L1/l1sw change:$changenumber)
    lines=$(echo $gerrit_query_comment | grep -o '"line":[0-9]*' | sort -u)
    for eachline in $lines;
    do
        reply_num=$(echo $gerrit_query_comment | grep -o "$eachline,\"reviewer\":{\"name\":\"$owner_name\"" | wc -l)
        if [[ $reply_num -eq 0 ]]; then
            replyCheck="NOK"
        fi
    done
    
    echo "$url,$bodyCheck,$reviewAdd2Check,$reviewerCheck,$replyCheck" >> $WORKSPACE/checkResult
done
