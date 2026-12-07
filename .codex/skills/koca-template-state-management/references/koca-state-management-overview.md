---
name: koca-state-management-overview
description: KOCA TEMPLATE 状态管理概述和创建新 store 模块的方法。
---

## 编写指南

KOCA TEMPLATE 使用 Pinia 进行全局状态管理，内置了多个 store 模块用于信息共享。

### 内置 Store 模块

KOCA TEMPLATE 内置了以下 store 模块：

```bash
├── modules
│ ├── app          # 系统配置
│ ├── dict         # 字典数据
│ ├── index        # Store 导出
│ ├── locale       # 国际化
│ ├── multipleTab  # 多页签
│ ├── permission   # 权限
│ └── user         # 用户信息
└── index.ts       # 用于导出 store
```

### 创建新 Store 模块

**步骤 1：创建 Store 文件**

在项目模块目录下创建 store 文件，例如 `${workspaceFolder}/src/projects/admin-basic/store/CacheModule.ts`：

```ts
import { store } from "@szkingdom.koca/template/store";
import { defineStore } from "pinia";

export const useCacheStore = defineStore({
  id: "cachemodule",
  persist: true,
  state: {},
  getters: {},
  actions: {}
});

export function useCacheModuleStoreWithOut() {
  return useCacheModuleStore(store);
}

export type CacheModuleStoreType = ReturnType<typeof useCacheModuleStore>;
```

**关键点：**
- 使用 `defineStore` 定义 store
- `id` 字段必须唯一
- `persist: true` 启用持久化存储
- 导出 `useXXXStoreWithOut` 函数用于在 setup 外部使用
- 导出 store 类型用于 TypeScript 类型推断

**步骤 2：使用 Store**

在组件中使用：

```ts
import { useCacheModuleStoreWithOut } from "@/store/CacheModule";
const cacheStore = useCacheModuleStoreWithOut();
```

### 为什么使用 Pinia

- 目录结构更简洁明了
- 对 TypeScript 的支持更加友好
- 具有无可比拟的优越性
