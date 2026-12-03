#!/bin/sh
# Unit + system tests. System tests use db.properties (or -Ddb.config) and rebuild clientnest_crm.
set -e
cd "$(dirname "$0")"
./build.sh
rm -rf test-bin && mkdir test-bin
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -cp bin:lib/junit-4.13.2.jar -d test-bin $(find src/test/java -name "*.java")
CP=bin:test-bin:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar:lib/mariadb-java-client.jar:lib/mysql-connector-j.jar
java -Ddb.config="${DB_CONFIG:-db.properties}" -cp "$CP" org.junit.runner.JUnitCore \
  com.clientnest.crm.service.ValidatorTest com.clientnest.crm.service.PasswordHasherTest \
  com.clientnest.crm.service.AuthServiceTest com.clientnest.crm.service.CustomerServiceTest \
  com.clientnest.crm.service.EmployeeServiceTest com.clientnest.crm.service.PerformanceServiceTest \
  com.clientnest.crm.system.JdbcSystemTest com.clientnest.crm.system.ConsoleSystemTest
