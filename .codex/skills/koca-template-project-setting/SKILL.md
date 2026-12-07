---
name: koca-template-project-setting
description: MUST be used for KOCA TEMPLATE Vue3 projectSetting configuration tasks. Covers system function configuration, layout slots customization, menu settings, header settings, multi-tabs settings, and other configuration items. ALWAYS use bootstrap function to customize projectSetting for version >= 4.3.0. Load for any project configuration customization needs.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 系统功能配置（projectSetting）最佳实践、配置方法和使用模式。

### 系统功能配置概述
- 系统功能配置的作用是什么？如何修改系统功能配置？不同版本的修改方法有什么区别？ → See [koca-project-setting-overview](references/koca-project-setting-overview.md)
- 如何通过 bootstrap 函数修改 projectSetting？customProjectSetting 的配置示例是什么？ → See [koca-project-setting-overview](references/koca-project-setting-overview.md)
- 修改配置后为什么需要清空 sessionStorage？如何清空缓存？ → See [koca-project-setting-overview](references/koca-project-setting-overview.md)

### 用户头像下拉列表项配置
- 如何配置用户头像下拉列表项？如何隐藏或重载默认列项？ → See [koca-project-setting-user-dropdown](references/koca-project-setting-user-dropdown.md)
- ownItems 的类型定义是什么？如何新增自定义列项？ → See [koca-project-setting-user-dropdown](references/koca-project-setting-user-dropdown.md)
- 默认列项包含哪些？如何通过 key 和 visible 控制列项显示？ → See [koca-project-setting-user-dropdown](references/koca-project-setting-user-dropdown.md)

### 重载框架组件配置
- 如何通过 layoutSlots 重载框架组件？layoutSlots 的类型定义是什么？ → See [koca-project-setting-layout-slots](references/koca-project-setting-layout-slots.md)
- 如何自定义 Logo？如何自定义顶栏右侧工具图标？ → See [koca-project-setting-layout-slots](references/koca-project-setting-layout-slots.md)
- 如何重载登录页、顶栏、多页签等组件？如何自定义菜单搜索功能？ → See [koca-project-setting-layout-slots](references/koca-project-setting-layout-slots.md)

### 菜单相关配置
- menuSetting 包含哪些配置项？如何配置菜单的显示、折叠、主题等？ → See [koca-project-setting-menu](references/koca-project-setting-menu.md)
- 如何配置菜单路由渲染模式？BACK、FRONT、ALL 的区别是什么？ → See [koca-project-setting-menu](references/koca-project-setting-menu.md)
- 如何配置菜单布局类型？如何控制菜单折叠行为和主题？ → See [koca-project-setting-menu](references/koca-project-setting-menu.md)

### 顶栏相关配置
- headerSetting 包含哪些配置项？如何配置顶栏的显示、主题、功能开关？ → See [koca-project-setting-header](references/koca-project-setting-header.md)
- 如何配置登录页相关配置？如何配置关于视图相关配置？ → See [koca-project-setting-header](references/koca-project-setting-header.md)
- 如何控制顶栏功能按钮显示？如何配置国际化语言列表？ → See [koca-project-setting-header](references/koca-project-setting-header.md)

### 多页签相关配置
- multiTabsSetting 包含哪些配置项？如何配置多页签的显示、缓存、拖拽等功能？ → See [koca-project-setting-multitabs](references/koca-project-setting-multitabs.md)
- 如何配置页签数量限制？如何启用页签缓存和拖拽排序？ → See [koca-project-setting-multitabs](references/koca-project-setting-multitabs.md)

### 其他配置项
- 如何配置系统主题色、内容全屏、内容区域高度模式？ → See [koca-project-setting-other](references/koca-project-setting-other.md)
- 如何配置水印样式、过渡效果、消息提示设置？ → See [koca-project-setting-other](references/koca-project-setting-other.md)
- 如何配置权限缓存类型、按钮权限控制、页面静态路由？ → See [koca-project-setting-other](references/koca-project-setting-other.md)
- 如何配置 xss 选项、前端缓存 key 后缀、租户列表请求？ → See [koca-project-setting-other](references/koca-project-setting-other.md)
