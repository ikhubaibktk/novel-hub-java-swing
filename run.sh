#!/bin/sh
# Build and start Novel Hub (needs JDK 11 or newer).
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out -sourcepath src src/novelhub/Main.java && java -cp out novelhub.Main
