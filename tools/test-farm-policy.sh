#!/usr/bin/env bash
# Runs the actual dependency-free production policy, not a reimplementation.
# Normal use: JAVA_HOME=/path/to/jdk21 tools/test-farm-policy.sh
# A JRE with Eclipse compiler: JAVA=/path/to/java ECJ_JAR=/path/to/ecj.jar tools/test-farm-policy.sh
set -euo pipefail
cd "$(dirname "$0")/.."
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
java_bin="${JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/}java}"
javac_bin="${JAVAC:-${JAVA_HOME:+$JAVA_HOME/bin/}javac}"
sources=(src/main/java/com/blacklist/performance/FarmRenderPolicy.java src/test/java/com/blacklist/performance/FarmRenderPolicyChecks.java)
if [[ -n "${ECJ_JAR:-}" ]]; then
    "$java_bin" -jar "$ECJ_JAR" -21 -proc:none -d "$classes" "${sources[@]}"
else
    "$javac_bin" --release 21 -proc:none -d "$classes" "${sources[@]}"
fi
"$java_bin" -cp "$classes" com.blacklist.performance.FarmRenderPolicyChecks
