---
name: log-mask
description: 日志脱敏功能。支持 Logback 和 Log4j2 自动脱敏配置，以及 MaskUtils 手动脱敏。
---

## 日志脱敏

KOCA 提供针对 Logback 和 Log4j2 的日志关键信息脱敏功能。

### 依赖配置

```xml
<!-- koca-support -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-support</artifactId>
</dependency>

<!-- Logback -->
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
</dependency>
```

### Logback 脱敏配置

在 `logback-spring.xml` 中配置脱敏转换器：

```xml
<configuration>
    <!-- 注册脱敏转换器，conversionWord 值为日志消息占位符 -->
    <conversionRule conversionWord="m" converterClass="com.szkingdom.koca.support.logback.SensitiveDataConverter" />

    <!-- 配置脱敏关键字，多个以逗号分隔 -->
    <property scope="context" name="maskKey" value="idcard,realname,bankcard,PHONE,NAME,ID_CODE"/>

    <!-- 可选：自定义脱敏覆盖字符，默认使用五个*号 -->
    <!--<property scope="context" name="valueAfterMask" value="*****"/>-->

    ......
</configuration>
```

**配置说明：**

| 配置项 | 说明 |
|--------|------|
| conversionWord | 日志消息占位符，通常为 `m` |
| maskKey | 脱敏关键字，支持 `key=value` 或 `key:value` 形式的日志脱敏 |
| valueAfterMask | 脱敏覆盖字符，默认 `*****` |

### Log4j2 脱敏配置

在 `log4j2-spring.xml` 的 `packages` 属性中添加 KOCA 包路径：

```xml
<Configuration status="WARN"
    packages="com.szkingdom.koca.support.log4j2,org.springframework.boot.logging.log4j2"
    monitorInterval="30">

    <Properties>
        <!-- 日志脱敏关键字配置 -->
        <Property name="maskKey">ID_CODE,PHONE,NAME</Property>
    </Properties>
    ......
</Configuration>
```

### 脱敏效果示例

**脱敏前：**
```json
{"ID_CODE":"442023199901182332","PHONE":"13132342341","NAME":"张三","ACC_TYP":"2"}
```

**脱敏后：**
```json
{"ID_CODE":"442023******182332","PHONE":"131*****341","NAME":"*****","ACC_TYP":"2"}
```

### 代码中手动脱敏

使用 `MaskUtils` 工具类在代码中显式脱敏：

```java
import com.szkingdom.koca.support.logback.MaskUtils;

// 手动脱敏
log.info("当前投资者：{}，持有份额为：{}份",
    MaskUtils.mask("张三"),
    MaskUtils.mask("10000"));
// 输出：当前投资者：**，持有份额为：*****份

// 配置脱敏后自动处理
log.info("mobile:{},realname:{},bankcard={}",
    "13812341234", "张三", "410115845966236541");
// 输出：mobile:*****,realname:*****,bankcard=*****
```

**MaskUtils 常用方法：**

```java
import com.szkingdom.koca.support.logback.MaskUtils;

// 通用脱敏
String masked = MaskUtils.mask("敏感信息");

// 指定脱敏关键字
String masked = MaskUtils.mask("张三", "realname");
```

### 使用场景

| 场景 | 推荐方式 |
|------|----------|
| 日志输出中包含敏感字段 | 配置 SensitiveDataConverter 自动脱敏 |
| 业务拼接字符串需要脱敏 | 使用 MaskUtils.mask() 手动脱敏 |
| 敏感数据记录到数据库 | 使用 MaskUtils 预处理后再存储 |
