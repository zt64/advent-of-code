#!/usr/bin/env bash
set -euo pipefail

root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
encoded_args=""
for arg in "$@"; do
    encoded_args+="$(printf '%s' "$arg" | base64 | tr -d '\n'),"
done
export AOC_RUN_ARGS="$encoded_args"
export JAVA_OPTS="${JAVA_OPTS:-} --enable-native-access=ALL-UNNAMED"

exec 3>&1
"$root/gradlew" -p "$root" --quiet --warning-mode none --console=plain :loader:run 2>&1 1>&3
