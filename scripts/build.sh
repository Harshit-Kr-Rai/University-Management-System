#!/usr/bin/env bash
# Compiles all sources into ./out (requires JDK 11+).
set -e
cd "$(dirname "$0")/.."
rm -rf out && mkdir -p out
find src test -name '*.java' > out/sources.txt
javac -d out @out/sources.txt
echo "Build OK -> out/"
