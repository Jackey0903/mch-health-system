#!/bin/bash

set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
FORCE_BUILD=0

if [ "${1:-}" = "--build" ]; then
    FORCE_BUILD=1
fi

compose_cmd() {
    if docker compose version >/dev/null 2>&1; then
        docker compose "$@"
    elif command -v docker-compose >/dev/null 2>&1; then
        docker-compose "$@"
    else
        echo "未检测到 docker compose，请先安装 Docker Desktop 或 docker-compose。"
        exit 1
    fi
}

wait_http() {
    local url="$1"
    local expect="$2"
    local expect_alt="${3:-}"
    local name="$4"
    local attempts=40

    while [ "$attempts" -gt 0 ]; do
        code=$(curl -s -o /dev/null -w "%{http_code}" "$url" || true)
        if [ "$code" = "$expect" ] || [ "$code" = "$expect_alt" ] || [ "$code" = "200" ]; then
            echo "✅ ${name}已就绪"
            return 0
        fi
        attempts=$((attempts - 1))
        sleep 3
    done

    echo "⚠️  ${name}启动超时，请执行 compose_cmd logs 查看日志。"
    return 1
}

if ! docker info >/dev/null 2>&1; then
    echo "Docker 守护进程未运行，请先启动 Docker Desktop。"
    exit 1
fi

echo "========================================="
echo "  妇幼健康信息管理系统一键启动"
echo "========================================="
echo "[1/3] 构建并启动 MySQL、后端和前端容器..."
if [ "$FORCE_BUILD" -eq 1 ]; then
    compose_cmd -f "${ROOT_DIR}/docker-compose.yml" up --build -d
else
    compose_cmd -f "${ROOT_DIR}/docker-compose.yml" up -d
fi

echo "[2/3] 等待后端服务启动..."
wait_http "http://localhost:8080/api/user/info" "401" "403" "后端服务"

echo "[3/3] 等待前端页面启动..."
wait_http "http://localhost:3000" "200" "" "前端服务"

echo ""
echo "========================================="
echo "  ✅ 系统已启动"
echo "========================================="
echo "前端地址: http://localhost:3000"
echo "后端地址: http://localhost:8080/api"
echo ""
echo "默认账号（统一密码: 123456）"
echo "  普通用户: parent_demo"
echo "  医生账号: doctor_demo"
echo "  管理员账号: admin_demo"
echo ""
echo "查看日志:"
echo "  docker compose -f ${ROOT_DIR}/docker-compose.yml logs -f backend"
echo "  docker compose -f ${ROOT_DIR}/docker-compose.yml logs -f frontend"
echo "  docker compose -f ${ROOT_DIR}/docker-compose.yml logs -f mysql"
echo ""
echo "如需在代码更新后强制重建镜像，请执行:"
echo "  ./start.sh --build"
