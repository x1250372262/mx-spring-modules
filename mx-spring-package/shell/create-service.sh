#!/bin/bash
# ============================================
# 用法: ./create-service.sh
# 修改下面两个变量即可
# ============================================
APP_NAME="mx-spring-demo"
APP_HOME="/usr/local/app/$APP_NAME"

# ============ 以下通常不用改 ============
SERVICE_FILE="/etc/systemd/system/$APP_NAME.service"
JAVA_BIN="${JAVA_HOME:-/usr/bin}/java"

if [ "$(id -u)" -ne 0 ]; then
    echo "请用 root 执行: sudo $0"
    exit 1
fi

cat > "$SERVICE_FILE" << EOF
[Unit]
Description=$APP_NAME
After=network.target

[Service]
Type=forking
User=root
ExecStart=$APP_HOME/bin/start.sh
ExecStop=$APP_HOME/bin/stop.sh
ExecReload=$APP_HOME/bin/restart.sh
Restart=on-failure
RestartSec=10
SuccessExitStatus=143
WorkingDirectory=$APP_HOME
PIDFile=$APP_HOME/$APP_NAME.pid

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
echo "服务已创建: $SERVICE_FILE"
echo ""
echo "操作命令:"
echo "  systemctl start   $APP_NAME    # 启动"
echo "  systemctl stop    $APP_NAME    # 停止"
echo "  systemctl restart $APP_NAME    # 重启"
echo "  systemctl status  $APP_NAME    # 查看状态"
echo "  systemctl enable  $APP_NAME    # 开机自启"
