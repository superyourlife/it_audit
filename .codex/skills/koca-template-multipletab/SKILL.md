---
name: koca-template-multipletab
description: MUST be used for KOCA TEMPLATE Vue3 multi-tab (多页签) tasks. Covers useTabs hook for tab operations, multiTabsSetting configuration, and layoutSlots.tagbar.tools for tagbar icons. ALWAYS import useTabs from '@szkingdom.koca/template/hooks'. Load for any multi-tab customization, tab operations, or tagbar toolbar configuration.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 多页签最佳实践、操作方法和配置模式。

### 页签操作
- 如何通过编程方式关闭、刷新多页签？ → See [koca-multipletab-use-tabs](references/koca-multipletab-use-tabs.md)
- useTabs 提供了哪些页签操作方法？关闭指定页签、关闭左侧/右侧/其他/全部如何实现？ → See [koca-multipletab-use-tabs](references/koca-multipletab-use-tabs.md)
- 如何实现页签刷新功能？ → See [koca-multipletab-use-tabs](references/koca-multipletab-use-tabs.md)

### 多页签配置
- multiTabsSetting 包含哪些配置项？如何配置页签显示、缓存、拖拽？ → See [koca-multipletab-config](references/koca-multipletab-config.md)
- 如何隐藏多页签？如何启用页签缓存和拖拽排序？ → See [koca-multipletab-config](references/koca-multipletab-config.md)

### 页签工具栏
- 如何通过配置增加、删除、修改多页签图标工具栏？ → See [koca-multipletab-tagbar-tools](references/koca-multipletab-tagbar-tools.md)
- layoutSlots.tagbar.tools 的默认值是什么？如何新增自定义工具组件？ → See [koca-multipletab-tagbar-tools](references/koca-multipletab-tagbar-tools.md)
