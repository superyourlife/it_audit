---
name: auth-login
description: KOCA 安全认证的登录开发指南，涵盖用户名密码登录、手机验证码登录、自定义登录模式开发、登录成功/失败处理。
---

## 登录开发

### 登录流程简介

1. 开启随机码时，前端请求 `/auth/randomCode` 获取随机码
2. 用户输入用户名密码，前端通过 randomCode 对密码进行 SM4 加密
3. 调用 `/auth/login` 接口
4. 后端接收参数并通过 parser 解析
5. 调用对应的登录策略进行登录
6. 判断登录是否成功，返回结果
7. token 模式下，返回头会携带标准的 jwt-token

### 登录模拟（Postman）

#### 1. 获取随机码

关闭随机码配置：

```properties
koca.security.auth.random-code-switch=false
```

GET 请求 `/auth/randomCode` 获取随机码。

#### 2. 密码加密

使用 SM4 加密：

```java
import com.szkingdom.koca.core.util.CryptoUtils;

String encryptedPassword = CryptoUtils.sm4Encrypt(password, randomCode);
```

#### 3. 登录请求

POST 请求 `/auth/login`：

```json
{"loginName":"admin","password":"9kGXT5DGeq8mm9ap7sLA5A=="}
```

### 登录策略替换

#### 通过配置替换

remote 模式可以通过配置认证 url 指向自己开发的接口：

```properties
koca.security.auth-strategy.auth-url=http://admin/api/user-login
```

#### 通过实现接口替换

重写 `LoginService` 接口：

```java
package com.szkingdom.koca.auth.service;

import com.szkingdom.koca.auth.exception.LoginException;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface LoginService<T> {

    /**
     * 认证
     */
    TrustedPrincipal authenticate(T principal) throws LoginException;

    /**
     * 获取认证策略，与配置中的 strategy-name 对应
     */
    String getAuthStrategy();
}
```

实现示例：

```java
package com.szkingdom.sample.service.impl;

import org.springframework.stereotype.Service;
import com.szkingdom.koca.auth.service.LoginService;
import com.szkingdom.koca.auth.exception.LoginException;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

@Service
public class CustomLoginServiceImpl implements LoginService<CustomLoginParam> {

    @Override
    public TrustedPrincipal authenticate(CustomLoginParam principal) throws LoginException {
        // 自定义认证逻辑
        TrustedPrincipal trustedPrincipal = new TrustedPrincipal();
        trustedPrincipal.setUserNo(principal.getLoginName());
        // 设置其他用户信息...
        return trustedPrincipal;
    }

    @Override
    public String getAuthStrategy() {
        return "custom_strategy";
    }
}
```

配置指定策略：

```properties
koca.security.auth-strategy.strategy-name=custom_strategy
```

### 登录成功/失败处理替换

#### 登录成功处理

重写 `LoginSuccess` 接口（Servlet 版）：

```java
package com.szkingdom.koca.auth.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface LoginSuccess {

    void onLoginSuccess(HttpServletRequest request, HttpServletResponse response,
                        TrustedPrincipal trustedPrincipal);
}
```

WebFlux 版为 `WebfluxLoginSuccess`。

#### 登录失败处理

重写 `LoginFailure` 接口（Servlet 版）：

```java
package com.szkingdom.koca.auth.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.szkingdom.koca.auth.exception.LoginException;

public interface LoginFailure {

    void onLoginFailure(HttpServletRequest request, HttpServletResponse response,
                        LoginException exception);
}
```

WebFlux 版为 `WebfluxLoginFailure`。

### 手机号密码登录

#### 配置

```yaml
koca:
  security:
    multi-login:
      - type: phonePassword
        loginUrl: /auth/phone/password
        strategyName: remote_phone_password
        authUrl:
        tokenEnabled:
```

#### 登录参数

```json
{"phoneNumber":"1111","password":"123456"}
```

### 手机号验证码登录

#### 配置

```yaml
koca:
  security:
    multi-login:
      - type: phoneAuthcode
        loginUrl: /auth/phone/authcode
        strategyName: remote_phone_authcode
        authUrl:
        tokenEnabled:
```

#### 短信发送接口

KOCA 提供接口供对接：

```java
package com.szkingdom.koca.auth.service;

public interface SmsAuthCodeService {

    /**
     * 发送短信
     * @param phoneNumber 电话号码
     * @param authCode 验证码
     * @param expireTime 过期时间
     * @param bizType 业务名称
     */
    void sendSms(String phoneNumber, String authCode, int expireTime, String bizType);
}
```

### 自定义登录模式

自定义登录流程：自定义参数解析器 -> 自定义 provider 的 beforeAuthenticate 方法 -> 自定义 provider 的 authenticate 方法 -> 自定义登录成功处理

#### 第一步：开发 Provider

扩展抽象类 `AbstractLoginAuthenticationProvider`（Servlet 版）或 `AbstractWebfluxAuthenticationProvider`（WebFlux 版）：

```java
package com.szkingdom.koca.auth.security.authentication.core.servlet;

import com.szkingdom.koca.auth.bean.SecurityAuthToken;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.parser.MultiLoginParameterParser;
import com.szkingdom.koca.auth.security.config.SpringSecurityProperties;
import com.szkingdom.koca.auth.security.exception.AuthSecurityException;
import com.szkingdom.koca.auth.security.authentication.core.servlet.MutiLoginAuthenticationProvider;
import com.szkingdom.koca.auth.service.LoginService;

public abstract class AbstractLoginAuthenticationProvider<T> implements MutiLoginAuthenticationProvider<T> {

    /**
     * 登录校验前的校验工作
     */
    default void beforeAuthenticate(HttpServletRequest request, T paramter) throws AuthSecurityException {
        // 如没有操作可不实现
    }

    /**
     * 登录校验
     */
    abstract TrustedPrincipal authenticate(T paramter) throws AuthSecurityException;

    /**
     * 获取当前参数解析器
     */
    abstract MutiLoginParamterParser getLoginParamterParser();

    /**
     * 获取登录类型，与配置文件里一致
     */
    abstract String getLoginType();
}
```

#### 第二步：实现参数解析器

```java
package com.szkingdom.koca.auth.parser;

import javax.servlet.http.HttpServletRequest;

public interface MultiLoginParameterParser<T> {

    /**
     * 解析参数
     */
    T parse(HttpServletRequest request);
}
```

#### 第三步：自定义登录成功/失败处理（可选）

登录成功接口 `MutiLoginSuccess`：

```java
package com.szkingdom.koca.auth.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface MutiLoginSuccess {

    void onLoginSuccess(HttpServletRequest request, HttpServletResponse response,
                        TrustedPrincipal trustedPrincipal);

    String getLoginType();
}
```

登录失败接口 `MultiLoginFailure`：

```java
package com.szkingdom.koca.auth.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.szkingdom.koca.auth.exception.LoginException;

public interface MutilLoginFailure {

    void onLoginFailure(HttpServletRequest request, HttpServletResponse response,
                        LoginException exception);

    String getLoginType();
}
```

#### 第四步：配置 Bean

```java
@Bean
PhoneAuthCodeWebfluxProvider phoneAuthCodeLoginProvider(AuthCodeRecordService authCodeRecordService,
        SpringSecurityProperties springSecurityProperties, List<LoginService> loginServices) {
    PhoneAuthCodeWebfluxProvider provider = new PhoneAuthCodeWebfluxProvider();
    // 将参数解析设置到 provider 里
    provider.setGatewayLoginParamterParser(new PhoneAuthCodeParamterParser());
    return provider;
}
```

#### 第五步：增加配置

```yaml
koca:
  security:
    multi-login:
      - type: phoneAuthcode
        loginUrl: /auth/phone/authcode
```

### 企业微信登录

配置企业微信信息：

```yaml
koca:
  security:
    wechat:
      corpId: wx33d0b08055e797e2
      agentId: 1000043
      appSecret: _uaDUQbtme3J79qugnK5grVEsfTWwPRmOOcLBBKa2HI
      redirectUri: koca.kingline.cn:29999
```

企业微信登录实现在 koca-admin-user 模块中，实现类为 `WechatLoginServiceImpl`。可重写该类，覆盖 `checkAndCreatUserInfo` 方法，并以 "koca-wechat-login-service" 为 Bean 名构造 Bean。
