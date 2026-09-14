#!/bin/bash
# ============================================
# 修改下面这一个变量即可
# ============================================
APP_NAME="mx-demo"

# ============ 以下通常不用改 ============
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_HOME="$(cd "$SCRIPT_DIR/.." && pwd)"
JAR_FILE="$APP_HOME/$APP_NAME.jar"
PID_FILE="$APP_HOME/$APP_NAME.pid"
LOG_FILE="$APP_HOME/logs/startup.log"
CONF_DIR="$APP_HOME/conf"

JAVA_OPTS="${JAVA_OPTS:--Xms2g -Xmx2g -XX:+UseG1GC -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8}"
SPRING_OPTS="--spring.config.additional-location=file:$CONF_DIR/"

mkdir -p "$APP_HOME/logs"

if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
    echo "$APP_NAME is already running (pid $(cat $PID_FILE))"
    exit 1
fi

rm -f "$PID_FILE"

echo "Starting $APP_NAME ..."
echo "  jar  : $JAR_FILE"
echo "  conf : $CONF_DIR"
echo "  log  : $LOG_FILE"

nohup java $JAVA_OPTS -jar "$JAR_FILE" $SPRING_OPTS >> "$LOG_FILE" 2>&1 &
echo $! > "$PID_FILE"

sleep 5
if kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
    echo "$APP_NAME started OK (pid $(cat $PID_FILE))"
else
    echo "$APP_NAME start FAILED, last 20 lines of log:"
    tail -20 "$LOG_FILE"
    rm -f "$PID_FILE"
    exit 1
fi
