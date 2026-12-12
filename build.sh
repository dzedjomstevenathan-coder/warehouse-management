#!/bin/bash
# Compiles all the code and creates warehouse.jar
rm -rf build warehouse.jar
mkdir build
javac -cp lib/sqlite-jdbc.jar -d build $(find src -name "*.java") || { echo "Compilation failed."; exit 1; }
jar cfm warehouse.jar MANIFEST.MF -C build .
echo "Build finished: warehouse.jar"
