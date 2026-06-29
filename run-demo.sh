#!/usr/bin/env bash
#
# Zero-dependency demo: compiles the framework-agnostic membership core with the JDK and runs
# an end-to-end, asserted walkthrough of every flow. No Gradle, no internet, no Spring required —
# only a JDK (javac + java) on the PATH.
#
set -euo pipefail
cd "$(dirname "$0")"

OUT=build/demo-classes
SRCS=build/demo-srcs.txt
rm -rf "$OUT"
mkdir -p "$OUT" build

echo ">> Collecting core sources (excluding the Spring web/config layer)..."
find src/main/java -name '*.java' \
  ! -path '*/api/*' \
  ! -path '*/config/*' \
  ! -name 'MembershipApplication.java' \
  ! -name 'DataSeeder.java' > "$SRCS"

echo ">> Compiling $(wc -l < "$SRCS" | tr -d ' ') files with javac..."
javac -d "$OUT" "@$SRCS"

echo ">> Running SelfCheck..."
echo
java -cp "$OUT" com.firstclub.membership.demo.SelfCheck
