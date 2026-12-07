---
name: auth-deployment
description: KOCA 安全认证的部署方式与依赖引入，涵盖单体环境、微服务网关认证、认证中心等场景，以及 session 共享和用户信息获取。
---

## 部署方式与依赖

KOCA 安全认证支持多种部署场景，根据实际需求选择合适的部署方式和依赖引入。

### 单体应用环境

单体应用为无网关转发的非微服务环境，认证功能集成在应用中。

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

### 微服务环境 - 网关用于认证

网关作为认证拦截，接收认证请求后进行校验或将用户信息远程调用用户信息服务校验。校验成功后在网关生成认证信息。

#### 部署架构

```
前端 -> 网关(认证) -> 业务服务
```

#### 网关依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

#### 普通服务依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-auth-web</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth</artifactId>
</dependency>
```

### 微服务环境 - 认证中心模式

认证服务单独部署，网关只做 token 校验。

#### 部署架构

```
前端 -> 网关(token校验) -> 业务服务
       |
       v
     认证中心(认证)
```

#### 网关依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-client</artifactId>
</dependency>
```

#### 网关配置

将认证请求只进行转发：

```yaml
koca:
  security:
    auth:
      ignored-url:
        - /admin/auth/**
```

#### 认证服务依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

#### 认证服务配置

```yaml
koca:
  security:
    enabled: true
    serverOnly: true
    strategy: token
```

### 微服务环境 - 无网关

微服务包含认证服务和普通服务，通过 session 共享或 token 进行登录用户信息共享。

#### 认证服务依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

#### 普通服务依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-client</artifactId>
</dependency>
```

### 集群配置 - Session 共享

为保证高可用，需要对网关或认证中心进行集群配置，共享 session。

#### Redis 模式

```properties
koca.security.session-storage.strategy-name=redis
```

引入依赖：

```xml
<dependency>
    <groupId>org.springframework.session</groupId>
    <artifactId>spring-session-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
</dependency>
```

#### Hazelcast 模式

```properties
koca.security.session-storage.strategy-name=hazelcast
```

引入依赖：

```xml
<dependency>
    <groupId>org.springframework.session</groupId>
    <artifactId>spring-session-hazelcast</artifactId>
</dependency>
```

Hazelcast 配置：

```yaml
hazelcast:
  cluster-name: session
  network:
    join:
      multicast:
        enabled: true
        multicast-group: 224.2.2.3
        multicast-port: 54327
```

### 获取当前登录用户信息

KOCA 通过网关转发时，通过请求头中携带加密用户信息向下传递用户信息。

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-auth-web</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth</artifactId>
</dependency>
```

#### 获取用户信息

非 WebFlux 环境：

```java
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;

TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
```

### 认证模式切换

认证服务端支持多种策略：session、jwt token、idToken。

```yaml
koca:
  security:
    strategy: session # session/token/idtoken，默认 session
```

- `session`：基于会话的认证
- `token`：JWT token 模式
- `idtoken`：定长 21 位 token 模式
