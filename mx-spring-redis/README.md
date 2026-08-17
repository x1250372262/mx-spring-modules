# mx-spring-redis

Redis 集成模块，提供 RedisTemplate 自动配置和 Redisson 分布式锁。

## 功能

- **RedisConfig**：自动配置 RedisTemplate（Jackson 序列化，支持多态类型）
- **RedissonLockUtil**：分布式锁工具类，支持普通锁、公平锁、读写锁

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

## 使用示例

```java
@Autowired
private RedissonLockUtil lockUtil;

// 普通锁
String result = lockUtil.executeWithLock("order:123", () -> processOrder());

// 公平锁
lockUtil.executeWithFairLock("task:queue", () -> processTask());

// 读写锁
lockUtil.executeWithReadLock("config:cache", () -> readConfig());
lockUtil.executeWithWriteLock("config:cache", () -> updateConfig());
```

## 包结构

```
com.mx.spring.redis
├── config/   # RedisConfig
└── util/     # RedissonLockUtil
```
