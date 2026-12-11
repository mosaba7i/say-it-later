#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

if [[ -f .env ]]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
else
  echo "warning: .env not found — release build will be unsigned" >&2
fi

if [[ $# -eq 0 ]]; then
  set -- bundleRelease
fi

exec ./gradlew "$@"
