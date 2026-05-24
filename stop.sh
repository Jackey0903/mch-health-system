#!/bin/bash

set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

if docker compose version >/dev/null 2>&1; then
    docker compose -f "${ROOT_DIR}/docker-compose.yml" down
elif command -v docker-compose >/dev/null 2>&1; then
    docker-compose -f "${ROOT_DIR}/docker-compose.yml" down
else
    echo "未检测到 docker compose，请先安装 Docker Desktop 或 docker-compose。"
    exit 1
fi
