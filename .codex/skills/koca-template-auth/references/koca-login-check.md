---
name: koca-login-check
description: KOCA TEMPLATE 项目中免登功能的配置方法，包括系统免登和单个路由页面免登。
---

## 编写指南

KOCA TEMPLATE 支持两种免登场景：系统免登（整个系统无需登录）和单个路由页面免登（特定页面无需登录）。

### 1. 系统免登

当需要开发一个无用户的系统时，可以配置系统免登。

#### 步骤 1：设置 `LOGIN_CHECK: false`

**配置文件路径：** `config/config.json`

```json
{
  "APP_CONFIG": {
    "APP_SETTINGS": {
      "LOGIN_CHECK": false
    }
  }
}
```

#### 步骤 2：取消系统自带的认证请求

取消字典请求和菜单请求等需要认证信息的请求：

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";

async function start() {
  await bootstrap(
    {
      messages,
      app,
      settings: {
        apiSetting: {
          queryDict: "", // 取消字典请求
          queryMenu: "", // 取消菜单请求
        },
      },
    },
    async () => {
      // ...
    }
  );
}

start();
```

**注意事项：** 以上仅做参考，实际开发时，根据项目本身的场景来决定取消或保留请求。

#### 步骤 3：添加静态路由

取消菜单请求后，用户可通过在 `src/router/routes` 下配置静态路由来生成菜单与路由：

```ts
// src/router/routes/index.ts
export default [
  {
    path: "/demo",
    name: "Demo",
    component: () => import("/@/views/demo/index.vue"),
  },
];
```

### 2. 单个路由页面免登

当系统的某一页面不需要登录也可以访问时，可以配置单个路由页面免登。

**配置方式：** 在路由的 `meta` 或 `query` 中设置 `ignoreAuth` 为 `true`

**使用 query 方式：**

```ts
// 路由跳转时
router.push("/admin-basic/UserInfoMange?metaignoreAuth=true");
```

**使用 meta 方式：**

```ts
// src/router/routes/index.ts
export default [
  {
    path: "/public-page",
    name: "PublicPage",
    component: () => import("/@/views/public/index.vue"),
    meta: {
      ignoreAuth: true, // 该页面免登
    },
  },
];
```

### 3. 使用场景

- **系统免登**：
  - 开发无用户系统
  - 演示系统
  - 公开访问的系统

- **单个路由页面免登**：
  - 公开页面（如帮助文档、关于我们）
  - 临时访问页面
  - 不需要权限验证的页面

### 4. 注意事项

- **系统免登**：设置 `LOGIN_CHECK: false` 后，整个系统都不需要登录
- **API 请求**：系统免登时，需要取消需要认证的 API 请求（如字典、菜单等）
- **路由配置**：系统免登时，需要通过静态路由配置菜单和路由
- **单个页面免登**：使用 `ignoreAuth: true` 时，该页面不会进行登录校验，但仍可以访问需要认证的 API（如果已登录）
