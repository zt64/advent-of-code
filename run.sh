#!/usr/bin/env bash
set -euo pipefail

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
args=("$@")
export JAVA_OPTS="${JAVA_OPTS:-} --enable-native-access=ALL-UNNAMED"

exec 3>&1
"$root/gradlew" -p "$root" --quiet --warning-mode none --console=plain \
    :loader:run --args="${args}" 2>&1 1>&3