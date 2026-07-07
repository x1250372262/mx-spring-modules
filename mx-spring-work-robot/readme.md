# mx-spring-work-robot

企业微信机器人消息推送模块。

## 功能

- 文本消息
- Markdown 消息
- 支持 @ 成员

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-work-robot</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  work-robot:
    webhook-url: https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx
```

## 使用

```java
@Autowired
private WorkRobotSender sender;

sender.sendText("设备告警: 设备 #001 离线");
sender.sendMarkdown("## 告警\n> 设备离线\n时间: 2026-07-07");
```
