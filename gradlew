#!/usr/bin/env sh
# Text-only Gradle launcher. The repository intentionally contains no binary files.
# Install Gradle 8.10.2 (the version pinned in gradle-wrapper.properties), then use
# this command exactly as a normal Gradle wrapper: ./gradlew build.
set -eu

if ! command -v gradle >/dev/null 2>&1; then
  echo 'Gradle 8.10.2 is required but was not found on PATH.' >&2
  echo 'Install Gradle 8.10.2, then rerun this command.' >&2
  exit 1
fi

exec gradle "$@"
