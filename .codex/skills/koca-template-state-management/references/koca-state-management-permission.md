---
name: koca-state-management-permission
description: KOCA TEMPLATE PermissionStore 的使用方法，包括获取菜单数据、路由映射、权限控制等。
---

## 编写指南

PermissionStore 用于管理系统的权限数据，包括菜单权限、页签权限和按钮权限。

### 导入和使用

```ts
import { usePermissionStoreWithOut } from "@szkingdom.koca/template/store";
const permissionStore = usePermissionStoreWithOut();
```

### State 类型

```ts
interface PermissionState {
  isDynamicAddedRoute: boolean;        // 路由是否已动态添加
  lastBuildMenuTime: number;           // 触发菜单更新的时间
  backMenuList: Menu[];                // 由后台返回的菜单
  frontMenuList: Menu[];               // 前端菜单列表
  backTenantMenuList: Menu[];          // 处理过的租户菜单
  menuData: Menu[];                    // 未经处理过的菜单数据
  tenantMenuData: Menu[];              // 未经处理过的租户菜单数据
  routesMap: RouteMapItem[];           // 路由和 menuId 对应的 map
  lastFetchTime: number;
  permissions: Menu[];                 // 权限
  permissionBtnList: Array<number | string>;  // 按钮权限列表
  permissionTabList: Array<number | string>;  // 页签权限列表
}
```

### 权限数据类型

权限数据分为三类：
- **菜单权限**：控制菜单的显示
- **页签权限**：控制页签的访问
- **按钮权限**：控制按钮的显示和操作

### 常用 Getters

**获取菜单数据：**

```ts
permissionStore.getMenuData(): Menu[]
```

**获取菜单 id 与路由映射表：**

```ts
permissionStore.getRoutesMap(): RouteMapItem[]
```

**获取正确的路由信息：**

```ts
permissionStore.getRoute(): RouteMapItem
```

### getRoute 方法详解

因为在 vue-router 路由匹配时，通常返回第一个匹配的路由，当 fullPath 带参时，返回的路由信息跟实际想要获取的路由信息有很大差别，所以提供该方法用于获取正确的路由信息。

**方法签名：**

```ts
getRoute(menuId: string, fullPath: string): RouteMapItem | undefined
```

**使用示例：**

```ts
// 获取 fullPath 对应路由的 meta 信息
permissionStore.getRoute("", fullPath)?.meta || {}
// meta 包含 menuId
```

### 权限控制

**按钮权限控制：**

使用 `usePermission` hook：

```vue
<template>
  <a-button v-if="isAuth(['20000', '2000010'])" color="error" class="mx-4">
    拥有[20000,2000010]code可见
  </a-button>
</template>
<script lang="ts">
import { usePermission } from '@szkingdom.koca/template/hooks';

export default defineComponent({
  setup() {
    const { isAuth } = usePermission();
    return { isAuth };
  },
});
</script>
```

**组件属性方式：**

```html
<kui-button auth="1000" type="primary" class="mx-4">
  拥有code ['1000']权限可见
</kui-button>
```

**指令方式：**

```html
<kui-button v-auth="'1000'" type="primary" class="mx-4">
  拥有code ['1000']权限可见
</kui-button>
```

**页签权限控制：**

在菜单管理页面配置菜单类型为页签即可，菜单链接为页签对应的跳转链接。如果用户查询的页面为页签类型，平台会自动中断用户的查询，页面不变化。

### 使用场景

- 获取菜单数据用于渲染导航
- 根据路由路径获取对应的菜单信息
- 控制按钮和页签的显示权限
- 动态路由的权限验证
