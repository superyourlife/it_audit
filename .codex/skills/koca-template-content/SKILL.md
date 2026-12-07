---
name: koca-template-content
description: MUST be used for KOCA TEMPLATE Vue3 内容区域相关任务。包含获取页面/内容区域尺寸、内容全屏配置。ALWAYS use useContentHeight或usePageContext when needing content dimensions. Use fullContent or meta.layout='fullcontent' for embedded/iframe scenarios.
---

KOCA TEMPLATE 内容区域最佳实践：尺寸获取与全屏配置。

### 获取页面尺寸
- 如何获取内容区域高度？useContentHeight 和 usePageContext 的区别是什么？ → See [koca-content-size](references/koca-content-size.md)
- 如何根据 contentHeight 实现表格或图表高度自适应？ → See [koca-content-size](references/koca-content-size.md)
- pageHeight、pageWidth、contentHeight、contentWidth 分别表示什么？ → See [koca-content-size](references/koca-content-size.md)

### 内容全屏
- 如何让页面全屏显示内容（隐藏菜单、顶栏、多页签）？ → See [koca-content-fullscreen](references/koca-content-fullscreen.md)
- 如何对单个路由或菜单配置全屏？meta.layout 和 metalayout 的用法是什么？ → See [koca-content-fullscreen](references/koca-content-fullscreen.md)
- 如何通过 useFullContent 判断当前是否为全屏模式？ → See [koca-content-fullscreen](references/koca-content-fullscreen.md)
