#!/usr/bin/env bash
# Requires compiled main classes + real named Minecraft/Fabric dependencies, not API stubs.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MAIN_CLASSES:?Set MAIN_CLASSES to compiled production classes}"
: "${CLIENT_CLASSPATH:?Set CLIENT_CLASSPATH to the named Minecraft/Fabric dependency classpath}"
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT
java_bin="${JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/}java}"
javac_bin="${JAVAC:-${JAVA_HOME:+$JAVA_HOME/bin/}javac}"
cp="$MAIN_CLASSES:$CLIENT_CLASSPATH"
source=src/test/java/com/blacklist/integration/ImportedConfigurationChecks.java
if [[ -n "${ECJ_JAR:-}" ]]; then
    "$java_bin" -jar "$ECJ_JAR" -21 -proc:none -classpath "$cp" -d "$classes" "$source"
else
    "$javac_bin" --release 21 -proc:none -classpath "$cp" -d "$classes" "$source"
fi
"$java_bin" -cp "$classes:$cp" com.blacklist.integration.ImportedConfigurationChecks
