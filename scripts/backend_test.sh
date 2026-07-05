#!/usr/bin/env bash
set -euo pipefail

print_section() {
  printf '\n==> %s\n' "$1"
}

SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)"
PROJECT_ROOT="$(CDPATH= cd -- "${SCRIPT_DIR}/.." && pwd -P)"
GRADLEW="${PROJECT_ROOT}/gradlew"

print_section "Resolving project root"
printf 'Project root: %s\n' "$PROJECT_ROOT"

if [ ! -x "$GRADLEW" ]; then
  printf 'ERROR: Gradle Wrapper is not executable: %s\n' "$GRADLEW" >&2
  printf 'Run: chmod +x gradlew\n' >&2
  exit 1
fi

print_section "Running fast backend developer checks"
cd "$PROJECT_ROOT"

"$GRADLEW" test

print_section "Fast backend checks completed"
