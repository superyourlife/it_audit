---
name: tenant-home
description: 租户首页的配置和路由设置。MUST 用于配置租户模式下的首页路由。ALWAYS 在 router/routes/tenant.ts 中定义租户首页路由。覆盖租户首页路由配置和首页切换逻辑。
---

## 租户首页

### 首页切换逻辑

- **租户模式下**（选择了某一租户）：返回首页为租户首页 `/tenantHome`
- **非租户模式下**：返回首页为系统首页 `/home`

### 路由配置

租户首页默认为 `views/TenantHome.vue` 组件，可在 `router/routes/tenant.ts` 中自定义：

```typescript
import type { AppRouteRecordRaw } from "@szkingdom.koca/template/router/types";
import { LAYOUT } from "@szkingdom.koca/template/router/constant";

const adminTenant: AppRouteRecordRaw = {
  path: "/",
  name: "ADMIN-TENANT",
  component: LAYOUT,
  meta: {
    title: "首页",
    hideMenu: true,
  },
  children: [
    {
      path: "tenantHome",
      name: "TenantHome",
      component: () => import("/@/projects/admin-tenant/views/TenantHome.vue"),
      meta: {
        title: "租户首页",
        hideMenu: true,
        hideTab: true,
      },
    }
  ]
};

export default adminTenant;
```

### 配置项中的租户首页

在 `projectSetting` 中配置租户首页常量：

```typescript
const setting: ProjectConfig = {
  // ... 其他配置
  BASE_TENANT_HOME: PageEnum.BASE_TENANT_HOME, // 租户首页配置
};
```

### 自定义首页组件

通过修改路由配置中的 `component` 字段，可以自定义租户首页组件：

```typescript
{
  path: "tenantHome",
  name: "TenantHome",
  component: () => import("/@/custom/TenantHome.vue"), // 自定义组件
  meta: {
    title: "租户首页",
    hideMenu: true,
    hideTab: true,
  },
}
```
