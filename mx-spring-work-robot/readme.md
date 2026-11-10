# mx-spring-work-robot

企业微信机器人消息推送模块。

## 功能

- 文本消息
- Markdown 消息（markdown / markdown_v2）
- 图片 / 图文 / 文件 / 语音 / 模板卡片（text_notice + news_notice）
- 文件上传（media_id）
- 支持 @ 成员
- **支持多机器人**：webhook 地址收敛到配置文件，按名称路由
- **本地参数校验**：遵循官方限制（text≤2048B、markdown≤4096B、news 1~8 条、图片≤2M、文件≤20M、语音≤2M/AMR、上传>5B）
- **发送限流**：内置滑动窗口，默认每个机器人 20 条/分钟
- **异常不抛出**：网络/超时异常不再返回 null，统一封装
- **返回标准 `MxResult`**：`WorkRobotSender` 各方法直接返回 `MxResult`（成功 `00000`，`mediaId` 放入 `data`，`type/created_at` 放入 `attrs`）；企业微信协议返回的非 0 `errcode` 原样透出为 `code`，本地校验/限流/未配置错误使用 `WorkRobotCode` 错误码。底层静态工具类 `WechatWorkRobot` 仍返回领域结果 `WechatWorkResult`，不受影响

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
    # 是否启用（默认 true）
    enabled: true
    # 默认机器人名称，调用不带名称时使用（默认 default）
    default-robot: default
    # 发送超时 ms（默认 5000），上传超时 ms（默认 30000），<=0 表示不超时
    send-timeout: 5000
    upload-timeout: 30000
    # 每个机器人每分钟最大发送条数（官方限制 20），<=0 表示不限制
    rate-limit-per-minute: 20
    # 机器人列表，可配置多个
    robots:
      default:
        webhook-url: https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx
      ops-alert:
        webhook-url: https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=yyy
```

## 使用

自动装配后会创建 `WorkRobotSender` Bean，直接注入即可（不带机器人名称 = 走默认机器人）：

```java
@Autowired
private WorkRobotSender sender;

// 默认机器人
sender.sendText("设备告警: 设备 #001 离线");
sender.sendMarkdown("## 告警\n> 设备离线\n时间: 2026-07-07");

// 指定机器人
sender.sendText("ops-alert", "CPU 使用率超过 90%");

// @所有人
sender.sendText(null, "服务已恢复", Collections.singletonList("@all"), null);

// 上传并发送文件
sender.uploadAndSendFile("ops-alert", new File("/tmp/report.pdf"));

// 返回值统一为 MxResult：判成功用 result.isSuccess()，上传的 mediaId 在 result.data()
MxResult result = sender.sendText("设备告警: 设备 #001 离线");
if (!result.isSuccess()) {
    // result.code() 可能是 00000 之外的 WorkRobotCode（本地错误）或企业微信原始 errcode（协议错误）
    log.warn("发送失败: {} - {}", result.code(), result.msg());
}
```

> 非 Spring 场景仍可直接使用静态工具类 `WechatWorkRobot`，每次传入 webhook 地址。
