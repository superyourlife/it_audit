# 三方 SSO 登录模块 · 交接文档

| 项目 | 内容 |
|---|---|
| 模块名 | 三方系统统一 SSO 登录（中证技术 zzjs） |
| 后端代码位置 | `server/webapi/koca-authcenter/src/main/java/com/szkingdom/module/custom/ssoLogin/` |
| 前端代码位置 | `server/webapp/src/projects/sso/` |
| 涉及服务 | `koca-authcenter`（`bootstrap.yml` 中 `discovery.register-enabled: false`，即不注册到注册中心） |
| 配置来源 | Nacos（`server-addr: 192.168.75.13:8848`，namespace `8c5a2fc4-ad29-4f05-998b-0b0cf1343422`，dataId `custom-config.yml`） |
| 文档日期 | 2026-10-13 |
| 交接人 / 接手人 | （待填） |

> **阅读建议**：只想快速上手看第 0、3、7 章；要改代码看第 2、4、5、6、15 章；线上出问题直接查第 14 章；接手第一周必看第 12、13 章（坑都在那里）。

---

## 0. 30 秒速览（TL;DR）

这个模块只做一件事：**把第三方系统的认证凭据（证网 CAS ticket / 企业微信 H5 code）换成本系统的 Token**。

- 插件式分派：`loginType` 请求参数决定走哪条链路，目前两条——`zzjs_http`（证网 CAS）、`zzjs_we_chat`（企业微信 H5）。
- 两条链路**最终都汇聚到同一段代码**生成 Token（`TrustedPrincipal` → `TokenAuthHandlerDelegate`），所以 SSO 登录后的权限上下文与普通账号密码登录完全一致。
- 换票成功只返回 Token 和三方用户标识，**不自动建立会话、不返回用户详情**；前端把 Token 写进本地存储后自己跳转。
- 企业微信前端交接完成后，在 `webapp/package.json` 增加对应环境的打包命令，并同步补充本章的构建和联调说明。
- 最容易踩的坑：① 配置键的**嵌套层级**（`zzjs.zzjs_http.url`，不是 `zzjs_http.url`）；② CAS 校验地址**必须以 `?ticket=` 结尾**（代码直接做字符串拼接）；③ 证网返回的是 **JSON 不是 XML**。

---

## 1. 模块定位与边界

### 1.1 做什么

- 接收前端传来的三方凭据，完成"三方身份 → 本系统身份"的映射，并签发本系统 Token。
- 对本地用户的账号状态做二次判断。状态为 `0` 的用户按正常用户加载角色，其他状态允许完成 SSO 认证但进入游客模式，不加载菜单权限。

### 1.2 不做什么（职责边界，改需求时先看这里）

| 事项 | 归属 |
|---|---|
| 三方认证页面的跳转、`service` 回跳地址的拼接 | **前端**（`zzjsHttpSso.ts`），后端不参与 |
| 三方登录入口地址（CAS login）配置 | **前端**（`VITE_ZZJS_HTTP_CAS_LOGIN_URL`） |
| 注销 / 单点登出 | **未实现**（`SsoLogout.vue` 目前只跳回普通登录页） |
| 接口鉴权白名单（`sso_login` 必须匿名可访问） | **Nacos `auth.yml` / 网关配置**（本仓库内无白名单配置类，需向运维确认） |
| 异常 → HTTP 响应的转换 | **框架层**（`com.szkingdom.koca.core` 依赖内。本仓库 webapi 各模块均无 `@RestControllerAdvice`） |

---

## 2. 代码结构与职责

共 21 个 Java 文件，全部在 `com.szkingdom.module.custom.ssoLogin` 包下（本文档存放在 `config/` 目录，不计入）。

```
ssoLogin/
├── controller/
│   └── SsoLoginController.java              对外唯一入口，只做参数透传
├── service/
│   ├── SsoLoginService.java                 【接口】统一分派服务
│   ├── ZzjsHttpSsoLoginService.java         【接口】证网 CAS 登录
│   ├── ZzjsWeChatSsoLoginService.java       【接口】企微 H5 登录
│   └── impl/
│       ├── SsoLoginServiceImpl.java         ★ 分派器：按 loginType 二选一
│       ├── ZzjsHttpSsoLoginServiceImpl.java ★ 证网链路业务编排（8 步）
│       └── ZzjsWeChatSsoLoginServiceImpl.java ★ 企微链路业务编排（6 步）
├── client/
│   ├── ZzjsHttpCasClient.java               证网 CAS HTTP 通信（JDK17 HttpClient）
│   └── ZzjsWeChatClient.java                企微 HTTP 通信 + access_token Redis 缓存
├── config/
│   ├── SsoLoginType.java                    枚举：zzjs_http / zzjs_we_chat（含 matches 模糊匹配）
│   ├── ZzjsHttpSsoLoginProperties.java      CAS 地址配置（@Value）
│   └── ZzjsWeChatSsoLoginProperties.java    企微 4 项配置（@Value）
├── exception/
│   ├── ZzjsHttpSsoErrorCode.java            错误码枚举（9 个 code）
│   └── ZzjsHttpSsoLoginException.java       业务异常，继承框架 BizException
├── model/                                   三方接口返回体的 JSON 映射对象
│   ├── ZzjsHttpCasResponse.java             serviceResponse 外层
│   ├── ZzjsHttpServiceResponse.java         serviceResponse 节点
│   ├── ZzjsHttpAuthenticationSuccess.java   authenticationSuccess 节点
│   ├── ZzjsHttpCasAttributes.java           用户属性（account/id/状态位）
│   ├── ZzjsWeChatAccessTokenResponse.java   access_token 返回体
│   └── ZzjsWeChatUserInfoResponse.java      UserId 返回体
└── vo/response/
    └── SsoLoginResponse.java                统一登录结果（两种链路共用）
```

**分层原则（沿用现有风格，改动时请保持）**：Controller 不做协议判断；`client` 只管 HTTP 通信与 JSON 转换；`service/impl` 只管业务编排；本地用户数据全部走框架提供的 DAO / Service。

> ⚠️ **命名遗留坑**：`ZzjsHttpSsoErrorCode`、`ZzjsHttpSsoLoginException` 名字里带 `Http`，但**企微链路也在复用它们**（`WE_CHAT_TOKEN_CHECK_FAILED` 就在这个枚举里）。看到 `ZzjsHttp*` 不要以为只跟证网 CAS 有关。

---

## 3. 对外接口契约

### 3.1 接口定义

`SsoLoginController.java`

```java
@RestController
@RequestMapping({"/externalSystem", "/api/custom"})   // 两个前缀，兼容历史地址
public class SsoLoginController {

    @GetMapping("/sso_login")
    public Result<SsoLoginResponse> ssoLogin(
            @RequestParam("credential") String credential,
            @RequestParam(value = "loginType", required = false) String loginType) {
        return new Result<>(ssoLoginService.ssoLogin(credential, loginType));
    }
}
```

等效可访问地址（二选一，同一实现）：

```
GET /externalSystem/sso_login?credential=ST-xxxx&loginType=zzjs_http
GET /api/custom/sso_login?credential=ST-xxxx&loginType=zzjs_http
```

### 3.2 请求参数

| 参数 | 必填 | 说明 |
|---|---|---|
| `credential` | ✅ | 认证凭据。`zzjs_http` 场景是证网 CAS ticket（形如 `ST-xxx`）；`zzjs_we_chat` 场景是企微 H5 OAuth 临时 `code` |
| `loginType` | ❌ | 登录方式。`zzjs_http` / `zzjs_we_chat`。**不传会直接抛错**（见下） |

> ⚠️ `loginType` 虽然标注 `required = false`，但业务层要求非空：为空时抛 `CAS_INVALID_PARAM`「未配置三方系统登录方式」。前端 `SsoLogin.vue` 一直传 `loginType: "zzjs_http"`。
>
> ⚠️ **历史注意**：早期版本后端绑定的是 `service` 参数名，与前端实际传的 `loginType` 不匹配，导致 CAS 登录必现失败。现已统一为 `loginType`。**若有仓库外的调用方（例如企业微信 H5 页面）仍在传 `service`，需要单独确认。**

### 3.3 成功响应

统一 `Result<SsoLoginResponse>` 包装（`com.szkingdom.koca.core.protocol.Result`）。`SsoLoginResponse` 标注了 `@JsonInclude(NON_NULL)`，**值为 null 的字段不会出现在 JSON 里**。

> 外层 `Result` 的完整结构以框架定义为准（含 code/message 等）。前端 `SsoLogin.vue` 的 `getResponseToken()` 对 `body.token` / `data.body.token` / `data.token` / `token` 四种层级都做了兼容取值，说明历史上有过包装层级差异——**新增调用方建议打印一次原始响应确认**。

`guest=true` 表示本地用户状态不是 `0`。该响应仍然包含有效 Token，但前端会跳转 `/home` 欢迎页，菜单接口返回空列表。

**证网 CAS 返回示例**（`SsoLoginResponse` 部分）：

```json
{
  "status": 0,
  "token": "eyJhbGciOi...",
  "user": "zhangsan",
  "userId": "1001",
  "account": "zhangsan"
}
```

**企业微信 H5 返回示例**（`user` / `account` 恒为 null，不会出现）：

```json
{
  "status": 0,
  "token": "eyJhbGciOi...",
  "userId": "zhangsan",
  "code": "企微回调带回的原始 code"
}
```

字段含义：

| 字段 | 说明 |
|---|---|
| `status` | `0` = 成功（目前只有成功才会返回 body） |
| `token` | 本系统认证 Token，前端拿它当登录凭证 |
| `user` | 证网 `authenticationSuccess.user`（基础用户标识） |
| `userId` | 证网 `attributes.id` / 企微 `UserId` |
| `account` | 证网 `attributes.account` |
| `code` | 仅企微链路回填原始 code，兼容老接口约定 |
| `msg` | 业务提示信息，当前两条链路都不填 |

### 3.4 失败响应

业务异常 `ZzjsHttpSsoLoginException extends BizException`，由框架统一异常处理器转成带 `code` / `message` 的失败响应。错误码见第 9 章。

### 3.5 自测命令

```bash
# 前缀取决于网关实际映射，下面以 Nacos 中 it-authcenter 的形态为例
curl -i "http://192.168.72.113:3100/it-authcenter/auth/externalSystem/sso_login?credential=ST-xxxx&loginType=zzjs_http"
```

---

## 4. 分派机制（重要：这不是配置驱动的）

```
                    ┌──────────────────────────────┐
   GET /sso_login   │  SsoLoginController          │
   ?credential=..   │  （只透传，不做协议判断）    │
   &loginType=..    └──────────────┬───────────────┘
                                   ▼
                    ┌──────────────────────────────┐
                    │  SsoLoginServiceImpl         │
                    │  loginType 为空 → 抛异常     │
                    │  SsoLoginType.matches(..)    │
                    └───────┬──────────────┬───────┘
                zzjs_http   │              │  zzjs_we_chat
                            ▼              ▼
        ZzjsHttpSsoLoginServiceImpl   ZzjsWeChatSsoLoginServiceImpl
                    └──────────────┬───────┘
                                   ▼
                      SsoLoginResponse（统一返回体）
```

- 分派**只看请求参数 `loginType`**。
- `SsoLoginType.matches(value)` 的实现是 `code.equalsIgnoreCase(value.trim())`，**大小写不敏感、自动去空格**，所以 `ZZJS_HTTP`、` zzjs_http ` 都能命中。
- 不匹配任何枚举 → `CAS_NOT_SUPPORT`「不支持的三方系统登录方式」。
- **同一套部署可以同时支持两种登录方式**（PC 端 CAS + 移动端企微 H5），这正是"请求参数驱动"而非"配置驱动"的原因。

> 📌 **历史设计说明（重要，避免被旧资料误导）**
> 本模块曾存在一个 `SsoLoginProperties` 类（读取 Nacos 的 `custom.company` 键，默认 `zzjs_http`），意图是"由配置决定登录方式"。但它**从未被任何代码调用**（`getLoginType()` 零调用方），且 Nacos 里也从未配置过 `custom.company`——因为 `@Value` 带了默认值，所以它一直是"静默死代码"。
> 已于 **2026-10-13 删除**，同时清理了 5 处宣称"依据 `custom.company` 配置分派"的注释。
> 如果你在其它分支、旧文档或老同事口中听到 `custom.company`，那是历史残留，**不是当前设计**。

---

## 5. 链路一：证网 CAS 登录（`zzjs_http`）

### 5.1 时序图

```mermaid
sequenceDiagram
    participant U as 用户浏览器
    participant FE as 前端 SsoLogin.vue
    participant API as koca-authcenter
    participant CAS as 证网 CAS
    participant DB as 本系统用户库

    U->>FE: 访问任意页面（无 Token）
    FE->>CAS: 跳转 /urms/cas/login?service=<origin>/#/sso-login
    CAS-->>FE: 回跳 #/sso-login?ticket=ST-xxx
    FE->>API: GET /externalSystem/sso_login?credential=ST-xxx&loginType=zzjs_http
    API->>CAS: GET {zzjs.zzjs_http.url}ST-xxx
    CAS-->>API: JSON {serviceResponse:{authenticationSuccess:{user,attributes}}}
    API->>DB: getInfoByUserNo(account → id → user)
    DB-->>API: 本地用户
    API-->>FE: {status:0, token, user, userId, account}
    FE->>FE: setJWT + sessionStorage/localStorage
```

### 5.2 逐步说明（`ZzjsHttpSsoLoginServiceImpl.login()`）

| # | 步骤 | 方法 | 失败错误码 |
|---|---|---|---|
| 1 | 校验 ticket 非空 | `validateTicket` | `CAS_INVALID_PARAM` |
| 2 | 调证网 CAS 换票 | `ZzjsHttpCasClient.validateTicket` | `CAS_INVALID_PARAM` / `CAS_CONNECT_ERROR` / `ZZJS_HTTP_TICKET_CHECK_FAIL` |
| 3 | 取 `serviceResponse.authenticationSuccess` | `getAuthenticationSuccess` | `ZZJS_HTTP_TICKET_CHECK_FAIL` |
| 4 | 取 `user` / `attributes.id` / `attributes.account`（trimToNull），三者全空即失败 | 内联 | `ZZJS_HTTP_TICKET_CHECK_FAIL`「证网 CAS 返回的用户标识为空」 |
| 5 | 校验证网侧账号状态 | `validateExternalUserStatus` | `ZHONGXINJIANTOU_USER_STATUS_LOCK`（锁定）/ `..._CANCEL`（禁用） |
| 6 | 匹配本地用户 | `findLocalUser` | `KOCA_SYSTEM_CHECK_FAIL` |
| 7 | 判断本地用户状态 | `validateLocalUserStatus` / `isNormalLocalUser` | 非 `0` 状态进入游客模式 |
| 8 | 生成 Token 并组装响应 | `createToken` | 游客模式不查询角色集合 |

### 5.3 关键实现细节（改代码前必读）

**① HTTP 客户端（`ZzjsHttpCasClient`）**

- 使用 JDK 17 `java.net.http.HttpClient`，**静态单例**（线程安全，避免每次登录重建），协议固定 `HTTP_1_1`。
- 连接超时 10s、单次请求超时 10s；请求头 `Accept: application/json`。
- 响应要求：状态码 2xx **且** body 非空，否则 `ZZJS_HTTP_TICKET_CHECK_FAIL`。
- `InterruptedException` 会 `Thread.currentThread().interrupt()` 后抛 `CAS_CONNECT_ERROR`（保留中断标志，别改成吞掉）。

**② URL 拼接方式（脆弱点，务必知晓）**

```java
return serviceValidateUrl + URLEncoder.encode(ticket, StandardCharsets.UTF_8);
```

配置值必须**自带 `?ticket=` 结尾**，代码只做无脑追加。若运维配成 `.../serviceValidate`（漏了 `?ticket=`），ticket 会被拼进路径，表现为 404 或非 JSON → `ZZJS_HTTP_TICKET_CHECK_FAIL`。**建议后续用 `UriComponentsBuilder` 重构。**

**③ 证网返回的是 JSON，不是 XML**

CAS 协议通常返回 XML，但中证技术这个接口返回 JSON，因此 model 包用 Jackson 直接反序列化，**没有任何 XML 解析代码**。若对接方变更格式，这里会先炸。

**④ 失败原因会被丢弃（排障难点）**

代码只判断 `authenticationSuccess` 是否存在，**完全没读 CAS 常返回的 `authenticationFailure`（含 code / message）**。所以线上 ticket 无效时只能看到笼统的「证网票据校验失败」。若排障困难，建议补上 `authenticationFailure` 的解析并打到日志里。

**⑤ 本地用户匹配策略（有误配风险）**

```java
String[] candidates = {account, userId, user};   // 顺序固定，首个命中即返回
```

- 依次用三个候选值调 `userBaseInfoDao.getInfoByUserNo()`，命中即停。
- 目的：兼容证网不同环境返回字段不一致（有的只给 `user`，有的给完整 `attributes`）。
- ⚠️ **风险**：不记录命中的是哪一个标识。若证网的 `account` 恰好等于本地另一个无关用户的 `userNo`，会发生**顶替登录**。建议至少加日志记录命中来源。

**⑥ Token 生成（两条链路完全一致）**

```java
Set<AuthRole> roleSet = userInfoService.getRoleSet(userInfo.getUserNo());
UserOrgInfoResultVo userOrgInfo = userOrgInfoDao.getVoByUserNo(userInfo.getUserNo());
TrustedPrincipal principal = TrustedPrincipalCovertUtils.covert(userInfo, userOrgInfo, roleSet, new ArrayList<>());
return tokenAuthHandlerDelegate.createToken(principal);
```

`new ArrayList<>()` 这一位（第 4 个参数）两条链路都传空集合，改动前先确认它在框架里的语义（通常是扩展属性/数据权限）。

---

## 6. 链路二：企业微信 H5 登录（`zzjs_we_chat`）

> ⚠️ **企业微信 H5 承载页面不在本仓库**（本仓库只有 `webapp` 这个 PC 端工程）。接手后需向对接方索取该页面的代码或其调用方式，确认它调 `sso_login` 时传的参数名。

> 📌 **2026-10-30 当前实现变更**：企微登录已改为“外部身份绑定表 + 内部生成 `userNo` + 未绑定用户自动开户”。
> 下方 6.1～6.4 保留为改造前的历史链路说明；当前流程以 6.5 为准。
> `UserId` 统一 `trim + lowercase`；绑定表为 `tsgz_user_external_identity`；自动开户默认开启。

### 6.1 时序图

```mermaid
sequenceDiagram
    participant H5 as 企微内置 H5 页面（不在本仓库）
    participant API as koca-authcenter
    participant Redis as Redis
    participant WX as 企微网关 zx.csits.org.cn
    participant DB as 本系统用户库

    H5->>API: GET /externalSystem/sso_login?credential=<code>&loginType=zzjs_we_chat
    API->>Redis: GET system:zzjs:access_token
    alt 缓存未命中
        API->>WX: GET {access-token-url}?corpid=..&corpsecret=..
        WX-->>API: {access_token, expires_in}
        API->>Redis: SET system:zzjs:access_token (TTL = expires_in-300)
    end
    API->>WX: GET {user-information-url}?access_token=..&code=..
    WX-->>API: {UserId}
    API->>DB: getInfoByUserNo(UserId)
    DB-->>API: 本地用户
    API-->>H5: {status:0, token, userId, code}
```

### 6.2 逐步说明（`ZzjsWeChatSsoLoginServiceImpl.login()`）

| # | 步骤 | 方法 | 失败错误码 |
|---|---|---|---|
| 1 | 校验 code 非空 | `validateCode` | `CAS_INVALID_PARAM` |
| 2 | 取 access_token（先 Redis，未命中再调接口） | `ZzjsWeChatClient.getAccessToken` | `CAS_INVALID_PARAM` / `CAS_CONNECT_ERROR` / `CAS_TOKEN_CHECK_FAIL` |
| 3 | 用 access_token + code 换 UserId | `ZzjsWeChatClient.getUserInfo` | `CAS_INVALID_PARAM` / `CAS_CONNECT_ERROR` / `CAS_TOKEN_CHECK_FAIL` |
| 4 | 用 UserId 查本地用户（**一一对应**，不试其他候选） | `findLocalUser` | `KOCA_SYSTEM_CHECK_FAIL` |
| 5 | 判断本地用户状态 | `validateLocalUserStatus` / `isNormalLocalUser` | 非 `0` 状态进入游客模式 |
| 6 | 生成 Token 并组装响应 | `createToken` | 游客模式不查询角色集合 |

### 6.3 access_token 缓存策略（`ZzjsWeChatClient`）

- Redis key 固定为 **`system:zzjs:access_token`**，只存不返前端。
- 缓存未命中才调企微接口，成功后：

```java
long cacheSeconds = expiresIn > 300 ? expiresIn - 300 : expiresIn;
if (cacheSeconds > 0) { /* 写入 Redis */ }
```

- 提前 300 秒过期，避免用到临近失效的 token。
- ⚠️ **两个已知不足**：① 无分布式锁，多实例并发首登会重复拉取（企微侧可能限流）；② `expires_in <= 300` 时**不写缓存**，该场景下每次登录都要重新调接口。

### 6.4 字段映射（易踩坑，已用注解显式固定）

```java
@JsonProperty("access_token") private String accessToken;   // 企微是下划线
@JsonProperty("expires_in")   private Long   expiresIn;
@JsonProperty("UserId")       private String userId;        // 企微是大写开头！
```

之所以显式写 `@JsonProperty` 而不是靠 Jackson 宽松匹配，就是为了避开这些大小写/下划线差异。**改动这些 model 时不要删注解。**

企微接口的成败判断统一是 `errcode == 0`（`hasError()` 里 `errorCode != null && errorCode != 0`）。

### 6.5 当前自动开户链路（2026-10-30）

```text
H5 code
  → gettoken 获取 access_token
  → getuserinfo 获取 UserId
  → UserId trim + lowercase
  → user/get 获取成员详情和 status
  → status 必须为 1
  → 查询 tsgz_user_external_identity
     ├─ 已绑定：加载本地用户，校验本地状态，刷新企微资料
     └─ 未绑定：
         ├─ auto-provision-enabled=false：拒绝登录
         └─ auto-provision-enabled=true：事务内创建用户并写绑定
  → 组装 TrustedPrincipal（无角色、无组织也可）
  → 生成 Token
```

自动开户字段约定：

| 字段 | 值 |
|---|---|
| `user_no` | `WX_<ULID>`，29 位 |
| `user_type` | `0` 个人 |
| `user_code` | `wechat` |
| `id_type` | `99` 外部账号 |
| `id_code` | `1` |
| `user_status` | `0` 正常 |

- 姓名缺失或超长时生成 `企微_<UserId哈希前8位>` 或 `姓名前20字符_<哈希前8位>`。
- 手机号、邮箱有效时写入，异常值跳过，不阻断已有用户登录。
- 企微头像地址是第三方 URL，不能直接写入 `user_icon`（该字段保存本地头像文件编码）；当前不自动同步企微头像，避免头像下载接口按本地文件读取时报错。
- 自动开户用户暂不写 `koca_user_role_info` 和 `koca_user_org_info`，菜单为空。
- 已绑定本地用户不存在时拒绝登录。注销、冻结、锁定等非 `0` 状态允许登录，但以游客模式返回空菜单。
- 并发首次登录通过绑定表唯一键兜底；冲突事务整体回滚后重新查询绑定。

---

## 7. 配置清单（Nacos）

### 7.1 本模块用到的键（共 7 个）

| 配置键 | 消费者 | 用途 | 默认值 |
|---|---|---|---|
| `zzjs.zzjs_http.url` | `ZzjsHttpSsoLoginProperties` | 证网 CAS serviceValidate 完整地址，**必须以 `?ticket=` 结尾** | 空 → 抛「未配置中证技术证网 CAS serviceValidate 地址」 |
| `zzjs.request-param.corpid` | `ZzjsWeChatSsoLoginProperties` | 企微 CorpId | 空 |
| `zzjs.request-param.corpsecret` | 同上 | 企微 CorpSecret | 空 |
| `zzjs.request-param.access-token-url` | 同上 | 获取 access_token 的地址 | 空 |
| `zzjs.request-param.user-information-url` | 同上 | 用 access_token + code 换用户信息的地址 | 空 |

> ⚠️ **层级陷阱（本模块历史上最严重的配置 bug）**：这些键**全部嵌套在 `zzjs:` 节点下面**，即完整键名是 `zzjs.zzjs_http.url`（`zzjs` 出现两次）。早期代码写的是 `${zzjs.http_login.url}`、`${zzjs.wechat.request-param.*}`，**四个企微配置和 CAS 地址全部取不到值**，登录必然失败。现已修正为 `${zzjs.zzjs_http.url:}` 与 `${zzjs.request-param.*:}`。**改配置或改代码时请以完整键名为准。**

> ⚠️ 企业微信 4 项配置**故意都留空默认值**——这样在只用 CAS 登录的环境下，缺少企微配置也不会导致应用启动失败。只有真正走到 `zzjs_we_chat` 链路时才会校验完整性（`validateAccessTokenConfig`）。

### 7.2 同一配置文件里、**但不属于本模块**的键

| 配置键 | 说明 |
|---|---|
| `zzjs.external-system.auth-url-prefix` | Java 侧**全仓库无消费方**（疑似前端 / 网关使用，或历史遗留）。值形如 `http://192.168.72.113:3100/it-authcenter/auth` |
| `zzjs.data-report.sync.*` | 数据填报模块（`koca-server-situation`）使用，与本模块无关 |

### 7.3 配置模板

```yaml
zzjs:
  # 智联讯内嵌登录（企微）
  request-param:
    corpid: AgentId1000161          # ⚠️ 形态可疑，见第 13 章待确认事项
    corpsecret: <见 Nacos，勿写入代码库>
    access-token-url: https://zx.csits.org.cn/cgi-bin/gettoken
    user-information-url: https://zx.csits.org.cn/cgi-bin/user/getuserinfo
    # 可选；为空时从 user-information-url 自动推导 /cgi-bin/user/get
    user-detail-url: https://zx.csits.org.cn/cgi-bin/user/get
    auto-provision-enabled: true
  # http 接口登录（证网 CAS）
  zzjs_http:
    url: http://zneris-aknewsim.csrc.gov.cn/cas/serviceValidate?ticket=   # ⚠️ 疑似缺 /urms，见第 13 章
```

### 7.4 启动期 vs 运行期校验

| 时机 | 行为 |
|---|---|
| 应用启动 | 所有 `@Value` 都带默认值（空串），**配置缺失不会启动失败**——问题只会在调用接口时暴露 |
| 调用 CAS 接口 | 校验 `zzjs.zzjs_http.url` 是否为空 |
| 调用企微接口 | 校验 corpid / corpsecret / access-token-url / user-information-url 是否为空 |
| 企微自动开户 | `auto-provision-enabled` 默认 `true`；成员详情地址为空时从 user-information-url 推导 |

> 排查思路：**"接口报配置类错误"优先怀疑 Nacos 键名层级，而不是代码。**

---

## 8. 前端调用链（`server/webapp`）

### 8.1 涉及文件

| 文件 | 职责 |
|---|---|
| `src/projects/sso/zzjsHttpSso.ts` | ★ 核心：开关判断、CAS 跳转、Ticket 解析与清理、路由守卫、防循环恢复 |
| `src/projects/sso/SsoLogin.vue` | `/sso-login` 页面：拿 ticket → 调换票接口 → 存 Token → 跳目标页 |
| `src/projects/sso/SsoLogout.vue` | `/sso-logout` 页面：**目前只跳回 `/login`**（注释写明 CAS 退出地址尚未提供） |
| `src/router/routes/sso.ts` | 注册 `/sso-login`、`/sso-logout` 路由（`hideMenu: true`） |
| `src/main.ts` | 启动时先做一次 CAS 跳转/守卫注册（`start()` 内） |
| `package.json`、`.env.production` | 构建脚本与默认环境变量；各命令作用见 8.2 |

### 8.2 开关与构建命令（最容易搞错的地方）

```ts
// zzjsHttpSso.ts
export const isZzjsHttpSsoEnabled =
  import.meta.env.VITE_APP_SYSTEM === "zzjs_http" &&
  import.meta.env.VITE_ZZJS_HTTP_SSO_ENABLE === "true";
```

两个变量**必须同时满足**。仓库的 `.env.*` 文件里：

- `VITE_APP_SYSTEM` **没有任何 .env 文件定义**，只能由构建命令注入；
- `.env.production` 里 `VITE_ZZJS_HTTP_SSO_ENABLE=false`。
- `.env.production` 中的 `VITE_ZZJS_HTTP_CAS_LOGIN_URL` 是证网登录地址；变更环境时须同时核对 CAS 允许的 `service` 回调地址。

所以构建命令是决定性的（package.json）：

| 命令 | 用途 | CAS 自动跳转 |
|---|---|---|
| `pnpm build` | 通用生产构建，使用 `.env.production` 默认值 | 关闭 |
| `pnpm build:test` | 测试模式构建（`vite build --mode test`） | 未注入 CAS 开关，关闭 |
| `pnpm build:zzjs_http` | 证网环境构建，只注入 `VITE_APP_SYSTEM=zzjs_http` | 关闭；未注入 `VITE_ZZJS_HTTP_SSO_ENABLE=true` |
| `pnpm build:zzjs_http:sso` | 证网环境 SSO 构建，同时注入 `VITE_APP_SYSTEM=zzjs_http` 与 `VITE_ZZJS_HTTP_SSO_ENABLE=true` | 开启 |

企业微信前端交接完成后，应新增对应的构建命令并写明注入的环境变量；现有命令没有企微专用打包方式。

> 命令行（cross-env）传入的环境变量优先级高于 `.env` 文件，所以 `build:zzjs_http:sso` 能覆盖 `.env.production` 里的 `false`。
> **打包发版前先确认用的是哪个命令**，用错了会表现为"登录页直接进不去/不跳转"。

CAS 登录入口地址：

```ts
const ZZJS_HTTP_CAS_LOGIN_URL =
  import.meta.env.VITE_ZZJS_HTTP_CAS_LOGIN_URL ||
  "http://zneris-aknewsim.csrc.gov.cn/urms/cas/login";
```

### 8.3 完整流程

1. `main.ts` 启动：`shouldRedirectToZzjsHttpCas(初始路径)` 为真 → `redirectToZzjsHttpCas()` 直接跳证网，不再渲染应用。
2. 跳转时把回跳地址存进 `sessionStorage` 的 `ZZJS_HTTP_SSO_REDIRECT`，`service` 取 `${origin}${pathname}#/sso-login`（**注意是 hash 路由**）。
3. 证网认证后回跳 `#/sso-login?ticket=ST-xxx`。
4. `SsoLogin.vue` 的 `onMounted`：
   - `getZzjsHttpCasTicket()` 从 `location.search` 或 hash query 里取 ticket；
   - 没有 ticket → 尝试 `restartZzjsHttpSso()` 再跳一次，仍失败则显示"进入普通登录"按钮；
   - 有 ticket → `$http.get(getApiPrefix.value.AUTHCENTER_URL_PREFIX + "externalSystem/sso_login", { credential: ticket, loginType: "zzjs_http" })`；
   - 取回 token → `setJWT(token)` + `setSessionStorage("token", token, false)` + `setLocalStorage("token", token, false)`；
   - 清理 URL 里的 ticket、清理恢复标记，跳到 `consumeZzjsHttpSsoRedirect()` 解析出的目标页（附加 `token` 与 `loginType: "sso"` 参数）。
5. 失败：清 ticket → 尝试重启 SSO（仅一次）→ 仍失败则提示"统一认证失败，请重试或使用普通登录"。

`getResponseToken()` 兼容从 `body.token`、`data.body.token`、`data.token`、`token` 四种响应形态取值；取不到 Token 就按换票失败处理。目标页使用 `router.resolve()` 解析已保存的站内路由，跳转时附带 `token` 和 `loginType=sso`，这是当前框架的 SSO 回跳约定。

### 8.4 三个保护机制（不要随手上删）

| 机制 | 实现 | 作用 |
|---|---|---|
| 不重复换票 | URL 里的 ticket 用 `history.replaceState` 抹掉 | 防止刷新页面重复消费 ticket |
| 防死循环 | `ZZJS_HTTP_SSO_RECOVERY` 标记，同一会话只自动重试一次 | 防止证网 ↔ 应用来回跳转 |
| 不发散跳转 | iframe 内（`window.self !== window.top`）、已有 Token、已在 `/login`、已带 ticket 时都不跳 | 避免嵌入场景与登录页被劫持 |

> 接口前缀 `getApiPrefix.value.AUTHCENTER_URL_PREFIX` 由框架（`@szkingdom.koca/template`）注入，本项目**未在源码中覆写**。它的实际取值来源需向运维确认（Nacos 里的 `zzjs.external-system.auth-url-prefix` 形态与之相似，但 Java 侧无消费方，二者是否同源未确认）。

### 8.5 前端部署与联调交接

1. 在 `server/webapp` 执行 `pnpm build:zzjs_http:sso`，部署该命令生成的产物。`pnpm build:zzjs_http` 只设置系统标识，不会打开 CAS 自动跳转。
2. 确认部署环境的 `VITE_ZZJS_HTTP_CAS_LOGIN_URL` 指向正确的 CAS 登录入口；让证网登记 `${页面 origin}${页面 pathname}#/sso-login` 作为 `service` 回调地址。该地址由前端运行时拼接，域名和部署路径变化都会改变它。
3. 确认运行时 `JWT_TOKEN_ENABLE` 开启、`AUTHCENTER_URL_PREFIX` 指向可用的认证中心接口，且 `externalSystem/sso_login` 允许未登录调用；后端换票请求参数为 `credential=<三方凭据>`、`loginType=<当前环境对应的登录方式>`。证网 CAS 对应 `zzjs_http`，企微 H5 对应 `zzjs_we_chat`。当前前端 `SsoLogin.vue` 仅实现证网 CAS，调用时固定传 `zzjs_http`；企微前端接入时须按环境切换，不能复用该固定值。
4. 浏览器无本地 Token 时访问业务页，检查 Network：先跳 CAS，再携 ticket 回 `/sso-login`，调用换票接口，最后回到原业务页。刷新后确认不会重复消费 ticket；失败时确认最多自动重试一次并可进入普通登录。

**当前前端边界**：`SsoLogout.vue` 只跳 `/login`，未调用 CAS 登出接口。企微 H5 的 `code` 获取、回调及对应打包命令待企微前端交接后补充。

---

## 9. 错误码对照表

定义在 `ZzjsHttpSsoErrorCode`。**注意：`code` 沿用原统一登录流程的历史值（含 `ZHONGXINJIANTOU_*` 前缀），不要为了"好看"改动，否则前端适配会断。**

| 枚举 | 对外 code | 触发场景 |
|---|---|---|
| `INVALID_PARAMETER` | `CAS_INVALID_PARAM` | ticket/code 为空、未传 `loginType`、CAS 地址未配置、企微配置不完整、企微用户信息地址未配置、请求 URL 非法 |
| `CAS_CONNECT_ERROR` | `CAS_CONNECT_ERROR` | CAS 或企微 HTTP 连接失败、超时、线程被中断 |
| `WE_CHAT_TOKEN_CHECK_FAILED` | `CAS_TOKEN_CHECK_FAIL` | 企微 access_token / 用户信息接口失败（非 2xx、body 空、JSON 错、errcode≠0、access_token 或 UserId 为空） |
| `TICKET_CHECK_FAILED` | `ZZJS_HTTP_TICKET_CHECK_FAIL` | 证网票据校验失败（非 2xx、body 空、JSON 错、无 `authenticationSuccess`、用户标识全空） |
| `UNSUPPORTED_LOGIN_TYPE` | `CAS_NOT_SUPPORT` | `loginType` 不匹配任何枚举 |
| `EXTERNAL_USER_LOCKED` | `ZHONGXINJIANTOU_USER_STATUS_LOCK` | 证网 `accountLocked=T` |
| `LOCAL_USER_LOCKED` | `ZHONGXINJIANTOU_USER_STATUS_LOCK` | 兼容保留错误码；当前 SSO 本地锁定用户进入游客模式 |
| `EXTERNAL_USER_DISABLED` | `ZHONGXINJIANTOU_USER_STATUS_CANCEL` | 证网 `accountEnabled=F` |
| `LOCAL_USER_CANCELLED` | `ZHONGXINJIANTOU_USER_STATUS_CANCEL` | 兼容保留错误码；当前 SSO 本地注销用户进入游客模式 |
| `LOCAL_USER_FROZEN` | `ZHONGXINJIANTOU_USER_STATUS_FREEZE` | 兼容保留错误码；当前 SSO 本地冻结用户进入游客模式 |
| `LOCAL_USER_NOT_FOUND` | `KOCA_SYSTEM_CHECK_FAIL` | 三方用户匹配不到本系统用户 |

> ⚠️ **已知设计缺陷**：`EXTERNAL_USER_LOCKED` 与 `LOCAL_USER_LOCKED` **共用同一个 code**，`EXTERNAL_USER_DISABLED` 与 `LOCAL_USER_CANCELLED` **也共用**。也就是说**前端无法区分是证网侧拒绝还是本系统侧拒绝**（只能靠 message 文案）。看着像刻意保持与原统一登录流程兼容，但**没有注释说明**，后续维护容易误判。若产品要求区分，需要新增独立 code —— 这属于**对外契约变更**，要同步前端与联调方。
>
> ⚠️ `CAS_INVALID_PARAM` 一码承载 6 种场景，排障时**必须结合 message 文案**判断根因。

---

## 10. 用户匹配规则（对齐口径，联调必谈）

| 链路 | 匹配键 | 顺序 | 说明 |
|---|---|---|---|
| 证网 CAS | `account` → `id` → `user` | 依次尝试，首个命中即停 | 历史实现，待证网接口契约确认后调整 |
| 企微 H5 | `tsgz_user_external_identity.external_user_id` | 唯一 | `UserId` 先 `trim + lowercase`；未绑定时按开关自动开户，不再匹配 `userNo` |

本地状态处理（两条链路一致，`UserConstant`）：

- `USER_STATUS_NORMAL`（`0`）→ 查询角色并按正常用户登录
- 其他状态 → 允许登录，跳过角色查询并按游客模式返回

> 企微链路已有全局开关 `zzjs.request-param.auto-provision-enabled`：关闭后仅禁止新用户自动开户，已有绑定仍可登录；当前没有部门白名单。

---

## 11. 交接前已修复的问题（2026-10-13）

以下 3 个问题曾经导致**登录必现失败**，已修复。接手后如果发现环境仍失败，请先确认部署的是修复后的版本。

| # | 问题 | 修复内容 |
|---|---|---|
| 1 | Controller 绑定参数名为 `service`，前端实际传 `loginType` → 服务端取到 null，直接抛「未配置三方系统登录方式」 | 参数改为 `@RequestParam(value = "loginType", required = false)` |
| 2 | CAS 地址配置键写错：代码读 `${zzjs.http_login.url}`，Nacos 实际是 `zzjs.zzjs_http.url` | 改为 `${zzjs.zzjs_http.url:}`（javadoc 同步更正） |
| 3 | 企微配置键写错：代码读 `${zzjs.wechat.request-param.*}`，Nacos 实际是 `${zzjs.request-param.*}`（4 个值全空） | 4 处全部改为 `${zzjs.request-param.*:}` |

同时清理：删除从未被使用的 `SsoLoginProperties`（`custom.company`）及 5 处错误注释（详见第 4 章历史说明）。

---

## 12. 已知问题与风险清单（待处理）

按优先级排列。**均为只读分析结论，代码未改动**，请接手人评估后决定。

### 12.1 功能遗留

| # | 问题 | 位置 | 影响 |
|---|---|---|---|
| 1 | **注销/单点登出未实现** | `SsoLogout.vue` | 用户退出只清本系统 Token，证网 CAS 会话仍在，重新访问会被静默重新登录。需向证网索取 logout 地址 |
| 2 | 返回对象部分字段恒为 null | `ZzjsWeChatSsoLoginServiceImpl` | 企微链路 `user`/`account` 恒为 null，配合 `NON_NULL` 会直接从 JSON 消失。前端若依赖固定结构需注意 |
| 3 | CAS 失败原因被丢弃 | `ZzjsHttpSsoLoginServiceImpl.getAuthenticationSuccess` | 不读 `authenticationFailure`，线上票据无效时无有效信息 |
| 4 | 两条链路返回值结构不同 | `SsoLoginResponse` | CAS 有 `user`/`account` 无 `code`；企微相反。调用方需按 `loginType` 分别处理 |

### 12.2 健壮性

| # | 问题 | 位置 | 建议 |
|---|---|---|---|
| 5 | URL 全靠字符串硬拼，隐式要求配置以 `?ticket=` 结尾 | `ZzjsHttpCasClient.buildValidateUrl`、`ZzjsWeChatClient` | 改用 `UriComponentsBuilder` 构造 |
| 6 | 本地用户匹配可能错配 | `ZzjsHttpSsoLoginServiceImpl.findLocalUser` | 记录命中的标识来源，或收紧匹配策略 |
| 7 | access_token 缓存无分布式锁；`expires_in<=300` 时不缓存 | `ZzjsWeChatClient` | 加 Redis 锁或本地单飞（single-flight） |
| 8 | ticket 非空校验重复三次 | Service / Client / Controller | 精简为一处，提示信息统一 |
| 9 | `CAS_INVALID_PARAM` 一码多用 | `ZzjsHttpSsoErrorCode` | 拆分错误码（涉及对外契约，需联调） |
| 10 | 异常类/错误码枚举名带 `Http` 却被企微复用 | `ZzjsHttpSsoErrorCode` / `ZzjsHttpSsoLoginException` | 重命名（影响面大，可加注释缓解） |
| 11 | 配置缺失不报错，只在调用时暴露 | 所有 `Properties` | 可加启动期校验（但会牺牲"多环境共用配置"的灵活性，需权衡） |

### 12.3 代码卫生（低风险）

| # | 问题 | 位置 |
|---|---|---|
| 12 | `@Parameter(description = "跳转地址，部分登录方式使用")` 与参数名 `loginType` 不符 | `SsoLoginController`（当前第 54 行） |
| 13 | javadoc「`{@code service}` 参数为兼容统一三方登录接口保留…」已失效（Controller 不再绑 `service`） | `SsoLoginServiceImpl`（当前第 45–46 行） |

> 12、13 属于同一类"注释与实现脱节"问题，改动无风险，可顺手清理。

---

## 13. 待确认事项（依赖外部信息）

| # | 事项 | 当前证据 | 需要谁确认 |
|---|---|---|---|
| 1 | **CAS 校验地址疑似缺 `/urms`** | Nacos 值 `.../cas/serviceValidate?ticket=`；前端 CAS 入口是 `.../urms/cas/login`；代码 javadoc 示例是 `.../urms/cas/serviceValidate?ticket=`。两个独立旁证都指向带 `/urms` | 证网对接人 / 运维 |
| 2 | **`corpid: AgentId1000161` 形态可疑** | 企微官方 CorpId 形如 `ww`/`wx` 开头，`AgentId1000161` 更像应用 AgentId。但 gettoken 走的是 `zx.csits.org.cn` 代理网关（非企微官方域名），也可能是网关自定义约定 | 对接方 |
| 3 | **企微 H5 页面不在本仓库** | 本仓库仅有 PC 端 `webapp` | 对接方（索取页面代码/调用方式，确认它传的 `loginType` 值） |
| 4 | **`sso_login` 是否已加入匿名白名单** | 本仓库无白名单配置类，实际由 Nacos `auth.yml` / 网关控制 | 运维 |
| 5 | **接口前缀 `AUTHCENTER_URL_PREFIX` 的实际取值来源** | 框架注入，源码未覆写；Nacos 有形态相似的 `zzjs.external-system.auth-url-prefix` | 运维 |
| 6 | **`corpsecret` 明文存放在配置中心** | 建议纳入密钥管理（KMS / 加密配置） | 安全负责人 |

---

## 14. 故障排查手册

| 现象 / 错误码 | 最可能的原因 | 排查步骤 |
|---|---|---|
| `CAS_INVALID_PARAM`「未配置三方系统登录方式」 | 前端没传 `loginType`（或调用方还在传旧参数名 `service`） | 抓包看请求参数 |
| `CAS_INVALID_PARAM`「未配置中证技术证网 CAS serviceValidate 地址」 | Nacos 键名层级错（写成 `zzjs_http.url` 而非 `zzjs.zzjs_http.url`） | 到 Nacos `custom-config.yml` 核对完整键名 |
| `CAS_INVALID_PARAM`「中证技术企业微信 access_token 配置不完整」 | 企微 4 项配置键名错 / 未配 | 同上，核对 `zzjs.request-param.*` |
| `ZZJS_HTTP_TICKET_CHECK_FAIL` | ① 校验地址缺 `/urms` ② 地址未以 `?ticket=` 结尾 ③ ticket 已过期/重复消费 ④ 证网返回非 JSON | ① 核对地址 ② 手动 curl 该地址看返回 ③ 看前端是否重复换票 ④ 确认证网返回格式 |
| `CAS_CONNECT_ERROR` | 网络不通 / 超时（10s）/ 证网服务不可用 | 从应用服务器 `curl -v` 证网地址；确认是否需加白名单/代理 |
| `CAS_TOKEN_CHECK_FAIL` | 企微 access_token 或用户信息接口异常 | ① 查 Redis `system:zzjs:access_token` 是否存在 ② 手动 curl gettoken 与 getuserinfo ③ 看 `errcode`/`errmsg` 日志 |
| `KOCA_SYSTEM_CHECK_FAIL` | 证网历史链路用户在本地不存在 | 核对 CAS 候选标识；企微链路已改为绑定表，不再返回该错误 |
| `WE_CHAT_USER_DETAIL_FAIL` | 企微 `user/get` 失败或返回异常 | 检查 `user-detail-url`、access_token、应用通讯录权限和成员可见范围 |
| `WE_CHAT_USER_UNAVAILABLE` | 企微成员未激活、已禁用、未关注或已退出企业 | 查 `user/get` 的 `status`，只允许 `1` |
| `WE_CHAT_AUTO_PROVISION_DISABLED` | 未绑定用户首次登录但自动开户已关闭 | 检查 `zzjs.request-param.auto-provision-enabled` |
| `WE_CHAT_BINDING_CONFLICT` | 绑定冲突、绑定失效或并发开户未收敛 | 查 `tsgz_user_external_identity` 的 `binding_status` 和唯一键 |
| `WE_CHAT_LOCAL_USER_INVALID` | 绑定指向的本地用户不存在 | 核对 `local_user_no` |
| `ZHONGXINJIANTOU_USER_STATUS_LOCK/CANCEL/FREEZE` | 当前 SSO 本地非正常状态不再返回这些错误码 | 若仍出现，检查是否为证网侧锁定/禁用或其他登录链路 |
| 前端不跳转 CAS | 构建命令用错（未用 `build:zzjs_http:sso`） | 检查构建产物中的 `VITE_APP_SYSTEM` / `VITE_ZZJS_HTTP_SSO_ENABLE` |
| 前端来回跳转 | 换票持续失败 | 看浏览器控制台与 Network；确认 `ZZJS_HTTP_SSO_RECOVERY` 是否已置为 `true`（防循环生效） |
| 登录成功后接口仍 401 | Token 未正确写入 | 检查 `setJWT` / sessionStorage / localStorage 的 `token`；确认请求头是否带 Token |

**联调自测顺序建议**：① 手动 curl 证网 serviceValidate 拿到 JSON → ② curl `sso_login` 换 Token → ③ 用 Token 调一个受保护接口 → ④ 最后跑前端完整流程。这样能把"证网问题""本服务问题""前端问题"三段切开。

---

## 15. 如何新增第三种登录方式（扩展指南）

框架已经为扩展留好了位置，按 5 步做：

1. **加枚举**：`SsoLoginType` 中新增一项，例如 `MY_SSO("my_sso")`。
2. **加配置类**（如需）：参考 `ZzjsHttpSsoLoginProperties`，`@Value` 记得带空默认值。
3. **加 client**（如需）：参考 `ZzjsHttpCasClient`，用**静态单例 HttpClient** + 10s 超时，把 HTTP 异常统一转成 `ZzjsHttpSsoLoginException`，不要让 JDK 底层异常泄漏到上层。
4. **加 Service 接口 + 实现**：实现类命名 `XxxSsoLoginServiceImpl`，注入到 `SsoLoginServiceImpl`，并**照抄现有的 Token 生成三行**（`getRoleSet` → `coerce` → `createToken`），保证权限上下文一致。
5. **加分派分支**：在 `SsoLoginServiceImpl.ssoLogin()` 里加一个 `if (SsoLoginType.MY_SSO.matches(loginType)) { ... }`。

**新增方法时请一并遵守**：

- 所有对外异常都用 `ZzjsHttpSsoLoginException` + 明确的 message，便于排障。
- 日志用中文、带业务前缀（现有风格：`"中证技术 HTTP CAS SSO 登录开始"`），便于日志检索。
- 用户标识匹配策略要写进 javadoc，且**不要**为了兼容而放宽到"猜用户"。

---

## 16. 交接 Checklist

**环境与权限**

- [ ] Nacos 对应 namespace（`8c5a2fc4-ad29-4f05-998b-0b0cf1343422`）的读写权限
- [ ] Maven 私服 / VPN（本机 `.m2` 需具备 `com.szkingdom.koca:koca-parent:7.0.1`，否则无法编译）
- [ ] JDK 17（代码使用 `java.net.http.HttpClient`）
- [ ] Redis 访问（企微 access_token 缓存 key `system:zzjs:access_token`）
- [ ] 证网 CAS / 企微网关可达（网络白名单）

**代码与配置**

- [ ] 能正确执行 `mvn -pl koca-authcenter compile`
- [ ] 能执行前端 `pnpm build:zzjs_http:sso` 并确认 SSO 开关生效
- [ ] 已核对 Nacos 全量 5 个配置键（含层级）
- [ ] 已知悉第 12、13 章问题清单与待确认事项

**功能验证（联调）**

- [ ] CAS 链路：完整走通一次（含 ticket 换票、Token 存储、跳转目标页）
- [ ] CAS 异常分支：伪造/复用 ticket，确认返回 `ZZJS_HTTP_TICKET_CHECK_FAIL`
- [ ] 本地状态处理：注销/锁定/冻结用户各验证一次，确认进入欢迎页且菜单为空
- [ ] 企微链路：走通一次（待企微 H5 页面到位后）
- [ ] 前端开关：用非 `build:zzjs_http:sso` 构建，确认 SSO 不生效、普通登录可用

---

## 17. 附：关键日志关键字（排障时按这些 grep）

| 日志文本 | 位置 |
|---|---|
| `中证技术 HTTP CAS SSO 登录开始` | `SsoLoginServiceImpl` |
| `中证技术企业微信 H5 SSO 登录开始` | `SsoLoginServiceImpl` |
| `未配置三方系统登录方式，请联系管理员！` | `SsoLoginServiceImpl` |
| `不支持的三方系统登录方式：{}` | `SsoLoginServiceImpl` |
| `中证技术证网 CAS ticket 校验开始` | `ZzjsHttpCasClient` |
| `本系统不存在证网用户，account={}, userId={}, user={}` | `ZzjsHttpSsoLoginServiceImpl` |
| `本系统不存在中证技术企业微信用户，userId={}` | `ZzjsWeChatSsoLoginServiceImpl` |
| `中证技术企业微信获取 access_token 失败，errcode={}, errmsg={}` | `ZzjsWeChatClient` |
| `中证技术企业微信 H5 code 校验失败，errcode={}, errmsg={}` | `ZzjsWeChatClient` |

---

## 18. 变更记录

| 日期 | 变更 | 说明 |
|---|---|---|
| 2026-10-14 | 补充前端交接 | 明确现有打包命令、证网 CAS 回调与联调步骤，以及企微交接后的补充事项 |
| 2026-10-13 | 修正 3 个阻断性配置/参数问题 | Controller 参数名 `service`→`loginType`；`zzjs.zzjs_http.url`；`zzjs.request-param.*` |
| 2026-10-13 | 删除 `SsoLoginProperties`（`custom.company`）及 5 处相关注释 | 该分派机制从未生效，属死代码 |
| 2026-10-13 | 本文档创建 | 交接用 |

---

## 19. 证网 CAS 自动开户改造（2026-11-03）

> 本节为 2026-11-03 追加内容，原有章节保持不变。

### 19.1 改造范围

证网 CAS 登录从“按 `account → id → user` 多候选匹配本地 `userNo`”改为
“外部身份绑定 + 未绑定用户自动开户”。

已确认约束：

- 本次保持证网 CAS 响应解析方式不变。
- 不考虑存量用户迁移。
- 管理员预建账号与证网自动开户账号视为不同账号。
- 即使本地存在 `userNo = attributes.id` 的用户，也不自动复用。
- 管理员如希望某个预建账号支持证网登录，应显式写入外部身份绑定。

### 19.2 外部身份键

| 项目 | 值 |
|---|---|
| `provider` | `zzjs_http` |
| `external_user_id` | 证网 `attributes.id` |
| 字段长度 | `VARCHAR(255)` |
| 规范化规则 | `trim`，保留原始大小写 |
| 缺失处理 | `id` 为空直接拒绝登录，不降级到 `account` 或 `user` |
| 长度限制 | 不超过 255 个字符 |

登录时只按 `provider + external_user_id` 查询
`tsgz_user_external_identity`，再通过 `local_user_no` 查询本地用户。

### 19.3 登录链路

```text
CAS ticket 校验成功
  → 获取 attributes.id
  → 查询 provider=zzjs_http + external_user_id=id 的绑定
     ├─ 有绑定：加载 local_user_no 对应本地用户
     │    → 校验本地用户状态
     │    → 刷新非空资料
     │    → 更新最近登录时间
     └─ 无绑定：
          ├─ auto-provision-enabled=false：拒绝登录
          └─ auto-provision-enabled=true：事务内创建用户并写绑定
  → 生成 Token
```

绑定存在但本地用户不存在时拒绝登录，不自动重建。注销、锁定、冻结等非 `0` 状态继续签发游客 Token。

### 19.4 自动开户字段

| 字段 | 值 |
|---|---|
| `user_no` | `CAS_<26位ULID>`，总长 30 |
| `user_type` | `0` 个人 |
| `user_code` | `zzjs_http` |
| `user_name` | `attributes.name`；缺失或超长时生成 `证网_<id哈希8位>` |
| `mobile_tel` | `attributes.telephone`，非空且合法时写入 |
| `email` | `attributes.email`，非空且合法时写入 |
| `id_type` | `99` 外部账号 |
| `id_code` | `1` |
| `remark` | `中证技术 HTTP CAS 自动开户` |
| 角色/组织 | 不分配 |

### 19.5 配置和错误码

新增独立配置，默认开启：

```yaml
zzjs:
  zzjs_http:
    auto-provision-enabled: true
```

不要复用企业微信的 `zzjs.request-param.auto-provision-enabled`。

新增错误码：

| 枚举 | 对外 code | 场景 |
|---|---|---|
| `ZZJS_HTTP_AUTO_PROVISION_DISABLED` | `ZZJS_HTTP_AUTO_PROVISION_DISABLED` | 无绑定且 CAS 自动开户关闭 |
| `ZZJS_HTTP_BINDING_CONFLICT` | `ZZJS_HTTP_BINDING_CONFLICT` | 绑定失效或并发开户未收敛 |

证网账号状态判定保持原逻辑：仅 `accountLocked=T` 或
`accountEnabled=F` 时拒绝；字段为空或其他值不额外拒绝。

### 19.6 通用开户服务复用

新增通用能力：

- `ZzjsExternalUserProvisioningService`
  - 查询绑定、加载本地用户、校验状态、自动开户、刷新资料、更新登录时间
- `ZzjsExternalUserRegistrationService`
  - 独立事务 Bean，负责创建用户并写绑定
- `ZzjsExternalIdentity`
- `ZzjsExternalIdentityDao`
- `ZzjsExternalUserProfile`
- `ZzjsExternalUserProvisioningPolicy`
- `ZzjsExternalUserNoGenerator`
- `ZzjsExternalUserProfileUtils`

企业微信和证网 CAS 分别通过
`ZzjsWeChatUserProvisioningService`、`ZzjsHttpUserProvisioningService`
提供差异参数并转换各自错误码。企业微信头像地址清理仍由企微策略开启，证网不启用。

### 19.7 已知风险

- 普通登录默认密码行为与企微自动开户一致：KOCA `saveUserInfo()` 会按系统配置
  写入默认密码。本次未增加“仅允许 SSO 登录”限制，后续如有安全要求需单独改造。
- 证网 CAS 响应解析方式本次未调整；若实际返回格式与当前客户端预期不一致，
  仍会在换票解析阶段失败。

### 19.8 备份与验证

备份目录：`webapi/koca-authcenter/backup/20261103/`。

已补充并通过的测试覆盖：

- CAS 仅使用 `attributes.id`
- `id` 为空或超长时拒绝
- CAS 外部账号锁定/禁用
- 无绑定自动开户
- 绑定用户解析和资料刷新
- 绑定失效、本地用户不存在及注销状态
- 并发开户冲突后复用已有绑定
- 自动开户关闭
- 企微适配和登录回归
- 用户号生成器兼容 `WX_`、`CAS_`

### 19.9 本次变更记录

| 日期 | 变更 | 说明 |
|---|---|---|
| 2026-11-03 | 证网 CAS 接入自动开户 | 使用 CAS `attributes.id` 作为外部身份键；抽取企微与 CAS 通用开户服务；新增独立自动开户开关和错误码；保持企微现有行为 |
