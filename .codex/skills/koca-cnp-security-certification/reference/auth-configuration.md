---
name: auth-configuration
description: KOCA 安全认证的全量配置说明，涵盖 session/token 模式、登录策略、随机码、验证码、token 存储、社会化登录等配置项。
---

## 认证配置

### 全量配置说明

```yaml
koca:
  security:
    auth:
      ignored-url:
        - /login/**
      login-name-param: loginName
      login-password-param: password
      login-submit-url: /auth/login
      logout-submit-url: /auth/logout
      random-code-switch: false
      auth-code:
        enabled: true
        failure-retry-time: 3
      api-access-control:
        enabled: true
        strategy-name: default
    authorize:
      access-mappings:
        - /test/**=HAS_AUTHORITY,ROLE_TEST
        - /deny/**=DENY
        - /pemit/demo=PERMIT_ALL
    strategy: session
    enabled: true
    csrf:
      enabled: false
    max-sessions: -1
    jwt:
      save-jwt: false
      secret:
      base64Secret:
      expireTime:
      refreshTime:
      checkIgnoreUrl: false
      expireStoreStrategy: memory
    id-token:
      storeType: memory
      expireTime: 3600L
      zkServer:
    auth-strategy:
      strategy-name: basic
      username: admin
      password: 123456
    session-storage:
      strategy-name: memory
      session-expire: 1800
      name-space:
    token-storage:
      strategy-name: memory
    multi-login:
      - type: phoneAuthcode
        loginUrl: /auth/phone/authcode
        strategy-name: koca_phone_authcode
        auth-url:
      - type: phonePassword
        loginUrl: /auth/phone/password
        tokenEnabled:
        strategy-name: koca_phone_password
    find-password-strategy:
      strategy: koca
      remoteUrl:
    message-auth-code:
      expire-time:
      code-length:
      rateLimit: 60
    access-app:
      enabled: false
      ignoredHeader: true
      app-auth:
        source:
        location: classpath*:**/*-app.xml
        remoteUri:
        storeType: local
    social-login:
      wechat-work:
        client-id: xxxxxx
        client-secret: xxxxxxxxxxxx
        agent-id: xxxxxxx
        redirect-uri: koca.szkingdom.com:29999
      weibo:
        client-id: xxxxxx
        client-secret: xxxxxxxxxxx
        redirect-uri: http://koca.szkingdom.com:29999/auth/weibo/login
    remember-me:
      enabled: false
      strategy: hazelcast
      always-remember: false
      parameter: remember-me
      cookie-name: remember-me
      token-validity-seconds: 1209600
```

### 认证策略配置（auth-strategy）

KOCA 提供三种默认登录策略：

#### basic 策略

配置文件基础认证，与配置文件中的配置进行对比校验登录。

```yaml
koca:
  security:
    enabled: true
    auth-strategy:
      strategy-name: basic
      username: admin
      password: 123456
```

#### remote 策略

分布式远程调用登录策略，适用于微服务模式。

```yaml
koca:
  security:
    enabled: true
    auth-strategy:
      strategy-name: remote
      auth-url: http://admin/admin/api/user-login
```

#### koca 策略

KOCA 自定义策略，为 admin 自己实现的登录策略，在 admin 单体启动时使用。

```yaml
koca:
  security:
    auth-strategy:
      strategy-name: koca
```

### Session 存储策略（session-storage）

#### memory 模式

Session 存储在内存中，1.8.0 版本之前需要额外配置关闭 redis 连接：

```yaml
spring:
  session:
    store-type: none
```

#### redis 模式

Session 存储在 redis 中，Spring Session 用来维护 session 过期时间。

```yaml
koca:
  security:
    session-storage:
      strategy-name: redis
      session-expire: 1800
```

### Token 模式配置

#### JWT Token 配置

```yaml
koca:
  security:
    strategy: token
    jwt:
      save-jwt: false
      secret:
      base64Secret:
      expireTime:
      refreshTime:
      checkIgnoreUrl: false
      expireStoreStrategy: memory
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| save-jwt | 是否将颁发的 jwt 存储，配合 token-storage 使用 |
| secret | jwt 的 secret，需要至少 64 个字节 |
| base64Secret | jwt secret 的加密串，与 secret 二选一 |
| expireTime | 过期时间，单位毫秒 |
| refreshTime | 自动刷新时间，token 即将过期时返回新 token |
| checkIgnoreUrl | ignoredUrl 是否校验 token |
| expireStoreStrategy | 记录过期 jwt token 策略：memory/redis/hazelcast |

#### IdToken 配置

```yaml
koca:
  security:
    strategy: idtoken
    id-token:
      storeType: memory
      expireTime: 3600L
      zkServer:
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| storeType | 存储策略：memory/redis/zk |
| expireTime | 过期时间，单位秒，默认 3600 |
| zkServer | 存储模式为 zk 时，连接 zk 的 ip 端口 |

### Token 存储策略（token-storage）

统一 Token 存储配置，兼容 idtoken 和 jwt：

```yaml
koca:
  security:
    token-storage:
      strategy-name: memory
```

存储策略：memory、redis、zookeeper、hazelcast

### 随机码配置（random-code-switch）

```yaml
koca:
  security:
    auth:
      random-code-switch: true
```

- 开启后，登录前需要访问 `/auth/randomCode` 获取随机码
- 登录时密码需使用 SM4 加密，加密的 key 为获取到的 randomCode
- 获取随机码的地址可通过 `auth.security.randomCodePath` 更改

### 验证码配置（auth-code）

```yaml
koca:
  security:
    auth:
      auth-code:
        enabled: true
        failure-retry-time: 3
```

- 开启后，登录失败多次后需要访问 `/auth/code.jpg` 获取验证码
- `failure-retry-time`：登录认证错误超过此次数出现验证码，默认 3 次
- 支持普通验证码和滑块验证码

### 社会化登录配置

```yaml
koca:
  security:
    social-login:
      wechat-work:
        client-id: wx33d0b08e2
        client-secret: _uaDUQbtme3J79qOcLBBKa2HI
        agent-id: 1000043
        redirect-uri: koca.szkingdom.com:29999
      weibo:
        client-id: 7451358
        client-secret: c2e2392630a9d296f3a95d9
        redirect-uri: http://koca.szkingdom.com:29999/auth/weibo/login
```

### RememberMe 配置

```yaml
koca:
  security:
    remember-me:
      enabled: false
      strategy: memory
      always-remember: false
      parameter: remember-me
      cookie-name: remember-me
      token-validity-seconds: 1209600
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| enabled | 开关，默认 false |
| strategy | 存储策略：memory/redis/hazelcast/zk |
| always-remember | 是否总是记住我 |
| parameter | 记住我参数名 |
| cookie-name | cookie 名称 |
| token-validity-seconds | token 有效时间，默认 1209600 秒 |

### 简化版配置示例

KOCA Admin 单体 auth.yml 配置：

```yaml
koca:
  security:
    auth:
      random-code-switch: true
      auth-code:
        enabled: true
    enabled: true
    auth-strategy:
      strategy-name: koca
    session-storage:
      strategy-name: memory
```
