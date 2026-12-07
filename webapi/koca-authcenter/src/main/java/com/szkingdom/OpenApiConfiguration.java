/*
 * <p>文件名称: OpenApiConfiguration.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom;

import java.util.Collections;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 *
 *
 * @author liyong
 * @since 2024/10/17
 */
@Configuration
@ConditionalOnProperty(value = "springdoc.api-docs.enabled"
    , matchIfMissing = true)
public class OpenApiConfiguration {
//    @Bean
//    public OpenAPI createLcpApiRestApi(Environment env) {
//        String serverPort = env.getProperty("server.port");
//        String contextPath = env.getProperty("server.servlet.context-path");
//        String version = env.getProperty("spring.application.version");
//        if (!StringUtils.hasText(contextPath)) {
//            contextPath = "/";
//        }
//        String hostAddress = "localhost";
//        String url = String.format("http://%s:%s%s/doc.html"
//            , hostAddress, serverPort, contextPath);
//        Info info = new Info().title("KOCA LCP API⽂档").description("KOCA LCP API⽂档").termsOfService(url)
//            .contact(new Contact().name("chenlei").email("chenlei@szkingdom.com")).version(version);
//        return new OpenAPI().info(info).servers(Collections.singletonList(
//            new Server().url(String.format("http://%s:%s%s"
//                    , hostAddress, serverPort, contextPath))
//                .description("默认服务")));
//    }
}