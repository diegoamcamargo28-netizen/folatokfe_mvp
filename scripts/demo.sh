#!/usr/bin/env bash
set -euo pipefail
if command -v javac >/dev/null 2>&1; then JAVAC="javac"; else JAVAC="java -m jdk.compiler/com.sun.tools.javac.Main"; fi
rm -rf out; mkdir -p out
$JAVAC -encoding UTF-8 -d out src/*.java demo/DemoMvp.java
java -Dstdout.encoding=UTF-8 -cp out DemoMvp
