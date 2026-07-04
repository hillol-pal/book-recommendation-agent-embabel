#!/usr/bin/env bash

set -euo pipefail

script_dir="$(cd "$(dirname "$0")" && pwd)"
project_dir="$(cd "${script_dir}/.." && pwd)"

if [ -f "${project_dir}/.env" ]; then
    set -a
    # shellcheck disable=SC1091
    source "${project_dir}/.env"
    set +a
fi

if [ -z "${OPENAI_API_KEY:-}" ] && [ -z "${ANTHROPIC_API_KEY:-}" ]; then
    echo "ERROR: Set OPENAI_API_KEY or ANTHROPIC_API_KEY before running."
    echo "Example: export OPENAI_API_KEY=your_api_key"
    exit 1
fi

cd "${project_dir}"
./mvnw -Dmaven.test.skip=true spring-boot:run