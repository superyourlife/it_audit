package com.szkingdom.audit.config.swagger;

import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

/**
 * SpringDoc OpenAPI 文档配置（替代原 Springfox Swagger2Config）
 */
@Configuration
public class Swagger2Config {

    @Bean
    public GroupedOpenApi techRiskApi() {
        return GroupedOpenApi.builder()
                .group("科技风险")
                .packagesToScan("com.szkingdom.audit.module")
                .build();
    }

    @Bean
    public GlobalOpenApiCustomizer globalOpenApiCustomizer() {
        return openApi -> {
            if (openApi.getPaths() != null) {
                openApi.getPaths().forEach((path, pathItem) ->
                        pathItem.readOperations().forEach(operation ->
                                operation.addSecurityItem(
                                        new SecurityRequirement().addList(HttpHeaders.AUTHORIZATION)
                                )
                        )
                );
            }
        };
    }
}
