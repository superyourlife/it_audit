---
name: auth-sso
description: KOCA 安全认证的单点登录 SSO 功能，涵盖认证服务端配置、客户端配置、单点登录流程。
---

## 单点登录 SSO

KOCA 提供基于 OAuth2 的单点登录功能以及认证服务中心，并且提供对接 KOCA 的单点登录客户端。

### SSO 流程图

```
1. 访问客户端 -> 未登录
2. 前端跳转 -> /oauth2/authorization/koca
3. 跳转认证端授权 URL -> /oauth/authorize
4. 未登录跳转认证端登录页
5. 用户登录
6. 登录成功跳转回调 URL（携带 code）
7. 客户端使用 code 换取 token
8. 客户端使用 token 获取用户信息
9. 登录完成
```

### 服务端配置

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

#### 配置案例

```yaml
koca:
  security:
    oauth2:
      client-details:
        - clientId: studio
          clientSecret: "1234"
          resourceIds: studio
          scopes: FOO
          grantTypes: authorization_code
          authorities: READ,WRITE
          redirectUris: http://10.60.61.48:9000/login/oauth2/code/koca
          autoApprove: true
    auth:
      login-page-url: /#/login
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| clientId | 客户端 ID |
| clientSecret | 客户端密钥 |
| resourceIds | 资源 ID |
| scopes | 权限范围 |
| grantTypes | 授权类型 |
| authorities | 客户端权限 |
| redirectUris | 回调 URI，规则为 `ip:port/login/oauth2/code/{client-name}` |
| autoApprove | 是否自动授权 |
| login-page-url | 跳转设置的登录页 |

### 客户端配置

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-sso-client</artifactId>
</dependency>
```

#### 配置案例

```yaml
koca:
  security:
    session-storage:
      cookie_name: TSESSIONID  # 和授权端同 IP 时需配置不同 cookie_name
    indexRedirectUri: /oauth2/authorization/koca  # 未登录返回给前端的跳转 URL
    oauth2:
      home-page: /
      sso-client:
        client-id: studio
        client-secret: "1234"
        redirect-uri: "http://10.60.61.48:9000/login/oauth2/code/koca"
        scope: FOO
        authorization-uri: http://10.202.63.4:7000/oauth/authorize
        token-uri: http://10.202.63.4:7000/oauth/token
        user-info-uri: http://10.202.63.4:7000/auth/userInfo
        client-name: koca
        server-logout-uri: http://10.202.63.4:7000/auth/logout
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| cookie_name | 和授权端同 IP 时需配置不同 cookie_name，防止 session 覆盖 |
| indexRedirectUri | 未登录返回给前端的跳转 URL，规则为 `/oauth2/authorization/{client-name}` |
| home-page | 完成流程后返回的首页，默认 `/` |
| client-id | 客户端 ID，与服务端配置对应 |
| client-secret | 客户端密钥，与服务端配置对应 |
| redirect-uri | 跳转 URL，规则为 `ip:port/login/oauth2/code/{client-name}` |
| scope | 为服务端配置子集 |
| authorization-uri | 服务端认证 URL |
| token-uri | 服务端获取 token URL |
| user-info-uri | 服务端换取用户信息的 URL |
| client-name | 用于动态 URL，英文 |
| server-logout-uri | 服务端登出 URL，客户端登出后会调用 |

#### 简化配置

可以使用 `authorization-server` 自动补全 URL：

```yaml
koca:
  security:
    oauth2:
      sso-client:
        authorization-server: http://koca.szkingdom.com:7000
        # 将自动生成：
        # authorization-uri: http://koca.szkingdom.com:7000/oauth/authorize
        # token-uri: http://koca.szkingdom.com:7000/oauth/token
        # user-info-uri: http://koca.szkingdom.com:7000/auth/userInfo
        # server-logout-uri: http://koca.szkingdom.com:7000/auth/logout
```

### 注意事项

KOCA 为前后端分离项目，需注意 nginx 配置，并配置对应的 redirect 处理。详细可见发布包 admin（服务端）、studio（客户端）配置。
