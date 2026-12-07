---
name: koca-state-management-lock
description: KOCA TEMPLATE LockStore 的使用方法，用于管理锁屏状态信息。
---

## 编写指南

LockStore 用于管理系统的锁屏状态信息。

### 导入和使用

```ts
import { useLockStore } from "@szkingdom.koca/template/store";
const lockStore = useLockStore();
```

**注意：** LockStore 使用 `useLockStore()` 而不是 `useLockStoreWithOut()`，因为它需要在 setup 函数内部使用。

### State 类型

```ts
interface LockState {
  lockInfo: Nullable<LockInfo>;  // 锁屏信息
}
```

### 常用 Getters

**获取锁屏信息：**

```ts
lockStore.getLockInfo(): LockInfo
```

### 使用场景

- 管理系统锁屏状态
- 获取锁屏配置信息
- 锁屏功能的启用和禁用

### 版本要求

LockStore 功能在 V4.7.0 版本中引入。
