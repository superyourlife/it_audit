---
name: tenant-switch
description: 租户切换和状态管理。MUST 用于在应用中切换租户。ALWAYS 使用 tenantStore.setTenantId 方法切换租户。覆盖租户切换方法、路由跳转控制和清空租户操作。
---

## 租户切换

### 切换方式

#### 顶部菜单混合模式

在**顶部菜单混合模式（MIX）**下，顶部菜单左侧会显示租户选择的下拉框，用户可以点击选择某一个租户。

#### 编程方式切换

通过调用 store 中 `setTenantId` 方法设置：

```typescript
import { useTenantStoreWithOut } from "/@/projects/admin-tenant/store/tenant";

const tenantStore = useTenantStoreWithOut();

// setTenantId 方法参数支持两种格式：string | { id: string; keepRoute?: boolean }

// 1. 直接设置租户id，此时路由会自动跳转至租户首页
tenantStore.setTenantId("xxx");

// 2. 配置 keepRoute，设置租户id后不跳转路由
tenantStore.setTenantId({
  id: "xxx",
  keepRoute: true
});
```

### 清空租户

#### 通过组件

点击租户下拉选择组件的**清除按钮**即可清空租户。

#### 通过代码

```typescript
tenantStore.setTenantId("");
```

### 状态管理

租户状态存储在 `store/tenant.ts` 中，通过 `useTenantStoreWithOut` 访问：

```typescript
import { useTenantStoreWithOut } from "/@/projects/admin-tenant/store/tenant";

const tenantStore = useTenantStoreWithOut();

// 设置租户列表
tenantStore.setTenantList(租户列表数据);

// 设置当前租户ID
tenantStore.setTenantId("xxx");
```

### 用户状态中的租户信息

框架的用户状态（UserState）中包含租户相关字段：

```typescript
interface UserState {
  tenantList: [];
  tenantId: number | string;
  tenantIdChangeCb?: Nullable<() => void>;
}
```

可通过 `useUserStoreWithOut` 访问：

```typescript
import { useUserStoreWithOut } from "@szkingdom.koca/template/store";

const userStore = useUserStoreWithOut();
const tenantId = userStore.getTenantId();
```
