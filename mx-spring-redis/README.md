# mx-spring-redis

Redis 集成模块，提供统一操作入口 `RedisApi`、Redisson 分布式锁、Stream 消息队列、Pub/Sub 订阅发布。

## 功能一览

| 功能 | 核心类 | 说明 |
|------|--------|------|
| Redis 统一操作 | `RedisApi` | String / Hash / List / Set / ZSet 全覆盖 |
| Stream 消息队列 | `RedisStreamOps` | 发送、消费组、ACK、监听器 |
| Pub/Sub 订阅发布 | `RedisPubSubOps` | 手动控制启停，发布/订阅/取消订阅 |
| 分布式锁（编程式） | `RedissonLockUtil` | 普通锁、公平锁、读写锁 |
| 分布式锁（注解式） | `@MxLock` | 方法级注解，SpEL 动态 key |
| 自动配置 | `RedisConfig` | RedisTemplate Jackson 序列化 |

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-redis</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password:
      database: 0
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 200
          max-idle: 10
          min-idle: 0
```

---

## 一、RedisApi — 统一操作入口

所有值自动经过 JSON 序列化/反序列化，注入即可使用。涵盖 String、Hash、List、Set、ZSet 五大基础数据结构操作，方法命名与 Redis 命令对应，直接看方法名即可。

```java
@Autowired
private RedisApi redisApi;

// String
redisApi.set("user:1", user);
redisApi.set("user:1", user, Duration.ofMinutes(30));
User user = redisApi.get("user:1", User.class);
redisApi.setIfAbsent("lock:key", "1", Duration.ofSeconds(10));
redisApi.increment("count");

// Hash
redisApi.hSet("product:1", "name", "iPhone");
String name = redisApi.hGet("product:1", "name", String.class);

// List
redisApi.lRightPush("queue", "task1");
String task = redisApi.lLeftPop("queue", String.class);
String result = redisApi.lRightPop("queue", Duration.ofSeconds(5), String.class); // 阻塞弹出

// Set
redisApi.sAdd("tags:1", "java", "redis");
Set<String> tags = redisApi.sMembers("tags:1", String.class);

// ZSet
redisApi.zAdd("rank:score", "player1", 100.0);
redisApi.zRevRange("rank:score", 0, 9);
```

---

## 二、Stream 消息队列

```java
// 发送消息
RecordId id = redisApi.sendStream("order:stream", Map.of("type", "create", "orderId", "123"));

// 创建消费组（幂等）
redisApi.streamCreateGroup("order:stream", "order-group");

// 注册监听器（push 模式）
redisApi.addStreamListener("order:stream", "order-group", "consumer-1",
    (record) -> {
        log.info("收到消息: {}", record.getValue());
        redisApi.streamAck("order:stream", "order-group", record.getId());
    }
);

// 管理
redisApi.streamLen("order:stream");
redisApi.streamTrim("order:stream", 1000);
```

---

## 三、Pub/Sub 订阅发布

> **注意**：listener container 不会自动启动，需要手动调用 `startPubSub()`。
> 发布消息不需要启动 container，只有订阅才需要。

```java
// 1. 启动
redisApi.startPubSub();

// 2. 发布
redisApi.publish("chat.room", "hello world");
redisApi.publishJson("order.create", orderData);

// 3. 订阅
RedisMessageHandler handler = (channel, body) -> {
    log.info("频道: {}, 消息: {}", channel, body);
};
redisApi.subscribe("order.create", handler);
redisApi.subscribe(List.of("order.create", "order.update"), handler);

// 4. 取消订阅
redisApi.unsubscribe("order.create", handler);
redisApi.unsubscribeAll(handler);

// 5. 停止
redisApi.stopPubSub();
```

---

## 四、分布式锁

### 编程式 — RedissonLockUtil

```java
@Autowired
private RedissonLockUtil lockUtil;

// 普通锁（默认等待 3 秒，看门狗自动续期）
String result = lockUtil.executeWithLock("order:123", () -> processOrder());

// 指定等待时间和过期时间
lockUtil.executeWithLock("order:123", 5, 30, () -> processOrder());

// 尝试获取锁，失败返回 null（不抛异常）
String result = lockUtil.tryExecuteWithLock("order:123", () -> processOrder());

// 公平锁
lockUtil.executeWithFairLock("task:queue", () -> processTask());

// 读写锁
lockUtil.executeWithReadLock("config:cache", () -> readConfig());
lockUtil.executeWithWriteLock("config:cache", () -> updateConfig());
```

### 注解式 — @MxLock

```java
@MxLock(prefix = "order:", key = "#orderId", waitTime = 5, leaseTime = 30, message = "订单处理中")
public void processOrder(String orderId) {
    // 方法执行期间持有锁
}

// SpEL 支持嵌套属性
@MxLock(prefix = "user:", key = "#user.id", waitTime = 3)
public void updateUser(User user) {
    // ...
}
```

| 参数 | 默认值 | 说明 |
|------|--------|------|
| `prefix` | `""` | key 前缀 |
| `key` | 必填 | SpEL 表达式，支持 `#参数名` |
| `waitTime` | `3` | 等待获取锁的时间 |
| `leaseTime` | `-1` | 锁过期时间，≤0 使用看门狗自动续期 |
| `timeUnit` | `SECONDS` | 时间单位 |
| `message` | `"系统繁忙，请稍后重试"` | 获取锁失败时的异常提示 |

---

## 包结构

```
com.mx.spring.redis
├── RedisApi.java                  # 统一操作入口
├── annotation/
│   ├── MxLock.java                # 分布式锁注解
│   └── MxLockAspect.java          # 注解切面
├── config/
│   └── RedisConfig.java           # RedisTemplate 自动配置
├── enums/
│   └── LockType.java              # 锁类型枚举
├── exception/
│   └── RedisLockException.java    # 锁异常
├── pubsub/
│   ├── RedisMessageHandler.java   # Pub/Sub 回调接口（函数式）
│   └── RedisPubSubOps.java        # Pub/Sub 操作封装
├── stream/
│   └── RedisStreamOps.java        # Stream 操作封装
└── util/
    └── RedissonLockUtil.java      # 分布式锁工具类
```
