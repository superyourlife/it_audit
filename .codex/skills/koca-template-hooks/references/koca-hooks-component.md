---
name: koca-hooks-component
description: KOCA TEMPLATE 项目中 component 类型 Hooks 的使用方法，用于获取组件相关的数据如页面尺寸信息。
---

## 编写指南

component 类型的 Hooks 提供关于组件的一些数据，包括页面高度、宽度等信息。

### usePageContext

获取页面上下文信息，包括页面高度、宽度、内容区域高度和宽度。

**返回值：**
- `pageHeight`: 页面高度
- `pageWidth`: 页面宽度
- `contentHeight`: 内容区域高度
- `contentWidth`: 内容区域宽度

**使用示例：**

```ts
import { usePageContext } from '@szkingdom.koca/template/hooks';

const { contentHeight, pageHeight, pageWidth, contentWidth } = usePageContext();
```

**使用场景：**
- 需要获取页面尺寸信息进行布局计算
- 需要根据页面尺寸动态调整组件大小
- 需要计算内容区域可用空间

### useContentHeight

获取内容区域高度。

**使用示例：**

```ts
import { useContentHeight } from '@szkingdom.koca/template/hooks';

bodyHeight() {
  const { contentHeight } = useContentHeight();
  return contentHeight.value;
}
```

**使用场景：**
- 需要单独获取内容区域高度
- 用于计算表格或其他组件的高度

### 注意事项

- 所有返回值都是响应式的，需要使用 `.value` 访问
- 这些 hooks 依赖于页面布局结构，确保在正确的组件上下文中使用
- 页面尺寸信息会随窗口大小变化而更新
