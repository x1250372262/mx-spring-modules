# mx-spring-captcha-sms

短信验证码模块，提供验证码生成、缓存、校验的完整流程。

## 功能

- **验证码生成**：随机数字验证码，可指定长度（默认 6 位）
- **双缓存后端**：本地 Caffeine 缓存和 Redis 缓存同时可用，按需选择
- **自动降级**：Redis 不可用时自动降级使用本地缓存
- **过期校验**：区分"验证码错误"和"验证码已过期"
- **灵活 Key**：支持自定义缓存 Key，默认使用 `mxCaptchaSms:{mobile}`

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-captcha-sms</artifactId>
    <version>1.0.0</version>
</dependency>
```

> 如使用 Redis 缓存后端，还需引入 `mx-spring-redis`。

## 配置

无需额外配置。模块自动注册 Caffeine 和 Redis 两个缓存适配器，在代码中按需选择。

## 使用示例

### 生成并缓存验证码

```java
@Autowired
private SmsCaptchaService smsCaptchaService;

// 生成 6 位验证码
String code = smsCaptchaService.createCode();

// 缓存到本地（5 分钟有效）
smsCaptchaService.cacheCode("13800138000", code, 5);

// 缓存到 Redis（10 分钟有效）
smsCaptchaService.cacheCode(CacheType.REDIS, null, "13800138000", code, 10);

// 自定义缓存 Key
smsCaptchaService.cacheCode(CacheType.LOCAL, "custom:key", "13800138000", code, 5);
```

### 校验验证码

```java
// 默认本地缓存校验
MxResult result = smsCaptchaService.checkCode("13800138000", inputCode);
if (result.isOk()) {
    // 验证通过
}

// Redis 缓存校验
MxResult result = smsCaptchaService.checkCode(CacheType.REDIS, null, "13800138000", inputCode);

// 自定义 Key 校验
MxResult result = smsCaptchaService.checkCode(CacheType.LOCAL, "custom:key", "13800138000", inputCode);
```

### 完整发送验证码流程示例

```java
@Autowired
private SmsCaptchaService smsCaptchaService;
@Autowired
private SmsService smsService;

public MxResult sendCaptcha(String mobile) {
    String code = smsCaptchaService.createCode();
    smsCaptchaService.cacheCode(CacheType.REDIS, null, mobile, code, 5);
    // 调用短信模块发送
    return smsService.send(mobile, "login", Map.of("code", code));
}

public MxResult verifyCaptcha(String mobile, String code) {
    return smsCaptchaService.checkCode(CacheType.REDIS, null, mobile, code);
}
```

## 包结构

```
com.mx.spring.captcha.sms
├── SmsBean.java                         # 验证码缓存对象
├── SmsCaptchaAutoConfiguration.java     # 自动配置
├── SmsCaptchaService.java               # 验证码服务
├── adapter/
│   ├── ICacheStorageAdapter.java        # 缓存适配器接口
│   ├── CaffeineCacheStorageAdapter.java # Caffeine 本地缓存
│   └── RedisCacheStorageAdapter.java    # Redis 缓存
├── code/                                # SmsCaptchaCode 错误码
└── enums/                               # CacheType 枚举（LOCAL / REDIS）
```
