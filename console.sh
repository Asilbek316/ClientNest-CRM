#!/bin/sh
# Console (text) version. ./console.sh --demo runs it without MySQL.
cd "$(dirname "$0")"
[ -f dist/clientnest-crm.jar ] || ./build.sh || exit 1
java -Ddb.config=db.properties -jar dist/clientnest-crm.jar --console "$@"
