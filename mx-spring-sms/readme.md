# mx-spring-sms

多通道短信发送模块。

## 功能

- 腾讯云短信
- 阿里云短信
- 中国网建短信
- 多通道切换

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-sms</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  sms:
    default-channel: default      # 默认通道
    channels:
      default:
        type: tencent             # tencent / aliyun / chinanet
        secret-id: xxx
        secret-key: xxx
        tx-app-id: xxx
        tx-sign-name: 签名
        tx-template-code: xxx
        ali-sign: 签名
        ali-endpoint: dysmsapi.aliyuncs.com
        ali-template-code: SMS_xxx
```
