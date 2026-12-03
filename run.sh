#!/bin/sh
cd "$(dirname "$0")"
[ -f dist/clientnest-crm.jar ] || ./build.sh
java -Ddb.config=db.properties -jar dist/clientnest-crm.jar
