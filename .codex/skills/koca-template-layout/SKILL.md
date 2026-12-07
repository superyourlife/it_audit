---
name: koca-template-layout
description: MUST be used for KOCA TEMPLATE Vue3 page layout tasks. Covers PageWrapper component usage, layout patterns, table height adaptation, and useTableScroll hook. ALWAYS wrap pages with PageWrapper component and use fixedHeight/contentFullHeight props for proper layout behavior.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 页面布局最佳实践、组件使用模式和布局规范。

### PageWrapper 组件
- 如何正确使用 PageWrapper 组件包裹页面？必须使用哪些属性？ → See [koca-page-wrapper](references/koca-page-wrapper.md)
- PageWrapper 有哪些属性？fixedHeight、contentFullHeight、contentBackground 分别有什么作用？ → See [koca-page-wrapper](references/koca-page-wrapper.md)
- 如何设置页面主体区域的样式和类名？ → See [koca-page-wrapper](references/koca-page-wrapper.md)

### 布局模式
- KOCA 框架推荐的页面布局模式有哪些？如何实现常见的布局结构？ → See [koca-layout-patterns](references/koca-layout-patterns.md)
- 如何实现单栏布局、侧边栏布局、头部布局等常见布局？ → See [koca-layout-patterns](references/koca-layout-patterns.md)
- 如何实现复杂的嵌套布局结构？ → See [koca-layout-patterns](references/koca-layout-patterns.md)

### 表格高度自适应
- 如何让表格高度随窗口大小自动调整？ → See [koca-table-scroll](references/koca-table-scroll.md)
- 使用 kui-page 组件时如何实现表格高度自适应？ → See [koca-table-scroll](references/koca-table-scroll.md)
- 非 kui-page 页面如何使用 useTableScroll hook 处理表格高度？ → See [koca-table-scroll](references/koca-table-scroll.md)
