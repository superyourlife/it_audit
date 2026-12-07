---
name: auth-wechat
description: KOCA 企业微信对接，涵盖身份认证、消息推送和 AccessToken 管理。
---

## 企业微信对接

### 功能概述

- **身份认证**：向企业微信发起认证请求，获取用户信息，对接项目认证流程
- **消息推送**：向企业微信推送消息，支持文本消息、文本卡片消息、图文卡片消息

### 引入依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-wechat</artifactId>
</dependency>
```

### 模块配置

```yaml
koca:
  wechat:
    corpId: wx******11546        # 企业微信的CorpID，在企业微信管理端查看
    agentId: 10***83             # 授权方的网页应用ID，int类型
    appSecret: _uaDUQb***2HI     # 应用独立的访问密钥
    redirectUri: com.szkingdom.koca:29999  # 重定向地址，需UrlEncode，外网可访问
```

### 企业微信认证流程

#### 1. 获取 code

构造链接获取 code 参数：

```
https://open.work.weixin.qq.com/wwopen/sso/qrConnect?appid=CORPID&agentid=AGENTID&redirect_uri=REDIRECT_URI&state=STATE
```

**参数说明**：

| 参数 | 必须 | 说明 |
|------|------|------|
| appid | 是 | 企业微信的 CorpID |
| agentid | 是 | 授权方的网页应用 ID |
| redirect_uri | 是 | 重定向地址，需要 UrlEncode |
| state | 否 | 用于保持请求和回调状态，防止 CSRF 攻击 |

#### 2. 获取应用配置

koca-wechat 模块提供接口供前端获取应用数据：

```
GET /wechat/app
```

返回示例：

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "redirectUri": "koca.kingline.cn:29999",
        "agentId": 111111,
        "corpId": "wx33d0b08055e79xxx"
    }
}
```

#### 3. 回调处理

用户允许授权后重定向：

```
redirect_uri?code=CODE&state=STATE
```

用户禁止授权则不带回 code：

```
redirect_uri?state=STATE
```

### 使用方式

#### 实现 AccessToken 持久化接口

```java
import com.szkingdom.koca.wechat.entity.AccessTokenInfo;
import com.szkingdom.koca.wechat.service.AccessTokenService;

public class WechatAccessTokenServiceImpl implements AccessTokenService {

    @Override
    public AccessTokenInfo get(String agentId) {
        // 从持久化数据中获取access_token
        // return accessTokenRepository.findByAgentId(agentId);
    }

    @Override
    public void save(AccessTokenInfo accessTokenInfo) {
        // 存储access_token
        // accessTokenRepository.save(accessTokenInfo);
    }

    @Override
    public void update(AccessTokenInfo accessTokenInfo) {
        // 更新access_token
        // accessTokenRepository.update(accessTokenInfo);
    }
}
```

将该接口的实现注册成 Bean 即可。

#### 注入 WechatOperations 使用

```java
import com.szkingdom.koca.wechat.client.WechatOperations;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private WechatOperations wechatClient;
```

### 接口说明

```java
package com.szkingdom.koca.wechat.client;

import com.szkingdom.koca.wechat.entity.NewsMessage.News.Article;
import com.szkingdom.koca.wechat.entity.TextCardMessage.TextCard;
import com.szkingdom.koca.wechat.entity.TextMessage.Text;
import java.util.Map;

public interface WechatOperations {

    /**
     * 企业微信登录请求
     * @param code 企业微信扫码授权获取的code
     * @return 企业微信登录返回信息
     */
    Map<String, Object> login(String code);

    /**
     * 发送文本消息到企业微信
     * @param text 文本消息内容体
     * @param touser 成员ID列表（多个用'|'分隔，最多1000个），"@all"发送全部成员
     * @param toparty 部门ID列表（多个用'|'分隔，最多100个）
     * @param totag 标签ID列表（多个用'|'分隔，最多100个）
     * @return msgid 消息id
     */
    String send(Text text, String touser, String toparty, String totag);

    /**
     * 发送文本卡片消息到企业微信
     */
    String send(TextCard textCard, String touser, String toparty, String totag);
}
```

### 使用示例

#### 企业微信登录

```java
import com.szkingdom.koca.wechat.client.WechatOperations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class WechatLoginController {

    @Autowired
    private WechatOperations wechatClient;

    @GetMapping("/wechat/callback")
    public Map<String, Object> wechatCallback(@RequestParam String code) {
        // 使用code获取用户信息
        Map<String, Object> userInfo = wechatClient.login(code);
        // 对接项目认证流程
        // ...
        return userInfo;
    }
}
```

#### 发送消息

```java
import com.szkingdom.koca.wechat.client.WechatOperations;
import com.szkingdom.koca.wechat.entity.TextMessage.Text;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private WechatOperations wechatClient;

// 发送文本消息给所有成员
public void sendTextToAll(String content) {
    Text text = new Text();
    text.setContent(content);
    String msgId = wechatClient.send(text, "@all", null, null);
}

// 发送文本消息给指定用户
public void sendTextToUser(String content, String userId) {
    Text text = new Text();
    text.setContent(content);
    String msgId = wechatClient.send(text, userId, null, null);
}
```

### 注意事项

- redirect_uri 的域名必须与网页应用的可信域名一致
- 用户必须在 agentid 所指应用的可见范围内
- touser、toparty、totag 不能同时为 null
- 当 touser 为 "@all" 时，toparty 和 totag 参数被忽略
