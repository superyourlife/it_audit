---
name: tenant-module-setup
description: 租户模块安装和基础配置。MUST 用于在 KOCA TEMPLATE 项目中集成多租户功能。ALWAYS 使用 @szkingdom.koca/cli@4.5.0 创建项目时选择 admin-tenant 模块（^4.6.0）。覆盖框架版本要求（@szkingdom.koca/template 4.6.0 及以上）和基础配置。
---

## 租户模块安装

使用 koca-cli 脚手架创建项目时选择 `admin-tenant` 模块（^4.6.0），租户相关功能集成在该模块内。

### 目录结构

租户模块主要目录结构：

```
src
├── projects
│   └── admin-tenant
│       ├── router/guard
│       │   └── tenantGuard.ts        # 路由守卫
│       ├── settings
│       │   └── projectSetting.ts     # 自定义系统功能设置
│       ├── store
│       │   └── tenant.ts             # 租户状态管理
│       └── views
│           ├── TenantHome.vue        # 租户首页
│           ├── TenantSelect.vue      # 租户选择下拉框
│           ├── TenantManage.vue      # 租户配置
│           ├── TenantRoleManage.vue # 租户角色管理
│           ├── TenantUserManage.vue  # 租户用户管理
│           ├── useTenant.ts          # 租户下拉框组件相关逻辑
│           └── url.config.ts         # 接口配置文件
├── router
│   └── routes
│       └── tenant.ts
├── settings
│   ├── internalConfig.ts             # 暴露给框架的配置
│   └── request.adaptor.ts            # 请求配置
└── main.ts
```

### 基础配置

在 `main.ts` 中配置 `projectSetting` 和 `requestFormatter`：

```typescript
import { bootstrap } from "@szkingdom.koca/template/index";
import { createTenantRouterGuard } from "/@/projects/admin-tenant/router/guard/tenantGuard";
import tenantProjectSetting from "/@/projects/admin-tenant/settings/projectSetting";
import tenantInternalConfig from "./settings/internalConfig";
import { merge } from "lodash-es";

let settings = {};

async function start() {
  settings = merge(settings, {
    projectSetting: tenantProjectSetting,
    requestFormatter: tenantInternalConfig,
  });

  await bootstrap({ messages, app, settings }, async () => {
    // ... 其他配置
    createTenantRouterGuard(router);
    app.mount("#app");
  });
}
```

### 版本要求

租户功能依赖于框架 `@szkingdom.koca/template` **4.6.0 及以上**版本。

### 检查清单

若租户功能未生效，检查以下事项：

1. 框架版本是否满足 4.6.0 及以上
2. `main.ts` 中是否设置了 `projectSetting` 和 `requestFormatter`
3. 是否创建了租户路由守卫 `createTenantRouterGuard(router)`
