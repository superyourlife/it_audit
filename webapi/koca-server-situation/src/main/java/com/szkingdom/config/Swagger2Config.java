package com.szkingdom.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 文档配置（替代原 Springfox Swagger2Config）
 */
@Configuration
public class Swagger2Config {

    @Bean
    public GroupedOpenApi authcenterApi() {
        return GroupedOpenApi.builder()
                .group("主业务")
                .packagesToScan("com.szkingdom.module","com.szkingdom.koca.admin")
                .build();
    }

    @Bean
    public OpenAPI fileSyncOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("主业务 API")
                        .description("基于JDK 17 + Spring Boot 3.5.8 系统接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("系统管理员")
                                //接口文档首页没有此项
                                .email("admin@example.com"))
                        //接口文档首页没有此项
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }


}
