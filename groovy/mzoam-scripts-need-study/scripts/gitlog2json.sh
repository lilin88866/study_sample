#!/usr/bin/env bash

git log \
    --pretty=format:'{%n  "commit": "%H",%n  "author": "%aN <%aE>",%n  "date": "%ad",%n  "subject":%nSTARTSANITIZE%s%nSTOPSANITIZE,%n  "body":%nSTARTSANITIZE%b%nSTOPSANITIZE},' \
    $@ | \
    sed '/STARTSANITIZE/,/STOPSANITIZE/{s/\\"/\"/g}' | \
    sed '/STARTSANITIZE/,/STOPSANITIZE/{s/\"/\\"/g}' | \
    sed '/STARTSANITIZE/!b;:a;/STOPSANITIZE/bb;$!{N;ba};:b;s/\n/\\n/;tb' | \
    sed ':begin;$!N;s/\nSTARTSANITIZE/\"/;tbegin;P;D' | \
    sed 's/\\nSTOPSANITIZE/\"/g' | \
    sed "$ s/,$//" | \
    awk 'BEGIN { print("[") } { print($0) } END { print("]") }'

# Sed and awk magic does:
# Escape \" -> " between markers
# Escape " -> \" between markers
# Change \n -> \\n between markers
# Change \nSTARTSTANITIZE -> "
# Change \\nSTOPSANITIZE -> "
# Remove last ,
# Put json array markers around the entries