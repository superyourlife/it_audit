---
name: logback-config
description: Logback 日志框架配置规范。包含异步输出、日志脱敏、滚动策略、日志级别调整等完整配置示例。
---

## Logback 配置规范

### 依赖配置

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-logging</artifactId>
</dependency>

<!-- 如使用条件判断需添加 janino 依赖 -->
<dependency>
    <groupId>org.codehaus.janino</groupId>
    <artifactId>janino</artifactId>
</dependency>

<!-- 日志脱敏依赖 -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-support</artifactId>
</dependency>
```

### 完整配置示例

`logback-spring.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration scan="false" debug="false">
    <include resource="org/springframework/boot/logging/logback/defaults.xml"/>

    <!-- 应用名称 -->
    <springProperty scope="context" name="APP_NAME" source="spring.application.name" defaultValue="app"/>
    <property name="ENCODING" value="UTF-8"/>
    <property name="LOG_ROOT" value="logs"/>
    <property name="ALL_FILE" value="${APP_NAME}-all"/>
    <property name="ERROR_FILE" value="${APP_NAME}-error"/>
    <property name="MAX_FILE_SIZE" value="256MB"/>
    <!-- 保留15天的日志，24h为一天，按小时归档 24*15 = 360 -->
    <property name="MAX_HISTORY" value="360"/>

    <!-- 日志格式（链路信息需与实际代码对应） -->
    <property name="PATTERN"
        value="[%d{yyyy-MM-dd HH:mm:ss.SSS}][${PID}][%5level][%X{traceId},%X{spanId},%X{sessionId},%X{BEX_API}][%t][%36.36class{36}:%L]%msg%n"/>

    <!-- 异步输出开关，默认开启 -->
    <property name="ASYNC_ENABLED" value="true"/>

    <!-- 日志脱敏配置 -->
    <conversionRule conversionWord="m" converterClass="com.szkingdom.koca.support.logback.SensitiveDataConverter"/>
    <property scope="context" name="maskKey" value="ID_CODE,PHONE,NAME"/>

    <!-- 控制台输出（仅ERROR级别） -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>ERROR</level>
        </filter>
        <encoder>
            <pattern>${PATTERN}</pattern>
            <charset>${ENCODING}</charset>
        </encoder>
    </appender>

    <!-- 错误日志 -->
    <appender name="ERROR_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_ROOT}/${ERROR_FILE}.log</file>
        <filter class="ch.qos.logback.classic.filter.LevelFilter">
            <level>ERROR</level>
            <onMatch>ACCEPT</onMatch>
            <onMismatch>DENY</onMismatch>
        </filter>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_ROOT}/%d{yyyy-MM-dd,aux}/${ERROR_FILE}.%d{yyyy-MM-dd_HH}.%i.log.gz</fileNamePattern>
            <maxHistory>${MAX_HISTORY}</maxHistory>
            <maxFileSize>${MAX_FILE_SIZE}</maxFileSize>
        </rollingPolicy>
        <encoder>
            <pattern>${PATTERN}</pattern>
            <charset>${ENCODING}</charset>
        </encoder>
    </appender>

    <!-- 异步错误日志 -->
    <appender name="ASYNC_ERROR" class="ch.qos.logback.classic.AsyncAppender">
        <filter class="ch.qos.logback.classic.filter.LevelFilter">
            <level>ERROR</level>
            <onMatch>ACCEPT</onMatch>
            <onMismatch>DENY</onMismatch>
        </filter>
        <discardingThreshold>0</discardingThreshold>
        <queueSize>2048</queueSize>
        <neverBlock>false</neverBlock>
        <includeCallerData>true</includeCallerData>
        <appender-ref ref="ERROR_FILE"/>
    </appender>

    <!-- 全量日志 -->
    <appender name="ALL_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_ROOT}/${ALL_FILE}.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_ROOT}/%d{yyyy-MM-dd,aux}/${ALL_FILE}.%d{yyyy-MM-dd_HH}.%i.log.gz</fileNamePattern>
            <maxHistory>${MAX_HISTORY}</maxHistory>
            <maxFileSize>${MAX_FILE_SIZE}</maxFileSize>
        </rollingPolicy>
        <encoder>
            <pattern>${PATTERN}</pattern>
            <charset>${ENCODING}</charset>
        </encoder>
    </appender>

    <!-- 异步全量日志 -->
    <appender name="ASYNC_ALL" class="ch.qos.logback.classic.AsyncAppender">
        <discardingThreshold>0</discardingThreshold>
        <queueSize>8192</queueSize>
        <neverBlock>false</neverBlock>
        <includeCallerData>true</includeCallerData>
        <appender-ref ref="ALL_FILE"/>
    </appender>

    <!-- 日志级别调整 -->
    <!-- BEX 请求日志 -->
    <logger name="com.szkingdom.koca.bex.controller.ApiController" level="INFO"/>
    <!-- JdbcHelper SQL 日志 -->
    <logger name="com.szkingdom.koca.jdbc.JdbcHelper" level="INFO"/>
    <logger name="com.szkingdom.koca.jdbc.DbStream" level="INFO"/>
    <!-- MyBatis SQL 耗时拦截器 -->
    <logger name="com.szkingdom.koca.support.mybatis.interceptor.SqlCostInterceptor" level="DEBUG"/>
    <!-- MyBatis 原生 SQL 日志 -->
    <logger name="com.szkingdom.koca.admin.demo.dao.DemoDao" level="DEBUG"/>
    <!-- 第三方组件日志级别 -->
    <logger name="org.springframework" level="INFO"/>
    <logger name="org.apache.zookeeper" level="INFO"/>
    <logger name="org.apache.curator" level="INFO"/>
    <logger name="com.alibaba.nacos.client" level="INFO"/>
    <logger name="org.apache.kafka" level="INFO"/>
    <logger name="org.apache.tomcat" level="INFO"/>
    <logger name="org.quartz" level="INFO"/>
    <logger name="org.flowable" level="INFO"/>
    <logger name="org.camunda" level="INFO"/>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <if condition='property("ASYNC_ENABLED").equals("true")'>
            <then>
                <appender-ref ref="ASYNC_ERROR"/>
                <appender-ref ref="ASYNC_ALL"/>
            </then>
            <else>
                <appender-ref ref="ERROR_FILE"/>
                <appender-ref ref="ALL_FILE"/>
            </else>
        </if>
    </root>
</configuration>
```

### 异步 Appender 参数说明

| 参数 | 说明 | 推荐值 |
|------|------|--------|
| discardingThreshold | 队列剩余容量阈值，0 表示不丢弃 | 0 |
| queueSize | 阻塞队列大小 | ERROR: 2048, ALL: 8192 |
| neverBlock | 队列满时是否阻塞 | false |
| includeCallerData | 是否包含调用者信息（行号等） | true |

### 日志级别参考

| Logger | 级别 | 说明 |
|--------|------|------|
| com.szkingdom.koca.bex.controller.ApiController | INFO | BEX 请求入参出参、执行耗时 |
| com.szkingdom.koca.jdbc.JdbcHelper | INFO | JDBC SQL 执行及耗时 |
| com.szkingdom.koca.support.mybatis.interceptor.SqlCostInterceptor | DEBUG | MyBatis SQL、入参及耗时 |
| org.springframework | INFO | Spring 框架日志 |
| org.apache.kafka | INFO | Kafka 日志（DEBUG 会刷心跳） |
| org.apache.zookeeper | INFO | ZK 日志（DEBUG 会刷心跳） |

### 配置特点

- **双文件输出**：全量日志和错误日志分离
- **异步输出**：默认开启异步，可通过 `ASYNC_ENABLED` 切换同步
- **滚动归档**：按小时归档，支持压缩，保留 15 天
- **日志脱敏**：自动脱敏敏感字段
