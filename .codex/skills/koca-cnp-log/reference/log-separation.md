---
name: log-separation
description: 日志隔离功能。使用 koca-logging 实现模块间日志独立配置，避免日志系统冲突。
---

## 日志隔离

`koca-logging` 实现 KOCA 功能模块与业务模块之间的日志隔离，各模块日志配置相互独立互不影响。

### 适用场景

1. 业务系统希望框架日志与业务日志分离
2. KOCA 模块需要特定格式的日志（如链路日志）
3. 不同模块使用不同日志组件时避免冲突

### 模块结构

- `koca-logging-core`：日志隔离核心功能
- `koca-logging-spring-boot-starter`：Spring Boot 自动配置

### 依赖配置

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-logging-starter</artifactId>
</dependency>
```

### 快速开始

#### 1. 创建日志空间配置目录

在 `resources` 目录下创建日志空间配置：

```text
META-INF
└── koca
    └── logging
        └── {space-name}        # 日志空间ID，一般为模块名称
            └── conf.properties
```

#### 2. 创建日志空间配置文件

`conf.properties` 配置示例：

```properties
# 是否开启日志隔离，默认 true
koca.logging.enabled=true

# 指定日志配置文件路径（可选）
koca.logging.conf-path=

# 日志级别，默认 INFO
koca.logging.level=INFO

# 日志系统选择（按优先级自动检测，可强制指定）
koca.logging.logback-enabled=true
koca.logging.log4j2-enabled=true
koca.logging.log4j-enabled=true
koca.logging.log4j-commons-enabled=true

# 日志输出格式
koca.logging.logback-pattern=%m%n
koca.logging.log4j2-pattern=%m%n

# 日志文件配置
koca.logging.file.encoding=UTF-8
koca.logging.file.path=
koca.logging.file.name=koca-bex.log

# 滚动策略
koca.logging.file.rolling-policy.file-name-pattern=koca-bex.log.%d{yyyy-MM-dd}.%i
koca.logging.file.rolling-policy.max-file-size=200MB
koca.logging.file.rolling-policy.max-history=7
koca.logging.file.rolling-policy.total-siz-cap=1GB

# 控制台输出
koca.logging.console.enabled=true
koca.logging.console.level=WARN
```

#### 3. 使用隔离日志器

在代码中使用 `MultiAppLoggerSpaceManager` 获取日志器：

```java
import org.slf4j.Logger;
import com.szkingdom.koca.logging.core.MultiAppLoggerSpaceManager;

@Aspect
public class TimeElapsedMonitorAop {

    // 第二个参数为日志空间ID，与配置目录名称对应
    private static final Logger LOGGER = MultiAppLoggerSpaceManager.getLoggerBySpace(
        TimeElapsedMonitorAop.class.getCanonicalName(),
        "koca-time-elapsed"
    );

    @Around("@annotation(org.springframework.web.bind.annotation.GetMapping)")
    public Object around(ProceedingJoinPoint point) {
        LOGGER.info("API call: {}", point.getSignature().toShortString());
        // ...
    }
}
```

### 业务系统配置

业务系统可在 `application.yml` 或 `bootstrap.yml` 中覆盖模块日志配置：

```yaml
koca:
  logging:
    spaces:
      # root 配置作用于所有 space
      root:
        enabled: true
        file:
          path: /var/logs/koca    # 所有模块日志输出到此目录
        console:
          enabled: false          # 禁用所有模块控制台输出

      # 单独配置某个模块
      koca-trace-log:
        file:
          path: /var/logs/koca-trace-log
          rolling-policy:
            max-history: 3

      koca-time-elapsed:
        console:
          enabled: true           # 仅此模块启用控制台输出
```

### 配置优先级

配置优先级从高到低：

1. **业务系统配置**（`application.yml`）
2. **模块配置**（`conf.properties`）
3. **默认配置**

### 配置项说明

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| koca.logging.enabled | 是否启用日志隔离 | true |
| koca.logging.level | 日志级别 | INFO |
| koca.logging.file.path | 日志文件路径 | ${user.home}/logs |
| koca.logging.file.name | 日志文件名称 | ${space-name}.log |
| koca.logging.file.rolling-policy.max-file-size | 单文件最大容量 | 200MB |
| koca.logging.file.rolling-policy.max-history | 保留天数/文件数 | 7 |
| koca.logging.console.enabled | 是否控制台输出 | true |
| koca.logging.console.level | 控制台日志级别 | WARN |

### 注意事项

- 日志初始化在 Spring Context 加载之前，配置需写在 `application.yml` 或 `bootstrap.yml`
- 目前只支持 `slf4j` 日志接口
- 即使模块与业务系统使用不同日志组件也不会冲突
