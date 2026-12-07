---
name: tenant-select-component
description: 租户下拉选择组件的配置和使用。MUST 用于在顶部菜单混合模式下显示租户选择器。ALWAYS 通过 projectSetting 配置 customSpace 和 showTenant 属性。覆盖自定义租户选择器、显示位置配置和租户列表数据设置。
---

## 租户下拉选择组件

租户模块默认提供租户下拉选择组件（支持树形结构）。

### 显示模式

租户选择组件仅支持在**顶部菜单混合模式（MIX）**下显示。

### 基础配置

通过 `projectSetting.ts` 配置租户下拉组件：

```typescript
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  layoutSlots: {
    topbar: {
      customSpace: () => import("/@/projects/admin-tenant/views/TenantSelect.vue"),
    },
  },
  headerSetting: {
    customSpacePlacement: "left", // left | middle | right
  },
  showTenant: true,
};

export default setting;
```

### 自定义租户选择器

自定义租户下拉选择组件时，需要从 `useTenantSetting` hooks 函数中导入以下数据并绑定到下拉组件：

```typescript
import { useTenantSetting } from "/@/projects/admin-tenant/views/useTenant";

const { 
  tenantSelectRef,      // 下拉组件引用
  activeTenantId,       // 当前激活的租户ID
  getTenantSelectShow,  // 获取下拉显示状态
  tenantListData        // 租户列表数据
} = useTenantSetting();
```

具体用法可参考 `views/TenantSelect.vue` 文件。

### 不使用租户下拉组件

若项目不需要租户下拉组件，需要在项目中另一个一直展示的组件内引入并执行 `useTenantSetting`：

```typescript
import { useTenantSetting } from "/@/projects/admin-tenant/views/useTenant";

useTenantSetting();
```

### 设置租户列表数据

#### 使用默认接口

当使用框架内获取租户列表的默认接口（`tenant/user_tenant`）时，可通过修改 `store/tenant.ts` 中 `initTenantList` 方法自定义租户列表数据。

#### 自定义接口

当租户列表数据通过自定义接口获取时，直接调用 store 中 `setTenantList` 方法设置：

```typescript
import { useTenantStoreWithOut } from "/@/projects/admin-tenant/store/tenant";

const tenantStore = useTenantStoreWithOut();
tenantStore.setTenantList(租户列表数据);
```
