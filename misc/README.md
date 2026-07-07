# misc — 完整配置文件

本目录存放 mx-spring-modules 项目的完整参考配置文件。

## 文件说明

| 文件                     | 说明                                 |
|------------------------|------------------------------------|
| `application-full.yml` | 覆盖所有模块的完整配置文件，包含详细注释说明每个配置项的含义和默认值 |

## 使用方式

1. 复制 `application-full.yml` 到你项目的 `src/main/resources/` 目录
2. 根据实际环境修改数据库连接、Redis 连接、云服务密钥等配置
3. 删除不需要的模块配置段落即可

各模块的配置前缀对照：

| 配置前缀                          | 对应模块                   | 说明                     |
|-------------------------------|------------------------|------------------------|
| `mx.config.*`                 | mx-spring-dev          | 核心配置（REST打印、请求日志、i18n） |
| `spring.datasource.dynamic.*` | mx-spring-jdbc         | 动态多数据源                 |
| `spring.data.redis.*`         | mx-spring-redis        | Redis 连接               |
| `mx.security.*`               | mx-spring-security     | 安全认证 + Sa-Token        |
| `mx.upload.*`                 | mx-spring-upload       | 文件上传                   |
| `mx.sms.*`                    | mx-spring-sms          | 短信发送                   |
| `mx.netty.*`                  | mx-spring-netty        | TCP/WebSocket          |
| `mx.mqtt.*`                   | mx-spring-mqtt         | MQTT 客户端               |
| `mx.modbus.*`                 | mx-spring-modbus       | Modbus TCP 从站          |
| `mx.plugin.*`                 | mx-spring-maven-plugin | 代码生成插件                 |
