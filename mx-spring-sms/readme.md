# mx-spring-sms

短信发送模块，支持多通道、多模板的短信发送。

## 功能

- **多通道支持**：腾讯云、阿里云、中国网建，支持同时配置多个通道
- **模板管理**：每个通道支持多个模板（如 login=1234567|register=7654321）
- **批量发送**：支持单发和群发
- **默认通道**：不指定通道时使用默认通道发送
- **自定义适配器**：实现 `ISmsAdapter` 接口即可扩展

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-sms</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

配置前缀为 `mx.sms`。

```yaml
mx:
  sms:
    enabled: true
    default-channel: default        # 不指定通道时的默认通道
    channels:
      # 腾讯云通道
      default:
        type: tx
        secret-id: your_secret_id
        secret-key: your_secret_key
        tx-app-id: "1400000000"
        tx-region: ap-guangzhou
        tx-sign-name: 你的签名
        tx-template-code: login=1234567|register=7654321

      # 阿里云通道
      ali:
        type: ali
        secret-id: your_access_key
        secret-key: your_access_secret
        ali-sign: 你的签名
        ali-template-code: login=SMS_12345678
        ali-endpoint: dysmsapi.aliyuncs.com

      # 中国网建通道
      smschinese:
        type: smschinese
        secret-id: your_uid
        secret-key: your_key
```

## 使用示例

### 使用默认通道发送

```java
@Autowired
private SmsService smsService;

// 发送给单个手机号
MxResult result = smsService.send("13800138000", templateParams);

// 批量发送
List<String> mobiles = Arrays.asList("13800138000", "13900139000");
MxResult result = smsService.send(mobiles, templateParams);
```

### 指定模板 Key 发送

```java
// 使用 login 模板发送验证码
MxResult result = smsService.send("13800138000", "login", Map.of("code", "123456"));
```

### 指定通道发送

```java
// 使用阿里云通道
MxResult result = smsService.sendByChannel("ali", "13800138000", templateParams);

// 指定通道 + 指定模板
MxResult result = smsService.sendByChannel("ali", "13800138000", "register", templateParams);
```

### 自定义短信适配器

实现 `ISmsAdapter` 接口，配置中使用全类名：`type: com.example.MySmsAdapter`

## 包结构

```
com.mx.spring.sms
├── SmsAutoConfiguration.java    # 自动配置
├── SmsConfig.java               # 配置属性
├── SmsService.java              # 短信服务
├── adapter/
│   ├── ISmsAdapter.java         # 适配器接口
│   └── impl/                    # AliSmsAdapter, TxSmsAdapter, ChineseSmsAdapter
└── code/                        # SmsCode 错误码
```
