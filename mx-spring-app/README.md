# mx-spring-app

骨架项目，包含两个子模块。

## 子模块

| 模块 | 端口 | 说明 |
|------|------|------|
| **admin** | 9090 | Spring Boot Admin 监控面板 |
| **demo** | 8080 | 业务演示项目，集成所有模块 |

## 启动

```bash
# Admin
cd admin && mvn spring-boot:run
# 访问 http://localhost:9090  账号 admin / admin123

# Demo
cd demo && mvn spring-boot:run
```

## Demo 打包

```bash
cd demo
mvn clean package
# 输出: target/mx-spring-demo-everything.tar.gz
```
