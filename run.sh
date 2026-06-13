#!/usr/bin/env bash
#
# NayePankh DVMS — build & run (Linux / macOS)
# Requires only a JDK (Java 17+). No Maven/Gradle needed.
#
set -e
cd "$(dirname "$0")"

CP="lib/*"

echo "[1/2] Compiling sources..."
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out -cp "$CP" @sources.txt
rm -f sources.txt

echo "[2/2] Launching NayePankh DVMS..."
java -cp "out:$CP" com.nayepankh.dvms.Main
