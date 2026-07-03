# mx-spring-security

安全认证模块，基于 Sa-Token 的 RBAC 权限管理体系，支持多租户、扫码登录。

## 功能

- **RBAC 权限模型**：用户 → 角色 → 权限，完整的菜单/角色/用户/权限 CRUD
- **Sa-Token 集成**：登录认证、Token 管理、权限校验、多账号并发登录
- **操作日志**：基于 `@OperationLog` 注解的 AOP 操作日志记录
- **扫码登录**：二维码生成、扫码确认、过期自动清理，支持本地/Redis 缓存
- **缓存后端**：支持本地 Caffeine 和 Redis 两种缓存存储，条件注解自动选择
- **账户安全**：登录错误锁定、挂机锁定检查、默认密码修改提醒
- **权限注解**：`@NoLogin` 豁免登录、`@NoPermission` 豁免权限校验

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-security</artifactId>
    <version>1.0.0</version>
</dependency>
```

此模块依赖 mx-spring-dev、mx-spring-jdbc、mx-spring-redis、mx-spring-upload。

## 配置

```yaml
mx:
  security:
    project: my-project           # 项目名称，默认 default
    client: web                   # 客户端名称，默认 default
    device: pc                    # 设备类型，默认 pc
    error-count: 5                # 验证错误 N 次后锁定账户，0=不锁定
    open-log: true                # 是否开启操作日志记录
    check-lock: false             # 是否检查挂机锁定
    check-default-password: false # 是否检查需修改默认密码
    exclude-path-patterns: /public/**|/health   # 登录拦截排除路径，| 分割
    cache-store: redis            # 缓存类型 default/redis，默认 default
    scan-login:
      qr-code-expire: 180         # 二维码有效期（秒），默认 180
      cache-store: redis          # 扫码登录缓存类型
      open-clear-expire: true     # 是否每天 0 点清理过期二维码

sa-token:
  token-name: satoken
  timeout: 2592000                # token 有效期（秒），默认 30 天，-1 永不过期
  active-timeout: -1              # 最低活跃频率（秒），-1 不限制
  is-concurrent: true             # 是否允许多地同时登录
  is-share: true                  # 是否共用 token
  token-style: uuid
  is-log: false
```

## 使用示例

### 登录拦截豁免

```java
@NoLogin
@GetMapping("/public/info")
public MxResult publicInfo() {
    return MxResult.ok();
}
```

### 权限校验豁免

```java
@NoPermission
@GetMapping("/user/profile")
public MxResult profile() {
    return MxResult.ok();
}
```

### 操作日志记录

```java
@OperationLog(value = "删除用户", type = OperationType.DELETE)
@DeleteMapping("/user/{id}")
public MxResult deleteUser(@PathVariable String id) {
    userService.removeById(id);
    return MxResult.ok();
}
```

### 获取当前登录用户

```java
@Autowired
private SaUtil saUtil;

LoginUser loginUser = saUtil.getLoginUser();
```

### 扫码登录流程

```
1. POST /mx/security/scan/login/generate/qrcode  → 生成二维码（返回 loginKey）
2. POST /mx/security/scan/login/check/qrcode      → 前端轮询检查二维码状态
3. POST /mx/security/scan/login/scan              → 移动端扫码（需已登录）
4. POST /mx/security/scan/login/                  → 移动端确认登录
5. POST /mx/security/scan/login/cancel/login      → 取消登录
```

## 数据库表

| 表名 | 说明 |
|------|------|
| security_user | 用户表 |
| security_role | 角色表 |
| security_menu | 菜单表 |
| security_permission | 权限表 |
| security_user_role | 用户-角色关联表 |
| security_role_permission | 角色-权限关联表 |
| security_operation_log | 操作日志表 |

## 扩展点

- **ILoginHandler**：自定义登录逻辑（loginBefore/Success/Fail/Complete）
- **IUserHandler**：自定义用户操作
- **IResourceHandler**：自定义资源处理器

## 包结构

```
com.mx.spring.security
├── SaUtil.java                  # Sa-Token 工具类
├── adapter/                     # 缓存存储适配器（本地/Redis）
├── base/
│   ├── annotation/              # @NoLogin, @NoPermission, @OperationLog
│   ├── bean/                    # LoginUser, Permission, ScanQrcode 等
│   ├── code/                    # SecurityCode 错误码
│   ├── config/                  # 自动配置、权限配置
│   ├── constant/                # 权限常量
│   ├── dto/                     # 数据传输对象
│   ├── enums/                   # 枚举
│   ├── exception/               # 安全异常类
│   ├── model/                   # 实体类（8张表）
│   └── vo/                      # 视图对象
├── event/                       # 操作日志事件
├── handler/                     # 登录/资源/用户处理器接口
├── interceptor/                 # 安全拦截器
├── satoken/                     # Sa-Token DAO/Stp 实现
├── sql/                         # SQL 构建工具
├── task/                        # 定时任务
└── web/
    ├── controller/              # REST 控制器（8个）
    ├── mapper/                  # MyBatis-Plus Mapper
    └── service/                 # Service 层
```
