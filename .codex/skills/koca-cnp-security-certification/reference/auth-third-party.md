---
name: auth-third-party
description: KOCA 安全认证的第三方应用授权功能，涵盖第三方应用接口授权、第三方应用授权客户端、对接第三方统一登录平台（CAS/AWS/URL跳转）。
---

## 第三方应用授权

### 第三方应用接口授权

针对不希望登录但依旧需要对请求进行验证的场景，KOCA 提供三方应用授权功能，通过特殊密钥进行验证。

#### 接口定义

```java
package com.szkingdom.koca.auth.service;

import javax.servlet.http.HttpServletRequest;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface AccessAppService {

    /**
     * 第三方应用认证接口
     * @return 认证通过返回 TrustedPrincipal 对象，认证不通过返回 null
     */
    TrustedPrincipal authenticate(HttpServletRequest request);
}
```

WebFlux 版为 `AccessAppWebfluxService`。

#### 认证流程

1. 第三方携带信息（签名及密钥和时间戳）访问 URL
2. 实现的 AccessAppService 对信息进行验证
3. 验证不通过返回 null，安全认证返回需要认证的错误信息
4. 验证通过继续进行对应的权限认证策略

#### 配置

```yaml
koca:
  security:
    access-app:
      enabled: true
      requestSign:
        enabled: true
        timeout: 1800
      app_auth:
        source: local
        location: classpath*:**/*-app.xml
        remoteUri:
        storeType: local
```

#### 使用示例

1. 在第三方应用授权界面添加相关应用与授权接口信息

2. 请求授权接口，添加头信息：`appkey`、`_sign`（签名）、`timestamp`

3. 获取签名，请求 endpoint：`/management/accessAppSign`

```json
{"appKey": "test", "securityCode": "f941da75b7cc43bfa9992fe537ddbb08", "timestamp": "2020-10-22T09:33:00"}
```

4. 返回签名：`5BDD16D034DDBF67BCE3299639195E8D`

#### 提供的接口

- 获取签名 endpoint：`/management/accessAppSign`
- 刷新第三方应用信息：`/management/accessApp`

#### 数据加载接口

```java
package com.szkingdom.koca.auth.service;

import java.util.Map;
import com.szkingdom.koca.auth.exception.AuthException;
import com.szkingdom.koca.auth.ben.AccessApp;

public interface AccessAppAuthMetaLoader {

    Map<String, AccessApp> metaLoad() throws AuthException;
}
```

#### 数据管理接口

```java
package com.szkingdom.koca.auth.service;

import java.util.Map;
import com.szkingdom.koca.auth.bean.AccessApp;

public interface AccessAppAuthMetaManager {

    void storeAccessAppMeta(Map<String, AccessApp> mapAccessApp) throws SecurityException;

    Map<String, AccessApp> queryAllAccessApp();

    AccessApp queryAccessApp(String appKey);
}
```

#### 实现案例

```java
package com.szkingdom.sample.service.impl;

import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.service.AccessAppService;
import com.szkingdom.koca.auth.check.AccessAppSignatureCheck;
import com.szkingdom.koca.auth.check.impl.DefaultAccessAppSignatureCheck;

@Service
public class GatewayAccessAppServiceImpl implements AccessAppService {

    @Override
    public TrustedPrincipal authenticate(HttpServletRequest request) {
        String appKey = request.getHeader("appkey");
        String sign = request.getHeader("_sign");
        // ...获取 accessApp 信息

        // 签名校验
        AccessAppSignatureCheck accessAppSignatureCheck = new DefaultAccessAppSignatureCheck();
        boolean isSingedSuccess = accessAppSignatureCheck.check(sign, appKey,
            accessApp.getAppSecurity(), requestPolicy.getAlgorithm());

        if (isSingedSuccess) {
            if (hasPermission(request, appKey)) {
                TrustedPrincipal trustedPrincipal = new TrustedPrincipal();
                trustedPrincipal.setUserNo(appKey);
                trustedPrincipal.setUserType("app");
                return trustedPrincipal;
            }
        }
        return null;
    }
}
```

### 第三方应用授权客户端

自动维护和获取 sign 签名，请求时自动带上签名信息头。

#### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-access-app-client</artifactId>
</dependency>
```

#### 配置

```yaml
koca:
  security:
    access-app:
      client:
        appKey:
        appSecret:
        appSignUrl:
        timeout: 1800
```

#### 使用方式

**方式一：获取包含签名信息的 headers**

```java
import com.szkingdom.koca.auth.access.client.context.AccessAppSignContext;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

// 获取包含 sign 的头
HttpHeaders httpHeaders = AccessAppSignContext.getAccessAppSignHeaders();
HttpEntity requestEntity = new HttpEntity(param, httpHeaders);
ResponseResult result = restTemplate.postForObject(url, requestEntity, ResponseResult.class);
```

**方式二：为 RestTemplate 设置 interceptor**

```java
import com.szkingdom.koca.auth.access.client.interceptor.AccessAppSignInterceptor;

restTemplate.getInterceptors().add(new AccessAppSignInterceptor());
```

**方式三：直接使用 AccessAppClient**

使用方法与 RestTemplate 一致，自动添加第三方应用授权头。

### 对接第三方统一登录平台

#### 客户端 SDK 认证

适用于第三方统一登录平台已提供单点登录 SDK 的场景。

1. 按照对接文档添加过滤器

```java
@Bean
public FilterRegistrationBean registFilter2() {
    FilterRegistrationBean registration = new FilterRegistrationBean();
    AuthenticationFilter authenticationFilter = new AuthenticationFilter();
    Map<String, String> config = new HashMap<>();
    config.put("casServerUrlPrefix", "http://cas.server.com:8443/cas/");
    config.put("serverName", "http://localhost:8081");
    registration.setFilter(authenticationFilter);
    registration.addUrlPatterns("/index/login");
    registration.setName("CAS Authentication Filter");
    registration.setInitParameters(config);
    return registration;
}
```

2. 将 SSO 登录 URL 添加到忽略列表

```yaml
koca:
  auth:
    security:
      ignored-url:
        - /index/login
```

3. 实现登录 controller

```java
@GetMapping("/index/login")
@ResponseBody
public AttributePrincipal login(HttpServletRequest request) {
    Assertion assertion = (Assertion) request.getSession()
        .getAttribute(AbstractCasFilter.CONST_CAS_ASSERTION);
    AttributePrincipal principal = assertion.getPrincipal();
    Map<String, Object> attributes = principal.getAttributes();

    // 将用户信息放入 Spring Security 上下文
    TrustedPrincipal securityPrincipal = new SecurityPrincipal();
    SecurityContextUtils.createAuthentication(securityPrincipal);
    return principal;
}
```

#### 远程接口认证

适用于认证系统提供远程接口的场景。

```java
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.security.utils.SecurityContextUtils;

public class LoginController {

    public TrustedPrincipal login(HttpServletRequest request) {
        String tokenId = request.getParameter("tokenId");

        // 验证令牌是否有效
        Map<String, String> param = new HashMap<>();
        param.put("cmd", "com.actionsoft.apps.addons.sso_validate");
        param.put("tokenId", tokenId);
        param.put("access_key", accessKey);
        String jsonData = post(awsAPIServer, param, "utf-8");

        // 将用户信息放入上下文
        TrustedPrincipal securityPrincipal = new SecurityPrincipal();
        SecurityContextUtils.createAuthentication(securityPrincipal);
        return securityPrincipal;
    }
}
```

#### URL 跳转方式 SSO 认证

标准的单点登录形式。

1. 配置未登录跳转 URL

```yaml
koca:
  security:
    indexRedirectUri: https://www.baidu.com/
```

2. 实现登录接口

```java
@RequestMapping(value = "/oidc/tokenLogin", method = {RequestMethod.POST, RequestMethod.GET})
public MapResult demoLogin(HttpServletRequest request, HttpServletResponse response) {
    // 1. 从请求中获取 Code
    String casCode = request.getParameter("code").trim();

    // 2. 使用 code 换取 token
    String accessToken = getAccessToken(casCode);

    // 3. 通过 token 获取用户信息
    String username = getUsernameByToken(accessToken);

    // 4. 通过用户名查找本地用户信息
    TrustedPrincipal user = queryUser(username);

    // 5. 放到 Spring Security 上下文
    SecurityContextUtils.createAuthentication(user);

    // 6. 返回用户信息
    Map<String, Object> map = new HashMap<>(16);
    map.put("loginName", username);
    map.put("userNo", user.getUserNo());
    return new MapResult(map);
}
```
