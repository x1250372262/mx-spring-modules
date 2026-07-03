# mx-spring-work-robot

企业微信机器人消息推送模块，通过 Webhook 发送消息到企业微信群机器人。

## 功能

- **文本消息**：发送纯文本消息，支持 @所有人
- **图文消息**：发送图文消息，支持单条和多条
- **静态调用**：`WechatWorkRobot.send()` 静态方法直接调用，无需注入

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-work-robot</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

无需在 application.yml 中配置。在企业微信管理后台获取机器人 Webhook URL 后直接在代码中使用。

## 使用示例

### 发送文本消息

```java
// 发送普通文本
WechatWorkRobotMessage msg = WechatWorkRobotMessage.buildText("服务器告警：CPU 使用率超过 90%");
WechatWorkResult result = WechatWorkRobot.send(webhookUrl, msg);

// 发送文本并 @所有人
WechatWorkRobotMessage msg = WechatWorkRobotMessage.buildText("全体注意：今晚 22:00 系统维护", true);
WechatWorkResult result = WechatWorkRobot.send(webhookUrl, msg);
```

### 发送图文消息

```java
// 单条图文
WechatNewsItem item = new WechatNewsItem();
item.setTitle("系统发布通知");
item.setDescription("v2.0.0 版本已发布");
item.setUrl("https://example.com/changelog");
item.setPicurl("https://example.com/pic.png");

WechatWorkRobotMessage msg = WechatWorkRobotMessage.buildNewsMessage(item);
WechatWorkResult result = WechatWorkRobot.send(webhookUrl, msg);

// 多条图文
List<WechatNewsItem> items = Arrays.asList(item1, item2, item3);
WechatWorkRobotMessage msg = WechatWorkRobotMessage.buildNewsMessage(items);
WechatWorkRobot.send(webhookUrl, msg);
```

### 检查发送结果

```java
WechatWorkResult result = WechatWorkRobot.send(webhookUrl, msg);
if (result.isSuccess()) {
    log.info("消息发送成功");
} else {
    log.error("消息发送失败: {}", result.getErrmsg());
}
```

## 包结构

```
com.mx.spring.workrobot
├── WechatWorkRobot.java                  # 发送工具类
└── bean/
    ├── WechatWorkRobotMessage.java       # 消息体
    ├── WechatWorkResult.java             # 发送结果
    ├── WechatText.java                   # 文本消息
    ├── WechatNews.java                   # 图文消息容器
    └── WechatNewsItem.java               # 图文消息条目
```
