---
name: auth-oauth2
description: KOCA 安全认证的 OAuth2 授权功能，涵盖授权服务端配置、资源客户端配置、授权码模式、资源拥有者凭据模式、客户端凭据模式。
---

## OAuth2 授权

KOCA 安全认证提供 OAuth2 授权以及 resourceServer 能力，目前支持**客户端凭证**以及**资源拥有者凭据**两种授权模式。

> OAuth2 授权 server 只在 Servlet 环境生效。

### 授权服务端配置

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
```

#### 客户端配置

通过配置文件配置客户端信息：

```yaml
koca:
  security:
    oauth2:
      storeType: memory  # token 存储类型：memory/redis
      client-details:
        - clientId: userservice2
          clientSecret: "1234"
          resourceIds: userservice
          scopes: FOO
          grantTypes: authorization_code,refresh_token,password,client_credentials
          authorities: READ,WRITE
          redirectUris: https://koca.szkingdom.com
          autoApprove: true
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| clientId | 客户端 ID |
| clientSecret | 客户端密钥 |
| resourceIds | 对应的访问资源 ID，多个以逗号分隔 |
| scopes | 对应的 scope，多个以逗号分隔 |
| grantTypes | 支持的授权类型，多个以逗号分隔 |
| authorities | 客户端权限 |
| redirectUris | 客户端授权码授权后跳转路径 |
| autoApprove | 是否自动授权，目前只支持自动授权 |

### 资源客户端配置

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-client</artifactId>
</dependency>
```

#### 配置

```yaml
koca:
  security:
    oauth2:
      resource-client:
        resource-id:            # 资源 ID，默认为空不校验
        save-token: true        # 是否保存 token 信息，默认 true
        token-check-url: http://admin/oauth/check_token
        check-url-type: service # 校验 URL 类型：service/ip
```

### 资源拥有者模式授权流程

```
客户端 -> 携带用户名请求获取 token -> 网关 -> 认证中心认证后返回 token
                                                    |
客户端 <- 携带 token 请求 <- 网关校验后转发请求 <------|
```

### 授权码模式流程

KOCA 安全认证服务端目前支持自动授权的授权码模式。

### 授权请求参数与返回

#### 获取授权码

**请求 URL：** `/oauth/authorize`

**请求方式：** GET

示例：`http://localhost:8000/oauth/authorize?response_type=code&client_id=userservice3&redirect_uri=https://koca.szkingdom.com`

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| response_type | 固定为 code | code |
| client_id | 客户端 ID | userservice3 |
| client_secret | 客户端密钥 | 1234 |
| redirect_uri | 回调 URL，与配置一致 | https://koca.szkingdom.com |

未登录会跳转登录页面（配置 `koca.security.auth.login-page-url`）。

登录完成后会跳转回调 URL，携带 code。

#### 使用授权码换取 access_token

**请求 URL：** `/oauth/token`

**请求方式：** POST

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| grant_type | 授权类型 | authorization_code |
| client_id | 客户端 ID | userservice1 |
| client_secret | 客户端密钥 | 1234 |
| code | 授权码 | civGEf |
| redirect_uri | 获取时使用的 redirect_uri | https://koca.szkingdom.com |

返回：

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "access_token": "22539e64-317f-4479-9222-1586c1e56f80",
        "token_type": "bearer",
        "refresh_token": "dacc8023-2f2b-420b-9bdf-ea5928ef11ed",
        "expires_in": 2999,
        "scope": "FOO"
    }
}
```

#### 资源拥有者凭据模式

**请求 URL：** `/oauth/token`

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| grant_type | 授权类型 | password |
| client_id | 客户端 ID | userservice1 |
| client_secret | 客户端密钥 | 1234 |
| loginName | 登录名 | admin |
| password | 密码 | 9kGXT5DGeq8mm9ap7sLA5A== |
| loginType | 登录类型 | koca |

返回格式同上。

#### 客户端凭据模式

**请求 URL：** `/oauth/token`

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| grant_type | 授权类型 | client_credentials |
| client_id | 客户端 ID | userservice1 |
| client_secret | 客户端密钥 | 1234 |

返回（没有 refresh_token）：

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "access_token": "122499ad-b9bd-4a73-bdcd-87081bb93a9d",
        "token_type": "bearer",
        "expires_in": 7200,
        "scope": "FOO"
    }
}
```

#### 刷新 Token

**请求 URL：** `/oauth/token`

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| grant_type | 授权类型 | refresh_token |
| client_id | 客户端 ID | userservice1 |
| client_secret | 客户端密钥 | 1234 |
| refresh_token | 刷新 token | dacc8023-2f2b-420b-9bdf-ea5928ef11ed |

#### 校验 Token

**请求 URL：** `/oauth/check_token`

请求参数：

| 参数 | 说明 | 示例 |
|------|------|------|
| token | access_token | fceaa16b-2fda-4d05-af80-aea381efd1e9 |

返回：

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "userInfo": {
            "userNo": "admin",
            "userType": "0"
        },
        "aud": ["userservice"],
        "exp": 1655970757,
        "user_name": "admin",
        "client_id": "userservice1",
        "scope": ["FOO"]
    }
}
```

### 自定义登录校验逻辑

在资源拥有者凭据模式时，可扩展其他登录方式。

扩展 `LoginService` 接口：

```java
package com.szkingdom.koca.auth.service;

import com.szkingdom.koca.auth.exception.LoginException;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface LoginService<T> {

    TrustedPrincipal authenticate(T principal) throws LoginException;

    String getAuthStrategy();
}
```

请求时 `loginType` 参数与自定义的 `getAuthStrategy()` 返回值一致即可。
