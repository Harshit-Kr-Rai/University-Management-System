#!/usr/bin/env bash
cd "$(dirname "$0")/.."
[ -d out ] || ./scripts/build.sh
java -cp out com.university.Main "$@"
