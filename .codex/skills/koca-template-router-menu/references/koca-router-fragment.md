---
name: koca-router-fragment
description: KOCA TEMPLATE 零散路由（动态路由）的添加和删除方法
---

## 零散路由

零散路由（Fragment Router）是动态添加的路由，不需要在路由模块中预先定义。

## 添加零散路由

使用 `usePermissionStore` 的 `addFragmentRouter` 方法添加零散路由：

```typescript
import { usePermissionStore } from "@szkingdom.koca/template/store";
import { router } from "@szkingdom.koca/template/router";

const permissionStore = usePermissionStore();

const handleClick = async () => {
  await permissionStore.addFragmentRouter([
    {
      menuId: "test",
      menuName: "test",
      menuUrl: "/admin-basic/views/Test.vue",
      loadType: "0",
    },
  ]);
  router.push({ name: "test" });
};
```

## 删除零散路由

使用 `delFragmentRouter` 方法删除零散路由：

```typescript
const handleDelete = async () => {
  await permissionStore.delFragmentRouter([
    {
      menuId: "test",
    },
  ]);
  console.log(permissionStore.getFragmentRoutes);
}
```

## 获取零散路由

使用 `getFragmentRoutes` 获取当前所有的零散路由：

```typescript
const fragmentRoutes = permissionStore.getFragmentRoutes;
```

## 使用场景

- 根据用户权限动态添加路由
- 根据业务逻辑动态加载路由
- 临时添加不需要持久化的路由
