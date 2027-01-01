#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

# JDK 21 is used because the project targets Java 21 (records, switch expressions, Clock).
# Set JAVA_HOME to a JDK 21 installation, or put its bin directory on PATH.
if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

rm -rf build/classes build/evidence
mkdir -p build/classes build/evidence

javac -encoding UTF-8 -d build/classes $(find src/main/java -name '*.java')
python3 tests/scenario_suite.py build/classes todo.initial.Main todo.refactored.Main build/evidence

mkdir -p docs/evidence
cp build/evidence/scenario-input.txt build/evidence/initial.txt build/evidence/refactored.txt docs/evidence/
