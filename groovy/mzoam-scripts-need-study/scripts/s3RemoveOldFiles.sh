#!/bin/bash

# Usage: ./s3RemoveOldFiles s3CfgFile bucketname "30 days"
 
 S3CFGFILE=$1
 BUCKET=$2
 TIMELIMIT=$3

s3cmd -c $S3CFGFILE ls -r s3://$BUCKET | grep " DIR " -v | while read -r line;
  do
    createDate=$(echo $line|awk {'print $1" "$2'})
    createDate=$(date -d"$createDate" +%s)
    olderThan=$(date -d"-$TIMELIMIT" +%s)
    if [[ $createDate -lt $olderThan ]]
      then
        fileName=$(echo $line|awk {'print $4'})
        if [[ $fileName != "" ]]
          then
            printf 'Deleting "%s"\n' $fileName
            s3cmd -c $S3CFGFILE del "$fileName"
        fi
    fi
  done;
