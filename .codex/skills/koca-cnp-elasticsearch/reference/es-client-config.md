---
name: es-client-config
description: ES 客户端配置。配置 Elasticsearch 连接参数，包括节点列表、认证、超时等。
---

## ES 客户端配置

koca-elasticsearch 基于 Java Low Level REST Client，需要在 Spring Boot 项目中进行配置。

### Maven 依赖

```xml
<properties>
    <koca.version>3.0.0-RELEASE</koca.version>
</properties>

<dependencies>
    <!-- spring boot web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <version>2.5.7</version>
    </dependency>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.12.0</version>
    </dependency>

    <!-- koca elasticsearch -->
    <dependency>
        <groupId>com.szkingdom.koca.base</groupId>
        <artifactId>koca-elasticsearch</artifactId>
        <version>${koca.version}</version>
    </dependency>
    <dependency>
        <groupId>com.alibaba</groupId>
        <artifactId>fastjson</artifactId>
        <version>1.2.75</version>
    </dependency>
</dependencies>
```

### 配置文件 application.yml

```yaml
koca:
  es:
    client:
      cluster-nodes: 10.202.63.29:9200,10.202.63.30:9200  # ES节点列表，多个节点用逗号分隔
      mapper-locations: classpath*:/es/mapper/*.xml       # ES mapper文件路径，与mybatis类似
      auth-enable: true                                   # 是否开启ES认证，默认false
      username: elastic                                   # ES用户名，开启认证后有效
      password: 123456                                    # ES密码，开启认证后有效
      sniffer-enable: false                               # 是否开启ES节点嗅探，默认false
      sniffer-interval: 60000                             # 嗅探间隔(ms)，开启节点嗅探后有效
      default-headers:                                    # 默认header
        - key: key1
          value: value1
        - key: key2
          value: value2
      connect-timeout: 5000                               # 查询超时时间(ms)，默认5000
      socket-timeout: 60000                               # 连接超时时间(ms)，默认60000
      async-thread-count: 1                               # 异步线程数，默认1
```

### 配置参数说明

| 参数 | 说明 | 默认值 |
|------|------|--------|
| cluster-nodes | ES 节点列表 | - |
| mapper-locations | Mapper XML 文件路径 | - |
| auth-enable | 是否开启认证 | false |
| username | ES 用户名 | - |
| password | ES 密码 | - |
| sniffer-enable | 是否开启节点嗅探 | false |
| sniffer-interval | 嗅探间隔(ms) | - |
| connect-timeout | 查询超时时间(ms) | 5000 |
| socket-timeout | 连接超时时间(ms) | 60000 |
| async-thread-count | 异步线程数 | 1 |

### Mapper 扫描配置

```java
package com.szkingdom.es.demo.config;

import com.szkingdom.koca.elasticsearch.annotation.EsMapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@EsMapperScan(basePackages = {"com.szkingdom.es.demo.mapper"})
public class TestEsMapperConfig {
    // 使用 @EsMapperScan 指定 mapper 路径，与 mybatis 的 MapperScan 类似
}
```

### 启动类

```java
package com.szkingdom.es.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```
