---
name: auth-advanced
description: KOCA 安全认证的高级功能，涵盖在线用户管理、找回密码、图片验证码、CSRF 防御、XSS 防护、RememberMe、Session 租户管理。
---

## 高级功能

### 在线用户统计与踢人

Session 模式下提供在线用户统计与踢人功能。**踢人只对其他用户有效，踢出自己无效**。

#### 在线用户统计接口

**URL：** `/auth/user/online`

**方法：** POST JSON

**参数：** 无

**返回数据：**

| 参数名称 | 说明 |
|----------|------|
| userNo | 用户编码 |
| userName | 用户名称 |
| orgCode | 所属机构代码 |
| orgName | 所属机构名称 |
| loginTime | 登陆时间 |

#### 在线踢人接口

**URL：** `/auth/user/kick`

**方法：** POST JSON

**请求参数：** `List<String> userNos`，需踢出的用户 userNo 列表

**请求示例：**

```json
{"userNos":["liyong","pengshuai"]}
```

### 找回密码开发

#### 流程

1. 手机或邮箱发送验证码
2. 验证码通过后修改密码
3. 修改成功返回登录页面

#### 扩展接口

```java
package com.szkingdom.koca.auth.service;

import com.szkingdom.koca.auth.bean.FindPasswordBean;

public interface FindPasswordService {

    void modifyPassword(FindPasswordBean findPasswordBean);

    String getStrategy();
}
```

#### 邮箱验证码发送接口

```java
package com.szkingdom.koca.auth.service;

public interface EmailAuthCodeService {

    void sendMailAuthCode(String to, String authCode, int expireTime);
}
```

邮箱配置示例：

```yaml
spring:
  mail:
    host: 10.200.1.55
    port: 25
    default-encoding: utf-8
    username: *****
    password: ***
    properties:
      mail:
        smtp:
          timeout: 10000
          connectiontimeout: 10000
          writetimeout: 10000
```

#### 验证码发送接口

**短信验证码：** `/auth/SMScode`

参数：`{"phoneNumber":"22222222","bizType":"find_password_phone"}`

**邮箱验证码：** `/auth/emailCode`

参数：`{"email":"koca.szkingdom.com"}`

### 图片验证码

5.1.0 版本开始支持普通验证码和滑块验证码。

**请求 URL：** `/auth/code.jpg?type=code`

可通过 `koca.security.auth.auth-code.api-path` 配置更改。

#### 原有图形验证码（type 为空时）

**响应参数：**

```json
{
    "code": "0",
    "body": {
        "image": "data:image/jpeg;base64,..."
    }
}
```

**验证方式：**

```json
{
    "username": "admin",
    "password": "9kGXT5DGeq8mm9ap7sLA5A==",
    "securityCode": "b8d9",
    "loginName": "admin"
}
```

#### Code 验证码（type=code）

**响应参数：**

```json
{
    "code": "0",
    "body": {
        "type": "code",
        "backgroundImage": "data:image/jpeg;base64,...",
        "backgroundImageWidth": 590,
        "backgroundImageHeight": 360
    }
}
```

**验证方式：**

```json
{
    "securityCode": {
        "bgImageWidth": 590,
        "bgImageHeight": 360,
        "data": "uhd4",
        "trackList": []
    }
}
```

#### 滑块验证码（type=slider）

**响应参数：**

```json
{
    "code": "0",
    "body": {
        "type": "slider",
        "backgroundImage": "data:image/jpeg;base64,...",
        "matrixImage": "data:image/png;base64,...",
        "backgroundImageWidth": 590,
        "backgroundImageHeight": 360,
        "matrixImageWidth": 110,
        "matrixImageHeight": 360
    }
}
```

**验证方式：**

```json
{
    "securityCode": {
        "bgImageWidth": 590,
        "bgImageHeight": 360,
        "data": null,
        "trackList": [
            {"x": 380, "y": 200, "type": "MOVE"}
        ]
    }
}
```

前端按时间顺序记录鼠标在图片验证码中的轨迹动作。

### CSRF 防御

#### 配置

```yaml
koca:
  security:
    csrf:
      enabled: true
```

#### 使用说明

1. 登录成功后，response 头会返回 `XSRF-TOKEN`
2. 后续请求的 request head 中需携带 `X-XSRF-TOKEN`，或请求参数中携带 `csrf_token`

### XSS 脚本攻击防护

5.3.0 版本开始添加脚本攻击防御模块。

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-auth-security-defense</artifactId>
</dependency>
```

#### 配置

```yaml
koca:
  security:
    xss:
      enabled: false
      init-with-default: true
      regular-expressions:
        - javascript
      ignored-urls:
        - /demo/ignore
```

配置说明：

| 配置项 | 说明 |
|--------|------|
| enabled | 开关，默认 false |
| init-with-default | 是否添加默认配置初始化，默认 true |
| regular-expressions | 自定义过滤规则表达式 |
| ignored-urls | 忽略校验 URL 集合 |

#### 处理逻辑

1. 判断是否为忽略请求类型：`application/vnd.ms-excel`、`multipart/form-data`
2. 针对请求头内容进行校验
3. 针对 URI 和表单数据进行校验
4. 针对请求参数进行校验

参数值匹配规则表达式则判定为 XSS 攻击，返回 `xss attack has been intercepted`。

### RememberMe 功能

6.0.0 版本后添加 RememberMe 功能。

#### 配置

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

#### 使用说明

Remember-Me 功能用于再次登录（认证），只有在 JSESSIONID 失效和认证失败时才发挥作用。remember-me 的 Cookie 不过期时，不需要填写登录表单就能实现再次登录。

### Session 租户管理

5.3.0 版本后添加 Session 租户管理功能。

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-cache</artifactId>
    <version>5.3.0-SNAPSHOT</version>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-autoconfigure</artifactId>
    <version>5.3.0-SNAPSHOT</version>
</dependency>
```

#### 配置

```yaml
koca:
  security:
    enabled: true
    strategy: session
    session-storage:
      strategy-name: koca  # 只有 koca 策略才有租户功能

  cache:
    enabledCaches:
      - cacheName: kocaSessionCache
        cacheType: LOCAL
        tenantEnabled: true
```

### Token 统一处理

5.0.0 版本开始统一 Token 处理接口。

#### 使用方法

```java
import com.szkingdom.koca.auth.security.authentication.token.TokenAuthHandlerDelegate;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

// 创建 token
String token = tokenAuthHandlerDelegate.createToken(trustedPrincipal);

// 校验 token
TrustedPrincipal principal = tokenAuthHandlerDelegate.validateToken(token);
```

#### 存储实现

如果默认的存储策略不满足需求，可实现 `TokenCacheStrategy` 接口并注册到 IOC 容器。

### 统一社会化登录

5.0.1 版本开始提供社会化登录接口 `SocialLoginRequest`。

#### 接口定义

```java
package com.szkingdom.koca.auth.social;

public interface SocialLoginRequest extends InitializingBean {

    String getMode();

    default String authorize(String state) {
        throw new ApiAuthException(SecurityMessage.NOT_IMPLEMENTED_METHOD, "authorize");
    }

    default SocialLoginUser login(SocialLoginParamter loginParamter) {
        throw new ApiAuthException(SecurityMessage.NOT_IMPLEMENTED_METHOD, "login");
    }
}
```

#### 使用示例

```java
package com.szkingdom.koca.admin.user.authentication.social;

import com.szkingdom.koca.auth.social.SocialLoginUser;
import com.szkingdom.koca.auth.social.SocialLoginRequestFactory;
import com.szkingdom.koca.auth.social.SocialMode;
import com.szkingdom.koca.auth.bean.SocialLoginParamter;
import com.szkingdom.koca.auth.social.SocialLoginRequest;

public class WechatWorkLoginService {

    public SocialLoginUser socialLogin(SocialLoginParamter loginParamter) {
        // 1. 根据社会化登录模式获取登录请求
        SocialLoginRequest socialRequest =
            SocialLoginRequestFactory.getSocialLoginRequest(SocialMode.WECHAT_WORK.getName());

        // 2. 进行社会化登录，获取登录用户信息
        SocialLoginUser loginUser = socialRequest.login(loginParamter);

        // 3. 将返回登录用户信息转换成本系统的用户信息
        UserInfoResponseVo userInfo = convert2UserInfoResponse(loginUser);

        return loginUser;
    }
}
```
