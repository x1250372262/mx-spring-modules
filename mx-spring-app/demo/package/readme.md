# 打包部署

## 新项目使用只需改 3 处

| 文件 | 改什么 |
|------|--------|
| `pom.xml` | `<final.name>` 和 `<main.class>` |
| `shell/start.sh` | 第一行 `APP_NAME="xxx"` |
| `shell/stop.sh` | 第一行 `APP_NAME="xxx"` |
| `shell/restart.sh` | 无需改动 |
| `shell/create-service.sh` | `APP_NAME` 和 `APP_HOME` |
| `assembly/everything.xml` | 无需改动 |

## 打包

```bash
mvn clean package
# 输出: target/{final.name}-everything.tar.gz
```

## 部署

```bash
tar -xzf xxx-everything.tar.gz -C /usr/local/app/
cd /usr/local/app/{解压目录}
bin/start.sh     # 启动
bin/stop.sh      # 停止
bin/restart.sh   # 重启

# 注册为系统服务（需要 root）
sudo bin/create-service.sh
systemctl start xxx
systemctl enable xxx
```

## 输出结构

```
{app-name}/
├── {app-name}.jar
├── lib/              # 第三方依赖
├── conf/             # 配置文件（改这里用 restart 即可）
│   ├── application.yml
│   └── log4j2-spring.xml
├── logs/             # 运行日志
└── bin/
    ├── start.sh
    ├── stop.sh
    ├── restart.sh
    └── create-service.sh
```

## JVM 参数

默认 `-Xms256m -Xmx512m`，启动前设置环境变量覆盖：

```bash
export JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC"
bin/start.sh
```
