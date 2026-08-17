# mx-spring-captcha

验证码聚合模块，当前包含短信验证码子模块。

## 子模块

| 模块                                              | 说明                                   |
|-------------------------------------------------|--------------------------------------|
| [mx-spring-captcha-sms](mx-spring-captcha-sms/) | 短信验证码服务，支持 Caffeine 本地缓存和 Redis 两种后端 |

## 功能

- **SmsCaptchaService**：验证码生成、缓存、校验
- 双缓存后端：
    - **Caffeine**：本地缓存（始终可用）
    - **Redis**：分布式缓存（需要 RedisTemplate 时自动激活）
- 自动降级：Redis 不可用时自动使用本地缓存
- 过期区分：区分"验证码错误"和"验证码已过期"

## 依赖

```xml

<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-captcha-sms</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 使用示例

```java
@Autowired
private SmsCaptchaService captchaService;

// 生成 6 位验证码
String code = captchaService.createCode();

// 缓存验证码（5 分钟有效）
captchaService.cacheCode(CacheType.LOCAL, "13800138000", code, 5);

// Redis 缓存
captchaService.cacheCode(CacheType.REDIS, null, "13800138000", code, 10);

// 校验验证码
MxResult result = captchaService.checkCode(CacheType.LOCAL, null, "13800138000", inputCode);
if (result.isSuccess()) {
    // 验证通过
}
```

## 包结构

```
mx-spring-captcha/
└── mx-spring-captcha-sms/
    └── com.mx.spring.captcha.sms
        ├── adapter/       # Caffeine / Redis 缓存适配器
        ├── code/          # SmsCaptchaCode 错误码
        └── enums/         # CacheType
```
