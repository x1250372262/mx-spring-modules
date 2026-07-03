# mx-spring-modules

## 项目简介

mx-spring-modules 是一套基于 Spring Boot 3.x / JDK 21 的企业级快速开发模块集合，提供了一系列可复用的功能模块，帮助开发团队快速构建 Spring Boot 应用。

### 核心特性

- **开箱即用**：模块化设计，按需引入，基于 Spring Boot AutoConfiguration 自动装配
- **安全可靠**：基于 Sa-Token 的 RBAC 权限认证体系，支持多租户
- **数据访问**：MyBatis-Plus 集成，支持动态多数据源（MySQL + ClickHouse）
- **缓存支持**：Redis + Redisson 分布式锁（普通锁、公平锁、读写锁）
- **文件上传**：支持本地、MinIO、七牛云、腾讯云 COS、阿里云 OSS 五种存储后端
- **短信服务**：支持腾讯云、阿里云、中国网建短信发送
- **网络通信**：Netty 模块支持 TCP Server/Client + WebSocket，内置心跳检测
- **IoT 协议**：MQTT 客户端（多实例）、Modbus TCP 从站
- **办公集成**：Excel 导入导出（EasyExcel + Jxls 模板）、企业微信机器人
- **验证码**：短信验证码服务，支持本地 Caffeine 缓存和 Redis 两种后端
- **代码生成**：Maven 插件自动生成 Entity 代码

---

## 环境要求

- **JDK**: 21+
- **Maven**: 3.6+
- **Spring Boot**: 3.2.12

---

## 模块列表

| 模块 | 说明 | 依赖 |
|------|------|------|
| mx-spring-dev | 核心基础模块，统一返回、异常处理、工具类 | - |
| mx-spring-jdbc | MyBatis-Plus 集成，动态多数据源 | mx-spring-dev |
| mx-spring-redis | Redis + Redisson 分布式锁 | mx-spring-dev |
| mx-spring-security | RBAC 安全认证，多租户 | mx-spring-dev, jdbc, redis |
| mx-spring-upload | 多后端文件上传 | mx-spring-dev |
| mx-spring-sms | 多通道短信发送 | mx-spring-dev |
| mx-spring-captcha | 短信验证码服务 | mx-spring-dev, redis |
| mx-spring-excel | Excel 导入导出 | mx-spring-dev |
| mx-spring-netty | TCP Server/Client + WebSocket | mx-spring-dev |
| mx-spring-mqtt | MQTT 客户端（多实例） | mx-spring-dev |
| mx-spring-modbus | Modbus TCP 从站 | mx-spring-dev |
| mx-spring-work-robot | 企业微信机器人消息推送 | mx-spring-dev |
| mx-spring-maven-plugin | 代码生成 Maven 插件 | - |
| mx-spring-package | 部署打包脚本 | - |

---

## 快速开始

### 1. 安装到本地 Maven 仓库

```bash
git clone <repository-url>
cd mx-spring-modules
mvn clean install -DskipTests
```

### 2. 引入依赖

```xml
<!-- 核心模块（必须） -->
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-dev</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 3. 包扫描

确保启动类扫描 `com.mx` 包：

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.yourpackage", "com.mx"})
public class YourApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }
}
```

---

## 配置说明

### 核心配置 (mx-spring-dev)

```yaml
mx:
  config:
    print-rest-url: true   # 启动时打印所有 REST 接口
    format-request: true   # 记录请求日志和耗时
```

### 条件加载说明

大部分模块使用 `@ConditionalOnProperty` / `@ConditionalOnBean` 条件注解，只有在配置了相应属性或依赖时才会加载。例如：
- `mx-spring-redis`：需要 `RedisConnectionFactory` Bean 存在
- `mx-spring-captcha`：Redis 后端仅在 `RedisTemplate` 存在时激活
- `mx-spring-security`：通过 `mx.security.enabled` 控制

---

## License

MIT License
