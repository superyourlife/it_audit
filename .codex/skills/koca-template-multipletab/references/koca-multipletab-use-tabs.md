---
name: koca-multipletab-use-tabs
description: KOCA TEMPLATE 多页签操作，使用 useTabs 钩子进行页签的关闭、刷新等操作。
---

## 编写指南

使用 `useTabs` 钩子进行多页签的编程式操作。ALWAYS 从 `@szkingdom.koca/template/hooks` 导入。

### 导入

```ts
import { useTabs } from "@szkingdom.koca/template/hooks";
import type { RouteLocationNormalized } from "vue-router";
```

### 返回值

```ts
const {
  refreshPage,   // 刷新页面
  closeAll,     // 关闭全部
  closeLeft,    // 关闭左侧页签
  closeRight,   // 关闭右侧页签
  closeOther,   // 关闭其他页签
  closeCurrent, // 关闭当前页签
  close,        // 关闭指定页签
  setTitle,     // 设置页签显示文字
  updatePath,   // 更新页签路径
} = useTabs();
```

### 关闭指定页签

```ts
const { close } = useTabs();
const closeTab = () => close({ fullPath: "/layout/css" } as RouteLocationNormalized);
```

### 关闭全部页签

```ts
const { closeAll } = useTabs();
const closeAllTab = () => closeAll();
```

### 关闭左侧页签

```ts
const { closeLeft } = useTabs();
const closeLeftTab = () => closeLeft();
```

### 关闭右侧页签

```ts
const { closeRight } = useTabs();
const closeRightTab = () => closeRight();
```

### 刷新当前页签

```ts
const { refreshPage } = useTabs();

async function handleRedo() {
  loading.value = true;
  await refreshPage();
  setTimeout(() => {
    loading.value = false;
  }, 1200);
}
```

### 使用场景

- 自定义页签关闭按钮需要关闭指定路由的页签
- 批量操作后需要关闭多个页签
- 工具栏刷新按钮需要刷新当前页签内容
- 需要动态设置页签标题
