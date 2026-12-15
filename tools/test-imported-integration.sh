#!/usr/bin/env bash
# Pure production policies, no downloaded clients or fake Minecraft API.
set -euo pipefail
cd "$(dirname "$0")/.."
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
java_bin="${JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/}java}"
javac_bin="${JAVAC:-${JAVA_HOME:+$JAVA_HOME/bin/}javac}"
sources=(src/main/java/com/blacklist/gui/ImportedMenuGeometry.java src/main/java/com/blacklist/render/fusion/FusionTimeline.java src/test/java/com/blacklist/integration/ImportedIntegrationChecks.java)
if [[ -n "${ECJ_JAR:-}" ]]; then
    "$java_bin" -jar "$ECJ_JAR" -21 -proc:none -d "$classes" "${sources[@]}"
else
    "$javac_bin" --release 21 -proc:none -d "$classes" "${sources[@]}"
fi
"$java_bin" -cp "$classes" com.blacklist.integration.ImportedIntegrationChecks
