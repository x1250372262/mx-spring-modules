# mx-spring-task

基于 Quartz 的定时任务调度模块，支持 7 字段 cron（含年份）、动态任务注册、运行时管理。

## 功能

- Quartz 调度引擎（支持 7 字段 cron 含年份：`秒 分 时 日 月 周 年`）
- `@MxJob` 注解声明式任务，自动扫描注册
- 运行时动态注册/移除任务（一次性提醒场景）
- `JobContext` 执行上下文，传递业务 ID 和扩展参数
- 配置优先级链：YAML → DB（自定义 provider）→ `@MxJob` 注解
- REST 管理接口：启停、立即执行、修改 cron、任务列表
- 一次性任务（`oneShot`）执行后自动移除
- 无 cron 时也可注册，等待动态配置后启动

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-task</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  task:
    enabled: true               # 是否启用，默认 true

    # 任务级配置，优先级高于 @MxJob 注解
    jobs:
      demoTask:
        cron: "0 20 13 * * ?"   # cron 表达式（支持 7 字段含年份）
        auto-start: true         # 是否自动启动，默认 true
```

## 使用

### 1. 声明式任务（注解自动注册）

```java
@MxJob(name = "demoTask", cron = "*/10 * * * * ?", description = "测试任务")
public class DemoTask implements IMxJob {
    @Override
    public void execute(JobContext context) {
        // context.getJobName() → "demoTask"
        // context.getJobId()   → 动态任务时传入的业务 ID
        log.info("任务执行");
    }
}
```

### 2. 动态任务注册（一次性提醒场景）

```java
taskManager.register(
    "reminder_" + remind.getId(),         // 唯一任务名
    String.valueOf(remind.getId()),        // 业务 ID，执行时 context.getJobId() 获取
    TaskManager.toOneShotCron(date),       // 一次性 cron，含年份
    true,                                  // oneShot，执行完自动移除
    RemindTask.class                       // 任务实现类（Spring Bean）
);

// toOneShotCron: 2027-08-05 14:00 → "0 0 14 5 8 ? 2027"
```

### 3. 取消定时任务

```java
taskManager.remove("reminder_" + remind.getId());  // 停止调度 + 移除
```

## REST 管理接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/mx/task/list` | 任务列表 |
| GET | `/mx/task/detail/{name}` | 任务详情 |
| POST | `/mx/task/start?name=xxx` | 启动 |
| POST | `/mx/task/stop?name=xxx` | 停止 |
| POST | `/mx/task/execute?name=xxx` | 立即执行一次 |
| PUT | `/mx/task/update/cron?name=xxx&cron=...` | 修改 cron |
| POST | `/mx/task/remove?name=xxx` | 移除任务 |
| POST | `/mx/task/stop/all` | 停止全部 |
