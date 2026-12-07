package com.szkingdom.module.tokensync;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 内网 token 同步到外网 Redis 的配置。
 *
 * <pre>
 * # 内网环境示例：
 * token-sync:
 *   enabled: true
 *   role: inner
 *   retry-max-attempts: 3
 *   retry-interval-millis: 1000
 *   outer-redis:
 *     host: 外网Redis地址
 *     port: 6379
 *     database: 0
 *     username:
 *     password: 外网Redis密码
 *     ssl: false
 *     command-timeout-millis: 2000
 *     shutdown-timeout-millis: 100
 *
 * # 外网环境示例：
 * token-sync:
 *   enabled: false
 *   role: outer
 * </pre>
 *
 * 默认 enabled=false；未配置 token-sync 时不会启用同步模块，也不会影响系统启动。
 */
@ConfigurationProperties(prefix = "token-sync")
public class TokenSyncProperties {

    private boolean enabled = false;

    private String role = "outer";

    private final OuterRedis outerRedis = new OuterRedis();

    private int retryMaxAttempts = 3;

    private long retryIntervalMillis = 1000L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isInner() {
        return "inner".equalsIgnoreCase(role);
    }

    public OuterRedis getOuterRedis() {
        return outerRedis;
    }

    public int getRetryMaxAttempts() {
        return retryMaxAttempts;
    }

    public void setRetryMaxAttempts(int retryMaxAttempts) {
        this.retryMaxAttempts = retryMaxAttempts;
    }

    public long getRetryIntervalMillis() {
        return retryIntervalMillis;
    }

    public void setRetryIntervalMillis(long retryIntervalMillis) {
        this.retryIntervalMillis = retryIntervalMillis;
    }

    public static class OuterRedis {

        private String host;

        private int port = 6379;

        private int database = 0;

        private String username;

        private String password;

        private boolean ssl = false;

        private long commandTimeoutMillis = 2000L;

        private long shutdownTimeoutMillis = 100L;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public int getDatabase() {
            return database;
        }

        public void setDatabase(int database) {
            this.database = database;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public boolean isSsl() {
            return ssl;
        }

        public void setSsl(boolean ssl) {
            this.ssl = ssl;
        }

        public long getCommandTimeoutMillis() {
            return commandTimeoutMillis;
        }

        public void setCommandTimeoutMillis(long commandTimeoutMillis) {
            this.commandTimeoutMillis = commandTimeoutMillis;
        }

        public long getShutdownTimeoutMillis() {
            return shutdownTimeoutMillis;
        }

        public void setShutdownTimeoutMillis(long shutdownTimeoutMillis) {
            this.shutdownTimeoutMillis = shutdownTimeoutMillis;
        }
    }
}
