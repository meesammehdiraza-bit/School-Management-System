#!/usr/bin/env sh
set -eu
mvn clean package
exec java -jar target/school-management-system-1.0.0.jar
