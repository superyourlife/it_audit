

## 如何使用Sentinel

普通Spring Boot工程

```XML
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
</dependency>
```

基于Zuul开发网关

```
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-alibaba-sentinel-gateway</artifactId>
</dependency>
```

### Sentinel Dashboard

### 获取Sentinel Dashboard（两种方式）

- 直接下载jar包：[https://github.com/alibaba/Sentinel/releases](https://github.com/alibaba/Sentinel/releases)
- 从Github上克隆：[https://github.com/alibaba/Sentinel/tree/master/sentinel-dashboard](https://github.com/alibaba/Sentinel/tree/master/sentinel-dashboard)

### 启动Sentinel Dashboard

```bash
java -Dserver.port=8080 -Dcsp.sentinel.dashboard.server=localhost:8080 -Dproject.name=sentinel-dashboard -jar sentinel-dashboard.jar
```

-Dserver.port=8080是Sentinel Dashboard开放的端口

### 服务连接Sentinel Dashboard

application.yml

```YAML
spring:
  cloud:
    sentinel:
      transport:
        port: 8719
        dashboard: localhost:8080
```

## 配置Spring Cloud Alibaba Sentinel

### 动态配置支持

```Properties
spring.cloud.sentinel.datasource.ds1.file.file=classpath: degraderule.json
spring.cloud.sentinel.datasource.ds1.file.rule-type=flow

#spring.cloud.sentinel.datasource.ds1.file.file=classpath: flowrule.json
#spring.cloud.sentinel.datasource.ds1.file.data-type=custom
#spring.cloud.sentinel.datasource.ds1.file.converter-class=JsonFlowRuleListConverter
#spring.cloud.sentinel.datasource.ds1.file.rule-type=flow

spring.cloud.sentinel.datasource.ds2.nacos.server-addr=localhost:8848
spring.cloud.sentinel.datasource.ds2.nacos.data-id=sentinel
spring.cloud.sentinel.datasource.ds2.nacos.group-id=DEFAULT_GROUP
spring.cloud.sentinel.datasource.ds2.nacos.data-type=json
spring.cloud.sentinel.datasource.ds2.nacos.rule-type=degrade

spring.cloud.sentinel.datasource.ds3.zk.path = /Sentinel-Demo/SYSTEM-CODE-DEMO-FLOW
spring.cloud.sentinel.datasource.ds3.zk.server-addr = localhost:2181
spring.cloud.sentinel.datasource.ds3.zk.rule-type=authority

spring.cloud.sentinel.datasource.ds4.apollo.namespace-name = application
spring.cloud.sentinel.datasource.ds4.apollo.flow-rules-key = sentinel
spring.cloud.sentinel.datasource.ds4.apollo.default-flow-rule-value = test
spring.cloud.sentinel.datasource.ds4.apollo.rule-type=param-flow
```

> d1、ds2、ds3、ds4是ReadableDataSource的名称，可以根据需要进行编码。file、zk、nacos、apollo、redis、consul指的是具体的数据源。下面的配置是这些数据源的特定配置。

每个数据源有3个常见的配置项：`data-type`，`converter-class`和`rule-type`。

`Spring Cloud Alibaba Sentinel`默认提供两个嵌入值：`json`和`xml`(如果未指定，默认为`json`)。如果您不希望使用嵌入的`json`或`xml`转换器，您还可以替换`custom`
以指示您将定义自己的转换器，然后配置转换器类。您需要为此配置指定类的完整路径。

规则类型是指数据源中的规则类型：

- gw-api-group
- gw-flow
- authority
- system
- param-flow
- degrade
- flow

### 其它配置

|配置项|描述|默认值|
|----|----|----|
|spring.application.name 或 project.name|||
|spring.cloud.sentinel.enabled|Sentinel自动配置是否生效|true|
|spring.cloud.sentinel.eager|是否提前触发Sentinel初始化|false|
|spring.cloud.sentinel.transport.port|应用程序与Sentinel dashboard交互的端口。将在应用程序中启动使用此端口的HTTP服务器|8719|
|spring.cloud.sentinel.transport.dashboard|Sentinel dashboard地址||
|spring.cloud.sentinel.transport.heartbeatIntervalMs|应用程序和Sentinel dashboard之间的心跳检测间隔|
|spring.cloud.sentinel.transport.client-ip|将注册到Sentinel服务器端的客户端IP||
|spring.cloud.sentinel.filter.order|Servlet过滤器的加载顺序。过滤器将在启动器中构造|Integer.MIN_VALUE|
|spring.cloud.sentinel.filter.url-patterns|数据类型是数组。引用Servlet过滤器ULR模式的集合|/*|
|spring.cloud.sentinel.filter.enabled|是否启用CommonFilter|true|
|spring.cloud.sentinel.metric.charset|metric文件字符集编码|UTF-8|
|spring.cloud.sentinel.metric.fileSingleSize|单个Sentinel metric文件大小||
|spring.cloud.sentinel.metric.fileTotalCount|最大Sentinel metric文件数量||
|spring.cloud.sentinel.log.dir|Sentinel log文件目录||
|spring.cloud.sentinel.log.switch-pid|Sentinel log文件名是否包含PID|false|
|spring.cloud.sentinel.servlet.blockPage|定制的重定向URL。当速率受限时，请求将被重定向到预定义的URL||
|spring.cloud.sentinel.flow.coldFactor|ColdFactor|3|
|spring.cloud.sentinel.zuul.order.pre|SentinelZuulPreFilter序号|10000|
|spring.cloud.sentinel.zuul.order.post|SentinelZuulPostFilter序号|1000|
|spring.cloud.sentinel.zuul.order.error|SentinelZuulErrorFilter序号|-1|
|spring.cloud.sentinel.scg.fallback.mode|Spring Cloud Gateway限流熔断后的响应模式（redirect或response）||
|spring.cloud.sentinel.scg.fallback.redirect|redirect模式时的URL||
|spring.cloud.sentinel.scg.fallback.response-body|response模式的响应报文||
|spring.cloud.sentinel.scg.fallback.response-status|response模式的响应码|429|
|spring.cloud.sentinel.scg.fallback.content-type|response模式的content-type|application/json|


