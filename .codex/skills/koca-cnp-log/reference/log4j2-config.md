---
name: log4j2-config
description: Log4j2 日志框架配置规范。包含异步输出、日志脱敏、滚动策略、日志级别调整等完整配置示例。
---

## Log4j2 配置规范

### 依赖配置

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
</dependency>

<!-- 支持异步 -->
<dependency>
    <groupId>com.lmax</groupId>
    <artifactId>disruptor</artifactId>
</dependency>

<!-- 识别 SpringProfile 标签 -->
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-spring-boot</artifactId>
</dependency>

<!-- 支持日志脱敏 -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-support</artifactId>
</dependency>
```

### 完整配置示例

`log4j2-spring.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- status: log4j2 框架自身日志级别，monitorInterval: 热加载时间间隔(秒) -->
<Configuration status="WARN"
    packages="com.szkingdom.koca.support.log4j2,org.springframework.boot.logging.log4j2"
    monitorInterval="30">

    <Properties>
        <!-- 应用名称 -->
        <Property name="APP_NAME">${spring:spring.application.name:-app}</Property>
        <property name="ENCODING" value="UTF-8"/>
        <Property name="LOG_ROOT">logs</Property>
        <Property name="ERROR_FILE">${APP_NAME}-error</Property>
        <Property name="ALL_FILE">${APP_NAME}-all</Property>

        <Property name="MAX_FILE_SIZE">256 MB</Property>
        <Property name="MAX_HISTORY">15d</Property>

        <!-- 日志格式（链路信息注意与实际值相符） -->
        <Property name="PATTERN">
            [%d{yyyy-MM-dd HH:mm:ss.SSS}][%pid][%5level][%X{traceId},%X{spanId},%X{sessionId},%X{BEX_API}][%t][%logger{36}:%L]%msgs%n
        </Property>

        <!-- 日志脱敏关键字 -->
        <Property name="maskKey">ID_CODE,PHONE,NAME</Property>
    </Properties>

    <Appenders>
        <!-- 控制台输出（仅 ERROR 级别） -->
        <Console name="Console" target="SYSTEM_OUT">
            <ThresholdFilter level="ERROR" onMatch="ACCEPT" onMismatch="DENY"/>
            <PatternLayout pattern="${PATTERN}"/>
        </Console>

        <!-- 全量日志 -->
        <RollingFile name="AllFile" fileName="${LOG_ROOT}/${ALL_FILE}.log"
            filePattern="${LOG_ROOT}/%d{yyyy-MM-dd}/${ALL_FILE}.%d{yyyy-MM-dd_HH}.%i.log.gz">
            <Policies>
                <OnStartupTriggeringPolicy/>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <SizeBasedTriggeringPolicy size="${MAX_FILE_SIZE}"/>
            </Policies>
            <DefaultRolloverStrategy max="100">
                <Delete basePath="${LOG_ROOT}" maxDepth="2">
                    <IfFileName glob="*/${ALL_FILE}.*.log.gz"/>
                    <IfLastModified age="${MAX_HISTORY}"/>
                </Delete>
            </DefaultRolloverStrategy>
            <PatternLayout pattern="${PATTERN}" charset="${ENCODING}"/>
        </RollingFile>

        <!-- 错误日志 -->
        <RollingFile name="ErrorFile" fileName="${LOG_ROOT}/${ERROR_FILE}.log"
            filePattern="${LOG_ROOT}/%d{yyyy-MM-dd}/${ERROR_FILE}.%d{yyyy-MM-dd_HH}.%i.log.gz">
            <ThresholdFilter level="ERROR" onMatch="ACCEPT" onMismatch="DENY"/>
            <Policies>
                <OnStartupTriggeringPolicy/>
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <SizeBasedTriggeringPolicy size="${MAX_FILE_SIZE}"/>
            </Policies>
            <DefaultRolloverStrategy max="100">
                <Delete basePath="${LOG_ROOT}" maxDepth="2">
                    <IfFileName glob="*/${ERROR_FILE}.*.log.gz"/>
                    <IfLastModified age="${MAX_HISTORY}"/>
                </Delete>
            </DefaultRolloverStrategy>
            <PatternLayout pattern="${PATTERN}" charset="${ENCODING}"/>
        </RollingFile>
    </Appenders>

    <Loggers>
        <!-- 日志级别调整 -->
        <!-- BEX 请求日志 -->
        <AsyncLogger name="com.szkingdom.koca.bex.controller.ApiController" level="INFO"/>
        <!-- JdbcHelper SQL 日志 -->
        <AsyncLogger name="com.szkingdom.koca.jdbc.JdbcHelper" level="INFO"/>
        <AsyncLogger name="com.szkingdom.koca.jdbc.DbStream" level="INFO"/>
        <!-- MyBatis SQL 耗时拦截器（不打印行号性能更好） -->
        <AsyncLogger name="com.szkingdom.koca.support.mybatis.interceptor.SqlCostInterceptor" level="DEBUG"
            includeLocation="false" additivity="false">
            <AppenderRef ref="AllFile"/>
            <AppenderRef ref="ErrorFile"/>
        </AsyncLogger>
        <!-- MyBatis 原生 SQL 日志 -->
        <AsyncLogger name="com.szkingdom.koca.admin.demo.dao.DemoDao" level="DEBUG"/>
        <!-- 第三方组件日志级别 -->
        <AsyncLogger name="org.springframework" level="INFO"/>
        <AsyncLogger name="org.apache.zookeeper" level="INFO"/>
        <AsyncLogger name="org.apache.curator" level="INFO"/>
        <AsyncLogger name="com.alibaba.nacos.client" level="INFO"/>
        <AsyncLogger name="org.apache.kafka" level="INFO"/>
        <AsyncLogger name="org.apache.tomcat" level="INFO"/>
        <AsyncLogger name="org.quartz" level="INFO"/>
        <AsyncLogger name="org.flowable" level="INFO"/>
        <AsyncLogger name="org.camunda" level="INFO"/>

        <!-- 全员异步根日志器 -->
        <AsyncRoot level="INFO" includeLocation="true">
            <AppenderRef ref="AllFile"/>
            <AppenderRef ref="ErrorFile"/>
            <!-- 仅开发环境下控制台输出 -->
            <SpringProfile name="dev">
                <AppenderRef ref="Console"/>
            </SpringProfile>
        </AsyncRoot>
    </Loggers>
</Configuration>
```

### 异步日志配置说明

| 参数 | 说明 | 推荐值 |
|------|------|--------|
| includeLocation | 是否包含调用位置信息（行号等） | true（按需关闭提升性能） |
| additivity | 是否向上级传递日志 | 按需配置 |

### 日志级别参考

| Logger | 级别 | 说明 |
|--------|------|------|
| com.szkingdom.koca.bex.controller.ApiController | INFO | BEX 请求入参出参、执行耗时 |
| com.szkingdom.koca.jdbc.JdbcHelper | INFO | JDBC SQL 执行及耗时 |
| com.szkingdom.koca.support.mybatis.interceptor.SqlCostInterceptor | DEBUG | MyBatis SQL、入参及耗时 |
| org.springframework | INFO | Spring 框架日志 |
| org.apache.kafka | INFO | Kafka 日志（DEBUG 会刷心跳） |
| org.apache.zookeeper | INFO | ZK 日志（DEBUG 会刷心跳） |

### Log4j2 vs Logback 差异

| 特性 | Log4j2 | Logback |
|------|--------|---------|
| 异步实现 | disruptor 无锁队列 | ArrayBlockingQueue |
| 性能 | 更高 | 较高 |
| 配置文件 | log4j2-spring.xml | logback-spring.xml |
| 脱敏包路径 | packages 属性配置 | conversionRule 配置 |
| max-history | 保留天数/文件数 | 保留天数 |

### 配置特点

- **全员异步**：使用 `AsyncLogger` 和 `AsyncRoot` 实现异步日志
- **双文件输出**：全量日志和错误日志分离
- **滚动归档**：按小时归档，支持压缩，自动清理过期文件
- **日志脱敏**：通过 packages 属性引入 KOCA 脱敏组件
- **环境区分**：控制台仅开发环境输出

### 注意事项

- 使用 `AsyncLogger` 时，`includeLocation=false` 可提升性能但不打印行号
- 需要 `disruptor` 依赖支持异步日志
- 需要 `log4j-spring-boot` 依赖支持 `SpringProfile` 标签
