#!/bin/sh
# Bootstrap the official Gradle 8.1.1 wrapper if not present.
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
EXPECTED=ed2c26eba7cfb93cc2b7785d05e534f07b5b48b5e7fc941921cd098628abca58
verify() { if command -v sha256sum >/dev/null 2>&1; then sha256sum "$1" | cut -d ' ' -f1; else shasum -a 256 "$1" | cut -d ' ' -f1; fi; }
if [ ! -f "$JAR" ]; then
  echo 'Downloading official Gradle 8.1.1 wrapper JAR...'
  TMP="$JAR.tmp"
  trap 'rm -f "$TMP"' EXIT HUP INT TERM
  curl --fail --location --silent --show-error 'https://raw.githubusercontent.com/gradle/gradle/v8.1.1/gradle/wrapper/gradle-wrapper.jar' -o "$TMP"
  [ "$(verify "$TMP")" = "$EXPECTED" ] || { echo 'Wrapper checksum mismatch.' >&2; exit 1; }
  mv "$TMP" "$JAR"
fi
[ "$(verify "$JAR")" = "$EXPECTED" ] || { echo 'Wrapper checksum mismatch.' >&2; exit 1; }
if [ "${1:-}" = '--setup-only' ]; then echo 'Gradle wrapper ready.'; exit 0; fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
exec "$JAVA" -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
