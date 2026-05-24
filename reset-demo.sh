#!/bin/bash

set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

if docker compose version >/dev/null 2>&1; then
    COMPOSE_CMD="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
    COMPOSE_CMD="docker-compose"
else
    echo "未检测到 docker compose，请先安装 Docker Desktop 或 docker-compose。"
    exit 1
fi

$COMPOSE_CMD -f "${ROOT_DIR}/docker-compose.yml" down -v --remove-orphans
$COMPOSE_CMD -f "${ROOT_DIR}/docker-compose.yml" up --build -d
