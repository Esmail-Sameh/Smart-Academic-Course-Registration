#!/usr/bin/env bash
# Build and run without Maven (requires JDK 17+).
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src/main -name '*.java')
java -cp out com.university.registration.Main
