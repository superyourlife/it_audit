---
name: koca-state-management-user
description: KOCA TEMPLATE UserStore 的使用方法，包括获取用户信息、Token、角色列表等。
---

## 编写指南

UserStore 用于管理用户相关的状态信息，包括用户基本信息、Token、角色等。

### 导入和使用

```ts
import { useUserStoreWithOut } from "@szkingdom.koca/template/store";
const userStore = useUserStoreWithOut();
```

### State 类型

```ts
interface UserState {
  userInfo: Nullable<UserInfo>;      // 用户信息
  token?: string;                    // Token
  roleList: RoleEnum[];              // 角色列表
  sessionTimeout?: boolean;          // 会话超时
  lastUpdateTime: number;            // 最后更新时间
  avatarBase64: string;              // 头像 base64
  tenantList: [];                    // 租户列表
  tenantId: number | string;        // 当前租户 id
  tenantIdChangeCb?: Nullable<() => void>;  // 租户切换回调
}
```

### UserInfo 类型

```ts
export interface UserInfo {
  loginType: string;                 // 登录类型
  loginName: string;                 // 登录名
  userNo: string;                    // 用户编号
  userCode: string;                  // 用户代码
  userName: string;                  // 用户名称
  others: object;                    // 其他信息
  [key: string]: any;
}
```

### 常用 Getters

**获取用户信息：**

```ts
userStore.getUserInfo(): UserInfo
```

**获取 Token：**

```ts
userStore.getToken(): string
```

**获取角色列表：**

```ts
userStore.getRoleList(): RoleEnum[]
```

### 使用场景

- 获取当前登录用户的基本信息
- 获取用户 Token 用于 API 请求
- 获取用户角色用于权限判断
- 管理租户信息
- 处理会话超时
