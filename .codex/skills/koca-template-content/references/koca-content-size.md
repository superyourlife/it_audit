---
name: koca-content-size
description: KOCA TEMPLATE 中获取内容区域和页面尺寸的 Hooks 使用方法。
---

## 编写指南

KOCA TEMPLATE 提供 `useContentHeight` 和 `usePageContext` 来获取内容区域及页面的尺寸信息，用于需要根据可渲染区域动态计算高度的场景（如表格、图表自适应）。

### 1. useContentHeight（仅内容高度）

适用于只需要内容区域高度的场景。

```ts
import { useContentHeight } from '@szkingdom.koca/template/hooks';

// 在 computed 或方法中使用
function bodyHeight() {
  const { contentHeight } = useContentHeight();
  return contentHeight.value;
}
```

### 2. usePageContext（完整尺寸）

提供页面和内容区域的完整尺寸：`pageHeight`、`pageWidth`、`contentHeight`、`contentWidth`。

```ts
import { usePageContext } from '@szkingdom.koca/template/hooks';

const { contentHeight, pageHeight, pageWidth, contentWidth } = usePageContext();
```

### 3. 尺寸说明

| 属性         | 说明             |
|--------------|------------------|
| `pageHeight` | 页面总高度       |
| `pageWidth`  | 页面总宽度       |
| `contentHeight` | 内容区域高度 |
| `contentWidth`  | 内容区域宽度  |

### 4. 典型用法

- **表格高度自适应**：用 `contentHeight` 作为表格容器高度，实现随窗口变化而调整
- **图表渲染**：根据 `contentWidth` / `contentHeight` 设置图表尺寸，避免溢出或留白
