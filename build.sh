#!/bin/sh
# Builds bin/ and dist/clientnest-crm.jar (JDK 8 or newer)
set -e
cd "$(dirname "$0")"
rm -rf bin && mkdir -p bin dist/lib
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -d bin $(find src/main/java -name "*.java")
printf 'Main-Class: com.clientnest.crm.Main\nClass-Path: lib/mysql-connector-j.jar lib/mariadb-java-client.jar\n' > manifest.txt
jar cfm dist/clientnest-crm.jar manifest.txt -C bin .
rm manifest.txt
cp lib/mariadb-java-client.jar dist/lib/
[ -f lib/mysql-connector-j.jar ] && cp lib/mysql-connector-j.jar dist/lib/ || true
echo "Build OK: dist/clientnest-crm.jar"
