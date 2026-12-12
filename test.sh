#!/bin/bash
# Runs the automatic checks (needs build.sh first)
java -cp "warehouse.jar:lib/sqlite-jdbc.jar" com.team13.members_to_add.SelfTest
