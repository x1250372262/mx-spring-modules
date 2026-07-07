#!/bin/bash
# ============================================
# 修改下面这一个变量即可
# ============================================
APP_NAME="mx-spring-demo"

# ============ 以下通常不用改 ============
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_HOME="$(cd "$SCRIPT_DIR/.." && pwd)"
PID_FILE="$APP_HOME/$APP_NAME.pid"

do_kill() {
    local pid=$1
    echo "Stopping $APP_NAME (pid $pid) ..."
    kill "$pid" 2>/dev/null
    local timeout=30
    while kill -0 "$pid" 2>/dev/null && [ $timeout -gt 0 ]; do
        sleep 1
        timeout=$((timeout - 1))
    done
    if kill -0 "$pid" 2>/dev/null; then
        echo "Force killing ..."
        kill -9 "$pid" 2>/dev/null
    fi
    echo "$APP_NAME stopped"
}

# 1) 按 PID 文件
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
        do_kill "$PID"
        rm -f "$PID_FILE"
        exit 0
    fi
fi

# 2) 按 java 进程命令行查找（匹配 jar 名 或应用名）
PID=$(ps -ef | grep -E "java.*$APP_NAME" | grep -v grep | awk '{print $2}')
if [ -n "$PID" ]; then
    do_kill "$PID"
    rm -f "$PID_FILE"
    exit 0
fi

rm -f "$PID_FILE"
echo "$APP_NAME is not running"
# 调试：看看 java 进程列表
java_proc=$(ps -ef | grep java | grep -v grep)
if [ -n "$java_proc" ]; then
    echo "--- running java processes ---"
    echo "$java_proc"
fi
