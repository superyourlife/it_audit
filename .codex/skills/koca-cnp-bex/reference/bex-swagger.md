---
name: bex-swagger
description: Bex Swagger 文档生成。为 Bex 接口自动生成 Swagger 在线文档。
---

## Bex Swagger 文档生成

bex-swagger 为 Bex 接口自动生成 Swagger 在线文档，提供接口查看和测试能力。

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-bex-swagger</artifactId>
</dependency>
```

### 配置 Swagger

**启用 Swagger：**

```java
package com.szkingdom.sample.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@EnableSwagger2
@Configuration
public class SwaggerConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/springfox-swagger-ui/")
                .resourceChain(false);
    }
}
```

**关闭 Swagger（如需要）：**

```yaml
koca:
  bex:
    swagger:
      enabled: false      # 默认 true
```

### 配置说明

**禁用 model-v3（否则 Bex 接口的出入参信息不显示）：**

```yaml
springfox:
  documentation:
    swagger:
      use-model-v3: false
```

### 访问文档

**Swagger UI 地址：**

```
http://localhost:8081/admin/swagger-ui/index.html
```

**如需下载和生成文档，引入以下依赖：**

```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>swagger-bootstrap-ui</artifactId>
    <version>1.9.4</version>
</dependency>
```

**增强文档地址：**

```
http://localhost:8081/admin/doc.html
```

### 文档分组

Bex 接口自动分组到 `bex` 分组下，与其他 Swagger 接口区分。

### 接口测试

在 Swagger UI 页面中：

1. 找到对应的 Bex 接口
2. 点击 "Try it out"
3. 填写请求参数
4. 点击 "Execute" 执行请求
5. 查看响应结果

### 完整配置示例

**application.yml：**

```yaml
koca:
  bex:
    swagger:
      enabled: true

springfox:
  documentation:
    swagger:
      use-model-v3: false
      # 开启生产环境屏蔽
      # production: false
```

**SwaggerConfig.java：**

```java
package com.szkingdom.sample.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@EnableSwagger2
@Configuration
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("KOCA Bex 接口文档")
                .description("Bex 业务执行引擎接口文档")
                .contact(new Contact("KOCA", "https://koca.szkingdom.com", ""))
                .version("1.0")
                .build();
    }
}
```
