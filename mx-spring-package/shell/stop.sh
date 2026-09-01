#!/bin/bash
# ============================================
# 停止脚本：只停止【本目录】下的实例，绝不误伤其它环境
# 定位方式：
#   1) 优先用本目录的 pid 文件（各环境 pid 文件在不同目录，天然隔离）
#   2) 兜底按 jar 的【绝对路径】精确匹配，正式/测试目录不同，路径唯一
# 因此正式、测试各部署在不同目录时，无需改 APP_NAME 也能安全停各自的实例
# ============================================
APP_NAME="mx-demo"

# ============ 以下通常不用改 ============
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_HOME="$(cd "$SCRIPT_DIR/.." && pwd)"
JAR_FILE="$APP_HOME/$APP_NAME.jar"
PID_FILE="$APP_HOME/$APP_NAME.pid"

do_kill() {
    local pid=$1
    echo "Stopping $APP_NAME (pid $pid, home $APP_HOME) ..."
    kill "$pid" 2>/dev/null
    local timeout=30
    while kill -0 "$pid" 2>/dev/null && [ $timeout -gt 0 ]; do
        sleep 1
        timeout=$((timeout - 1))
    done
    if kill -0 "$pid" 2>/dev/null; then
        echo "Force killing pid $pid ..."
        kill -9 "$pid" 2>/dev/null
    fi
    echo "$APP_NAME stopped"
}

# 1) 优先按 pid 文件（位于各自目录下）
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE" 2>/dev/null | tr -d '[:space:]')
    if [ -n "$PID" ] && kill -0 "$PID" 2>/dev/null; then
        do_kill "$PID"
        rm -f "$PID_FILE"
        exit 0
    fi
    # pid 文件存在但进程已不在 → 清掉，继续走兜底
    rm -f "$PID_FILE"
fi

# 2) 兜底：按 jar 绝对路径精确匹配，只命中本目录的 java 进程
PIDS=$(ps -ef | grep 'java' | grep -F "$JAR_FILE" | grep -v grep | awk '{print $2}')
if [ -n "$PIDS" ]; then
    for PID in $PIDS; do
        do_kill "$PID"
    done
    exit 0
fi

echo "$APP_NAME is not running"
