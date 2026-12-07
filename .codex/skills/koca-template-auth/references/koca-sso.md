---
name: koca-sso
description: KOCA TEMPLATE 项目中 SSO 单点登录的实现方法，支持 CAS 方式实现单点登录。
---

## 编写指南

KOCA TEMPLATE 支持通过 CAS（Central Authentication Service）方式实现 SSO 单点登录。开启 SSO 后，需要自定义实现 `/sso-login` 和 `/sso-logout` 路由对应页面的逻辑。

### 1. 前置条件

**重要：** 开启 SSO 前必须先保证项目已经打开了 `config.json` 下的 `JWT_TOKEN_ENABLE` 配置或项目支持 JWT 鉴权。

```json
{
  "APP_CONFIG": {
    "APP_SETTINGS": {
      "JWT_TOKEN_ENABLE": true
    }
  }
}
```

### 2. 方式一：通过路由参数实现单点登录

当系统希望可以通过本身的登录页进行登录使用，也能够嵌入其他平台通过 CAS 认证后直接打开使用时，使用这种方式。

#### 实现步骤

**步骤 1：第三方平台打开系统时携带参数**

第三方平台打开系统时，URL 需要携带 `loginType=sso` 参数：

```
http://127.0.0.1:8080/#/?loginType=sso
```

**步骤 2：实现 sso-login 页面逻辑**

如果没有登录信息，系统会跳转到 `/sso-login` 路由，并且携带一个 `redirect` 参数。在 `/sso-login` 页面中，编写自定义逻辑处理当前系统和 CAS 之间的 token 交换以及 token 的鉴权。

**注意：** 通过 koca-cli 创建的项目中，默认提供了 sso-login 的 demo。

**步骤 3：跳转回 redirect**

在获取到 CAS 返回的 token 后，跳转回之前的 redirect，并且携带参数 `loginType=sso&token=${token}`：

```ts
// sso-login 页面示例
const route = useRoute();
const router = useRouter();

// 获取 CAS 返回的 token
const casToken = await getCASToken();

// 跳转回 redirect，携带 token
const redirect = route.query.redirect as string;
router.push(`${redirect}?loginType=sso&token=${casToken}`);
```

#### 登出流程

**方式 1：点击退出系统**

1. 点击 `退出系统`，跳转到 `/sso-logout`
2. 在 `/sso-logout` 页面中处理登出逻辑

**方式 2：请求 401**

1. 请求返回 401，自动跳转到 `/sso-login`
2. 在 `/sso-login` 页面中重新进行 CAS 认证

**方式 3：关闭系统**

点击 `关闭系统`，浏览器页签会被关闭，不会退出系统。

### 3. 方式二：通过系统配置实现单点登录

如果系统只能通过 CAS 单点登录，不再使用本身的登录，通过这种方式，此时访问应用时不再需要 URL 添加 `loginType=sso`。

#### 实现步骤

**步骤 1：设置 `SSO_ENABLE` 为 `true`**

```json
{
  "APP_CONFIG": {
    "APP_SETTINGS": {
      "SSO_ENABLE": true,
      "JWT_TOKEN_ENABLE": true
    }
  }
}
```

**步骤 2：实现 sso-login 页面逻辑**

与方式一相同，需要实现 `/sso-login` 页面的逻辑。

**步骤 3：跳转回 redirect**

**重要：** 从 `sso-login` 页面跳回 `redirect` 时，仍然需要携带 `loginType=sso&token=${token}` 参数。

### 4. 自定义 SSO 路由

sso-login 和 sso-logout 两个页面的路由支持自定义配置，修改这两个路由的 path 方法参考：[重载系统功能配置](/frame/frame/settings/projectSetting-update)

**类型定义：**

```ts
interface AppSettings {
  projectSetting: ProjectConfig;
  // ...
}

interface ProjectConfig {
  pagePath: PagePath;
  // ...
}

interface PagePath {
  SSO_LOGIN: string;   // 默认: "/sso-login"
  SSO_LOGOUT: string;  // 默认: "/sso-logout"
  // ...
}
```

**自定义配置示例：**

```ts
// projectSetting.ts
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  pagePath: {
    SSO_LOGIN: "/custom-sso-login",
    SSO_LOGOUT: "/custom-sso-logout",
  },
};

export default setting;
```

### 5. CAS 单点登录流程图

```
第三方平台 → 系统 URL (loginType=sso) 
    ↓
系统检测未登录 → 跳转到 /sso-login?redirect=原URL
    ↓
sso-login 页面 → 与 CAS 进行 token 交换
    ↓
获取 CAS token → 跳转回 redirect?loginType=sso&token=xxx
    ↓
系统使用 token 进行认证 → 登录成功
```

### 6. 使用场景

- **方式一**：系统既支持自身登录，也支持通过第三方平台 SSO 登录
- **方式二**：系统只能通过 SSO 登录，不允许自身登录

### 7. 注意事项

- **JWT 必须启用**：使用 SSO 前必须先启用 `JWT_TOKEN_ENABLE`
- **sso-logout 页面**：sso 登出后，会进入 sso-logout 页面，逻辑需要自定义
- **Token 传递**：从 sso-login 跳回 redirect 时，必须携带 `loginType=sso&token=${token}` 参数
- **路由自定义**：sso-login 和 sso-logout 路由支持自定义配置
- **OAuth 2.0**：目前仅支持 CAS 方式，OAuth 2.0 方式正在开发中
