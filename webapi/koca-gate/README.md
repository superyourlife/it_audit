# KOCA Cloud Gateway Boot App

该项目提供了一个建立在 KOCA 和 Spring 生态系统之上的 API 网关应用，包括：KOCA 2、Spring 5、Spring Boot 2和project Reactor。
KOCA Cloud Gateway 旨在提供一种简单而有效的方式来路由到 API，并为它们提供横切关注点，如：安全性、监控、指标和弹性。

## 特性

* Java 8
* KOCA 2
* Spring Framework 5
* Spring Boot 2
* 动态路由
* 路由匹配内置在Spring Handler Mapping中
* 路由匹配的HTTP请求（Path、Method、Header、Host等）
* 过滤匹配的路由
* 过滤器可以修改下游的HTTP请求和HTTP响应（增加/删除Headers、增加/删除Parameters、重写Path、设置Path、熔断限流等）
* API或配置驱动
* 路由支持Spring Cloud `DiscoveryClient`（服务发现）

## 构建

### 基础编译和测试

要构建源代码，需要安装JDK 1.8。

KOCA Cloud Gateway 使用 Maven 来进行大多数与构建相关的活动，开发者能够通过克隆项目并输入下面的命令来快速起步：

```bash
$ ./mvnw clean package
```
> 注意：也可以自己安装Maven（>=3.3.3）并运行`mvn`命令代替`./mvnw`命令。

> 注意：请注意，可能需要增加内存量，可以通过设置“MAVEN_OPTS”环境变量，如“-Xmx512m -XX:MaxPermSize=128m”。

### 文档

参考《KOCA Cloud Gateway.md》

### 使用代码

如果您没有首选IDE，建议使用 [Spring Tools Suite](https://www.springsource.com/developer/sts) 或 [Eclipse](https://eclipse.org)。其他IDE和工具只要使用Maven 3.3.3或更高的版本，也应该可以正常工作。

#### 使用m2eclipse导入eclipse

建议使用带有 [m2eclipse](https://eclipse.org/m2e/) 插件的eclipse。如果还没有安装m2eclipse，可以从“eclipse marketplace”中获取。

#### Importing into eclipse without m2eclipse

如果不喜欢使用m2eclipse，可以使用下面的命令:

```bash
$ ./mvnw eclipse:eclipse
```

可以通过从`file`菜单选择`import existing projects`导入生成的eclipse项目。

## 贡献代码

如果你想要贡献代码，请不要犹豫，但是遵循下面的指导方针。

### 行为准则

这个项目遵循贡献者契约 [CODE_OF_CONDUCT](./CODE_OF_CONDUCT.md)。通过参与，你将被期望维护这一准则。

### 代码约定

* 使用Spring Framework代码格式约定。如果您使用Eclipse，可以导入格式化程序设置“eclipse-code-formatter.xml”文件。如果使用IntelliJ，可以使用 [Eclipse Code Formatter Plugin](https://plugins.jetbrains.com/plugin/6546) 导入相同的文件。
* 确保所有新的`.java`文件都有一个简单的Javadoc类注释，至少包含一个`@author`标签可以识别出你，最好至少有一段关于这个类是做什么的描述。
* 添加你自己为`@author`到你修改的`.java`的文件（要有实际有影响的改动）。
* 添加一些Javadocs。
* 一些单元测试。
* 当写提交信息时，请遵循 [这些约定](https://tbaggery.com/2008/04/19/a-note-about-git-commit-messages.html) ， 如果你正在修复一个现有的问题，请在提交的最后添加`Fixes gh-XXXX`消息（其中XXXX是问题号）。

----

## Change Log

### 2.7.0

- 增加多种自定义过滤器工厂，它们都支持由 Spring Bean 返回需要处理的数据（请求和响应头、Query 参数、Path、响应码等）
- 增加使用 Bean 逻辑判断实现 IP 黑白名单的功能
- 优化了 API Doc 聚合功能，支持配置网关 API Doc 的 `info` 信息，支持通过实现`SwaggerCustomizer`并注册为 Bean 来自定义 docket 属性，例如，设置`ignoredParameterTypes`
- 升级 Springfox 为 3.0.0，使用 OAS 3 构建网关 API Doc，同时支持服务的 Swagger 2.0
- 支持选择基于契约的 API Doc 聚合和基于远程 `/swagger-resources` API 的聚合，通过`koca.cloud.gateway.api-doc.aggregation-mode=FROM_API`设置。
- 删除了通过 Controller 定义的 API `/swagger-resources`
- 删除了 `GatewaySwaggerPostFilter` Bean 声明（处理`/v2/api-docs`返回值的`basePath`，增加网关的前缀和服务名），通过在网关配置`server.forward-headers-strategy=FRAMEWORK`属性实现该功能
- 删除了使用`AddRequestHeaderFilter`实现认证信息接力，通过在 Boot App 中增加 `KocaTrustedprincipalRelayGatewayFilterFactory` 实现
- 限流策略增加根据请求 Header 限流
- 增加`AuthorizeExchangeSpecUtils`工具类及相关属性绑定转换类，用于将Spring Security访问权限配置中外部配置中
- 工程中增加 Maven Wrapper，简化构建运行对环境的配置的要求
- 清理无用的文件，如果 Groovy 脚本

**升级**

pom.xml

```xml
    ...
    <properties>
        <springfox.version>3.0.0</springfox.version>
    </properties>
    ...
        <!-- API Doc:springfox -->
        <dependency>
            <groupId>io.springfox</groupId>
            <artifactId>springfox-boot-starter</artifactId>
            <version>${springfox.version}</version>
        </dependency>
        <dependency>
            <groupId>io.springfox</groupId>
            <artifactId>springfox-spring-web</artifactId>
            <version>${springfox.version}</version>
        </dependency>
        <dependency>
            <groupId>io.springfox</groupId>
            <artifactId>springfox-swagger2</artifactId>
            <version>${springfox.version}</version>
        </dependency>

        <dependency>
            <groupId>io.springfox</groupId>
            <artifactId>springfox-bean-validators</artifactId>
            <version>${springfox.version}</version>
        </dependency>

```

src/main/resources/config/auth.yml

```yaml
auth:
  ignoredUrl:
    # 增加如下列表
    - /v3/api-docs
    - /*/v3/api-docs
    - /swagger-resources
    - /*/swagger-resources
```

src/main/resources/config/gateway.yml

```yaml
server:
  servlet:
    session:
      cookie:
        http-only: true
  forward-headers-strategy: FRAMEWORK

koca:
  cloud:
    gateway:
      route:
        prefix: /
      api-doc:
        aggregation-mode: FROM_API
```

如果用到了 token 接力，需要：

pom.xml

```xml
        <dependency>
            <groupId>szkingdom.yf.koca.gate</groupId>
            <artifactId>koca-cloud-gateway-security</artifactId>
        </dependency>
```

src/main/resources/config/gateway.yml

```yaml
spring:
  cloud:
    gateway:     
      default-filters:
        - name: KocaTrustedprincipalRelay
```
