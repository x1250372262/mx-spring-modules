# mx-spring-security

基于 Sa-Token 的 RBAC 安全认证模块。

## 功能

- Sa-Token 集成，支持注解鉴权
- 多租户支持
- 登录/登出、Token 管理
- 密码加密、默认密码检测
- 账号锁定保护
- 排除路径配置

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-security</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  security:
    project: my-project           # 项目标识
    enabled: true                 # 启用安全模块
    open-log: true                # 开启操作日志
    check-lock: false             # 账号锁定检测
    check-default-password: false # 默认密码检测
    cache-store: redis            # 缓存后端：redis / local
    exclude-path-patterns:        # 排除认证的路径
      - /public/**
    scan-login:
      qr-code-expire: 180         # 扫码登录过期时间（秒）
      cache-store: local
      open-clear-expire: false

sa-token:
  token-name: myToken
  timeout: 2592000               # Token 有效期（秒），默认 30 天
  is-concurrent: true            # 允许并发登录
  is-share: true                 # 共用 Token
```

## 注解

```java
@NoLogin    // 无需登录
@NoAuth     // 无需权限验证
@HasRole("admin")
@HasPermission("user:delete")
```
