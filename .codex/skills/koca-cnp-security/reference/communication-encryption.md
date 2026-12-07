---
name: communication-encryption
description: KOCA 通信加解密功能，支持 HTTP 请求加密传输，提供动态密钥、黑白名单过滤、多种加解密算法（SM4、AES）等能力。
---

## 通信加解密

### 概述

通信加解密功能将前端 HTTP 请求加密后发送到后台，避免请求信息暴露。提供基于 Servlet 和 Reactive 两种模式的 Web 拦截器进行解密处理。

### 依赖引入

```xml
<!--核心包-->
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-web</artifactId>
</dependency>

<!--配置相关-->
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-autoconfigure</artifactId>
</dependency>
```

### 全量配置说明（V4.2.0 之后版本）

```yaml
koca:
  web:
    decrypt:
      enabled: true                    # 开启通信加解密，默认false
      type: sm4                        # 加解密算法，默认sm4
      dynamic-key-enabled: true        # 开启动态密钥，默认false
      secret-key: xxx                  # 自定义密钥
      need-decrypt-url: /api/user/**   # 白名单，需要加解密的URL，逗号分隔
      ignored-decrypt-url: /api/test   # 黑名单，不需要加解密的URL，逗号分隔
      parameter-enabled: false         # 开启Param参数解密，默认false
      allowed-methods: POST,GET        # 指定请求方式解密，默认POST，设置ALL表示所有
      header-check-enabled: false      # 开启请求头校验，默认false
      user-no-key-enabled: false       # 开启用户编号解密，默认false
      allowed-headers:                 # 请求头校验配置
        X-Kgms-Channel: 1,2
        X-Other-Header: a,b

# 自定义密钥（备用配置）
crypto:
  secretKey: xxx
```

### 配置项说明

| 配置项 | 说明 |
|--------|------|
| enabled | 开启请求加解密拦截器，默认关闭 |
| type | 加解密算法，默认 sm4 |
| dynamic-key-enabled | 开启动态密钥，默认 false |
| secret-key | 自定义密钥 |
| need-decrypt-url | 白名单，配置的 URL 需要加解密，逗号分隔 |
| ignored-decrypt-url | 黑名单，配置的 URL 不需要加解密，逗号分隔 |
| parameter-enabled | Param 参数解密，默认 false |
| allowed-methods | 指定请求方式解密，默认 POST，设置 ALL 表示所有 |
| header-check-enabled | 开启请求头校验，默认 false |
| user-no-key-enabled | 开启用户编号解密，默认 false |
| allowed-headers | 请求头校验配置，前后端请求头匹配才执行解密 |

### 黑白名单规则

| need-decrypt-url | ignored-decrypt-url | 结果 |
|------------------|---------------------|------|
| 配置不为空 | 配置不为空 | 白名单中的 URL 需要加解密，黑名单不起作用 |
| 配置不为空 | 配置为空 | 白名单中的 URL 需要加解密 |
| 配置为空 | 配置不为空 | 除黑名单外的所有请求都需要加解密 |
| 配置为空 | 配置为空 | 所有请求都需要加解密 |

### 动态密钥

开启动态密钥后，前端需要先访问 `/auth/dynamicKey` 获取动态密钥：

**获取动态密钥响应：**

```json
{
  "code": "0",
  "msg": "请求处理成功",
  "detail": "",
  "head": {},
  "body": {
    "dynamicKey": "490819803"
  }
}
```

前端获取密钥后，将密钥存储在 session 中，后续请求使用该密钥进行加密。

### 请求头校验

配置 `header-check-enabled: true` 后，会根据 `allowed-headers` 配置校验请求头：

```yaml
koca:
  web:
    decrypt:
      header-check-enabled: true
      allowed-headers:
        X-Kgms-Channel: 1,2      # 请求头 X-Kgms-Channel 的值必须为 1 或 2
        X-Other-Header: a,b      # 请求头 X-Other-Header 的值必须为 a 或 b
```

**查询后端配置：**

```
GET /web/getConfigValue?key=koca.web.decrypt.allowed-headers
```

**响应：**

```json
{
  "code": "0",
  "msg": "请求处理成功",
  "detail": "",
  "head": {},
  "body": {
    "X-Other-Header": "a,b",
    "X-Kgms-Channel": "1,2"
  }
}
```

### 用户编号解密

配置 `user-no-key-enabled: true` 后，会优先使用当前登录用户的 `userNo` 作为密钥：

```yaml
koca:
  web:
    decrypt:
      user-no-key-enabled: true
```

**扩展接口：**

```java
import com.szkingdom.koca.web.auth.WebAuthContextHolder;
import com.szkingdom.koca.auth.context.AuthContextHolder;

/**
 * 自定义获取用户编号的实现
 */
@Component
public class CustomWebAuthContextHolder implements WebAuthContextHolder {
    @Override
    public String getUserNo() {
        // 自定义获取用户编号逻辑
        return AuthContextHolder.getPrincipal().getUserNo();
    }
}
```

### V4.2.0 及之前版本配置

```yaml
koca:
  web:
    encrypt:
      enabled: true              # 开启通信加解密，默认false
      type: sm4                  # 加密方法，默认sm4
      dynamicKey: true           # 开启动态密钥，默认false
      need-decrypt-url: /api/user-query-all   # 白名单
      ignored-url: /api/test     # 黑名单
```

### 前端配置

在 `public/config.json` 文件中开启加密开关：

```json
{
  "ENABLE_API_ENCRYPT": true
}
```

### 使用示例

**后端配置示例：**

```yaml
koca:
  web:
    decrypt:
      enabled: true
      type: sm4
      dynamic-key-enabled: true
      need-decrypt-url: /api/sensitive/**
```

**前端请求流程：**

1. 首先调用 `/auth/dynamicKey` 获取动态密钥
2. 使用获取的密钥对请求 body 进行 SM4 加密
3. 发送加密后的请求

```javascript
// 前端加密示例
async function encryptedRequest(url, data) {
    // 1. 获取动态密钥
    const keyResponse = await fetch('/auth/dynamicKey');
    const { body: { dynamicKey } } = await keyResponse.json();

    // 2. 使用SM4加密数据
    const encryptedData = sm4Encrypt(JSON.stringify(data), dynamicKey);

    // 3. 发送加密请求
    const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ data: encryptedData })
    });

    return response.json();
}
```
