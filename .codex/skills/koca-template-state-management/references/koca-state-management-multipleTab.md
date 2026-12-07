---
name: koca-state-management-multipleTab
description: KOCA TEMPLATE MultipleTabStore 的使用方法，包括获取页签列表、添加页签、关闭页签等操作。
---

## 编写指南

MultipleTabStore 用于管理多页签的状态和操作。

### 导入和使用

```ts
import { useMultipleTabStoreWithOut } from "@szkingdom.koca/template/store";
const multipleTabStore = useMultipleTabStoreWithOut();
```

### State 类型

```ts
export interface MultipleTabState {
  cacheTabList: Set<string>;                    // keep-alive 缓存列表
  tabList: RouteLocationNormalizedMore[];        // 页签列表
  lastDragEndIndex: number;                     // 最后拖拽结束索引
}
```

### 常用 Getters

**获取多页签数据：**

```ts
multipleTabStore.getTabList(): RouteLocationNormalizedMore[]
```

**获取 keep-alive 多页签数据：**

```ts
multipleTabStore.getCachedTabList(): string[]
```

**获取正确的路由：**

```ts
multipleTabStore.getRoute(): RouteMapItem
```

### 常用 Actions

**添加页签：**

```ts
async addTab(route: RouteLocationNormalizedMore)
```

**关闭页签：**

```ts
async closeTab(tab: RouteLocationNormalizedMore, router: Router)
```

### 使用场景

- 管理多页签的打开和关闭
- 获取当前打开的页签列表
- 获取需要缓存的页签列表（用于 keep-alive）
- 页签拖拽排序
