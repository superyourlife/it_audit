package com.szkingdom.module.tokensync;

import java.util.concurrent.Executor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.szkingdom.koca.auth.handler.LoginSuccess;
import com.szkingdom.koca.auth.handler.LogoutSuccess;
import com.szkingdom.koca.auth.security.authentication.handler.servlet.LoginSuccessSpringSecurityImpl;
import com.szkingdom.koca.auth.security.authentication.logout.servlet.LogoutSuccessSpringSecurityImpl;
import com.szkingdom.koca.auth.security.config.SpringSecurityProperties;

@Configuration
@EnableConfigurationProperties(TokenSyncProperties.class)
@ConditionalOnProperty(prefix = "token-sync", name = "enabled", havingValue = "true")
public class TokenSyncConfiguration {

    @Bean
    public Executor tokenSyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("token-sync-");
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(200);
        executor.initialize();
        return executor;
    }

    @Bean
    public OuterRedisTokenSyncService outerRedisTokenSyncService(TokenSyncProperties tokenSyncProperties,
        SpringSecurityProperties springSecurityProperties, Executor tokenSyncExecutor) {
        return new OuterRedisTokenSyncService(tokenSyncProperties, springSecurityProperties, tokenSyncExecutor);
    }

    @Bean
    public LoginSuccess<HttpServletRequest, HttpServletResponse> loginSuccess(
        SpringSecurityProperties springSecurityProperties, OuterRedisTokenSyncService outerRedisTokenSyncService) {
        LoginSuccessSpringSecurityImpl delegate = new LoginSuccessSpringSecurityImpl();
        delegate.setSpringSecurityProperties(springSecurityProperties);
        return new TokenSyncLoginSuccess(delegate, outerRedisTokenSyncService);
    }

    @Bean
    public LogoutSuccess<HttpServletRequest, HttpServletResponse> logoutSuccess(
        OuterRedisTokenSyncService outerRedisTokenSyncService) {
        return new TokenSyncLogoutSuccess(new LogoutSuccessSpringSecurityImpl(), outerRedisTokenSyncService);
    }
}
