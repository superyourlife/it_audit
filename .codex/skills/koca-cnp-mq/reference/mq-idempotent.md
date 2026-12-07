---
name: mq-idempotent
description: KOCA 消息队列消费幂等配置，涵盖幂等开关、策略选择、自定义实现、数据清理。
---

## 消费幂等

### 幂等功能说明

消费幂等用于防止消息重复消费，支持三种策略：
- **memory**：内存实现（默认）
- **database**：数据库实现
- **custom**：自定义实现

### 开启幂等功能

```yaml
koca:
  mq:
    distinct:
      enabled: true # 幂等开关
      distinct-strategy: database # 幂等策略
```

### 幂等策略说明

| 策略 | 说明 | 适用场景 |
|------|------|----------|
| memory | 内存实现 | 单机环境，重启后幂等记录丢失 |
| database | 数据库实现 | 分布式环境，需要持久化幂等记录 |
| custom | 自定义实现 | 特殊需求，如使用Redis等 |

### 数据库策略配置

使用数据库策略时，需要引入依赖：

```xml
<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-mq-client</artifactId>
</dependency>
```

并确保数据库中有 `koca_message_distinct` 表。

### 幂等全量配置

```yaml
koca:
  mq:
    distinct:
      enabled: true # 幂等开关，默认关闭
      distinct-strategy: memory # 幂等策略：memory/database/custom
      clean-enabled: false # 幂等数据定时清理开关（数据库策略下生效）
      store-time: 7 # 幂等数据保留时间，默认7天
      clean-time: 0 0 8 ? * * # 清理任务触发时间，cron表达式
```

### 自定义幂等策略

配置文件中设置策略为 `custom`：

```yaml
koca:
  mq:
    distinct:
      distinct-strategy: custom
```

实现 `DistinctOperation` 接口：

```java
import com.szkingdom.koca.mq.distinct.DistinctOperation;
import org.springframework.stereotype.Component;

@Component
public class CustomDistinctOperation implements DistinctOperation {

    @Override
    public boolean validateExist(String distinctId) {
        // 验证消息是否已存在
        // 返回 true 表示已存在（重复消息）
        // 返回 false 表示不存在（新消息）
        return false;
    }

    @Override
    public void delete(String distinctId) {
        // 删除幂等记录
    }
}
```

接口定义：

```java
import com.szkingdom.koca.mq.distinct.DistinctOperation;

public interface DistinctOperation {
    /**
     * 验证消息是否存在
     * @param distinctId 消息幂等ID
     * @return true-已存在（重复），false-不存在（新消息）
     */
    boolean validateExist(String distinctId);

    /**
     * 删除幂等记录
     * @param distinctId 消息幂等ID
     */
    void delete(String distinctId);
}
```

### 幂等ID生成规则

幂等ID（distinctId）的生成逻辑：

- **未指定 group 时**：`消费者的beanName + IP地址:端口号 + "-" + 消息追踪ID`
- **指定 group 时**：`指定group名称 + "-" + 消息追踪ID`

group 可通过以下方式指定：
- 全局配置：`koca.mq.group`
- 注解配置：`@MqListener(group = "groupName")`

### 完整配置示例

```yaml
koca:
  mq:
    enabled: true
    group: "order-service"
    avoid-lost:
      enabled: true
    retry:
      enabled: true
      retry-max-attempts: 3
    distinct:
      enabled: true
      distinct-strategy: database
      clean-enabled: true
      store-time: 7
      clean-time: 0 0 8 ? * *
```
