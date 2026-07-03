# mx-spring-package

部署打包模块，提供 Maven Assembly 描述符和 Linux 部署脚本。

## 功能

- `assembly/everything.xml`：Maven Assembly 描述符，打包为 tar 归档
- `shell/start.sh`：启动脚本
- `shell/stop.sh`：停止脚本
- `shell/restart.sh`：重启脚本
- `shell/create-service.sh`：创建 systemd 系统服务

## 输出结构

```
tar 归档包/
├── {artifact}.jar
├── lib/              # 第三方依赖
├── conf/             # 配置文件
├── start.sh
├── stop.sh
├── restart.sh
└── create-service.sh
```

## 使用方式

将此模块作为 Maven 子模块引入，配置 `maven-assembly-plugin` 使用 `assembly/everything.xml`，执行 `mvn package` 即可生成部署包。

> 注意：shell 脚本中的应用名称需要根据实际项目修改。
