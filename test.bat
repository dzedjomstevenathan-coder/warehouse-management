@echo off
REM Runs the automatic checks (run build.bat first)
java -cp "warehouse.jar;lib\sqlite-jdbc.jar" com.team13.members_to_add.SelfTest
