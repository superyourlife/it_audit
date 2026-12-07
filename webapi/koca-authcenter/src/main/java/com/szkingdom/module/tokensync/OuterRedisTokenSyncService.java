package com.szkingdom.module.tokensync;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.security.config.SpringSecurityProperties;
import com.szkingdom.koca.auth.security.constant.SpringSecurityConstants;
import com.szkingdom.koca.core.util.CryptoUtils;
import com.szkingdom.koca.core.util.JsonUtils;

/**
 * 将内网生成的原始 token 写入外网 Redis。
 */
public class OuterRedisTokenSyncService implements DisposableBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(OuterRedisTokenSyncService.class);

    private final TokenSyncProperties syncProperties;

    private final SpringSecurityProperties securityProperties;

    private final Executor executor;

    private LettuceConnectionFactory connectionFactory;

    private RedisTemplate<String, String> redisTemplate;

    public OuterRedisTokenSyncService(TokenSyncProperties syncProperties, SpringSecurityProperties securityProperties,
        Executor executor) {
        this.syncProperties = syncProperties;
        this.securityProperties = securityProperties;
        this.executor = executor;
        initOuterRedisTemplate();
    }

    public void syncLoginToken(String token, TrustedPrincipal trustedPrincipal) {
        if (!isSyncReady(token)) {
            return;
        }
        String tokenKey = buildTokenKey(token);
        long ttlMillis = resolveLoginTtlMillis();
        if (ttlMillis <= 0) {
            LOGGER.warn("跳过外网 Redis token 同步，原因：token 有效期非法，用户号={}", trustedPrincipal.getUserNo());
            return;
        }
        trustedPrincipal.setAccessToken(token);
        String principalJson = JsonUtils.toJson(trustedPrincipal);
        String tokenDigest = CryptoUtils.md5Encrypt(token);
        submitWithRetry("login", tokenDigest, () -> redisTemplate.opsForValue()
            .set(tokenKey, principalJson, ttlMillis, TimeUnit.MILLISECONDS));
    }

    public void syncLogoutToken(String token) {
        if (!isSyncReady(token)) {
            return;
        }
        String tokenDigest = CryptoUtils.md5Encrypt(token);
        submitWithRetry("logout", tokenDigest, () -> {
            if (SpringSecurityConstants.AuthStrategy.TOKEN.equals(securityProperties.getStrategy())) {
                redisTemplate.opsForValue().set(buildExpiredTokenKey(token), JsonUtils.toJson(new TrustedPrincipal()),
                    securityProperties.getJwt().getExpireTime(), TimeUnit.MILLISECONDS);
            }
            redisTemplate.delete(buildTokenKey(token));
        });
    }

    private boolean isSyncReady(String token) {
        return syncProperties.isEnabled() && syncProperties.isInner() && StringUtils.isNotBlank(token) &&
            redisTemplate != null;
    }

    private void initOuterRedisTemplate() {
        if (!syncProperties.isEnabled() || !syncProperties.isInner()) {
            return;
        }
        TokenSyncProperties.OuterRedis outerRedis = syncProperties.getOuterRedis();
        if (StringUtils.isBlank(outerRedis.getHost())) {
            LOGGER.warn("跳过外网 Redis token 同步，原因：未配置 token-sync.outer-redis.host");
            return;
        }
        RedisStandaloneConfiguration redisConfig = new RedisStandaloneConfiguration();
        redisConfig.setHostName(outerRedis.getHost());
        redisConfig.setPort(outerRedis.getPort());
        redisConfig.setDatabase(outerRedis.getDatabase());
        if (StringUtils.isNotBlank(outerRedis.getUsername())) {
            redisConfig.setUsername(outerRedis.getUsername());
        }
        if (StringUtils.isNotBlank(outerRedis.getPassword())) {
            redisConfig.setPassword(RedisPassword.of(outerRedis.getPassword()));
        }

        LettuceClientConfiguration.LettuceClientConfigurationBuilder clientBuilder =
            LettuceClientConfiguration.builder()
                .commandTimeout(Duration.ofMillis(outerRedis.getCommandTimeoutMillis()))
                .shutdownTimeout(Duration.ofMillis(outerRedis.getShutdownTimeoutMillis()));
        if (outerRedis.isSsl()) {
            clientBuilder.useSsl();
        }

        connectionFactory = new LettuceConnectionFactory(redisConfig, clientBuilder.build());
        connectionFactory.afterPropertiesSet();

        redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(RedisSerializer.string());
        redisTemplate.setHashKeySerializer(RedisSerializer.string());
        redisTemplate.setValueSerializer(RedisSerializer.string());
        redisTemplate.setHashValueSerializer(RedisSerializer.string());
        redisTemplate.afterPropertiesSet();
    }

    private String buildTokenKey(String token) {
        if (SpringSecurityConstants.AuthStrategy.TOKEN.equals(securityProperties.getStrategy())) {
            return SpringSecurityConstants.TokenStorage.TOKEN_PREFIX + CryptoUtils.md5Encrypt(token);
        }
        return SpringSecurityConstants.TokenStorage.TOKEN_PREFIX + token;
    }

    private String buildExpiredTokenKey(String token) {
        return SpringSecurityConstants.TokenStorage.EXPIRED_TOKEN_PREFIX + token;
    }

    private long resolveLoginTtlMillis() {
        if (SpringSecurityConstants.AuthStrategy.TOKEN.equals(securityProperties.getStrategy())) {
            return securityProperties.getJwt().getExpireTime();
        }
        return securityProperties.getIdToken().getExpireTime() * 1000;
    }

    private void submitWithRetry(String operation, String tokenDigest, Runnable runnable) {
        executor.execute(() -> {
            int maxAttempts = Math.max(syncProperties.getRetryMaxAttempts(), 1);
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    runnable.run();
                    LOGGER.info("外网 Redis token 同步成功，操作类型={}，token摘要={}", operation, tokenDigest);
                    return;
                } catch (Exception e) {
                    LOGGER.warn("外网 Redis token 同步失败，操作类型={}，token摘要={}，重试次数={}/{}", operation,
                        tokenDigest, attempt, maxAttempts, e);
                    sleepBeforeRetry(attempt, maxAttempts);
                }
            }
        });
    }

    private void sleepBeforeRetry(int attempt, int maxAttempts) {
        if (attempt >= maxAttempts || syncProperties.getRetryIntervalMillis() <= 0) {
            return;
        }
        try {
            Thread.sleep(syncProperties.getRetryIntervalMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void destroy() {
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }
}
