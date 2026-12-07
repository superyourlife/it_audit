---
name: koca-template-syscomp-custom
description: MUST be used for KOCA TEMPLATE Vue3 custom system component tasks. Covers layoutSlots configuration, component override patterns, topbar customization, tagbar customization, login page customization, logo customization, and router layout customization. ALWAYS use layoutSlots in projectSetting to override framework components.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 自定义系统组件最佳实践、组件重载模式和配置方法。

### layoutSlots 基础配置
- 什么是 layoutSlots？如何配置 layoutSlots 来重载框架组件？ → See [koca-layout-slots-overview](references/koca-layout-slots-overview.md)
- layoutSlots 支持重载哪些组件？类型定义是什么？ → See [koca-layout-slots-overview](references/koca-layout-slots-overview.md)
- 如何修改 projectSetting 配置？不同版本如何配置？ → See [koca-layout-slots-overview](references/koca-layout-slots-overview.md)

### 顶栏自定义
- 如何重载整个顶栏组件？如何配置顶栏的各个部分？ → See [koca-layout-slots-topbar](references/koca-layout-slots-topbar.md)
- 如何自定义顶栏右侧工具图标？如何添加、删除、修改工具项？ → See [koca-layout-slots-topbar](references/koca-layout-slots-topbar.md)
- 如何配置顶栏的自定义空间 customSpace？如何设置 customSpace 的位置？ → See [koca-layout-slots-topbar](references/koca-layout-slots-topbar.md)
- 如何配置顶栏的 index、tenantSelect、settingDrawer 等子组件？ → See [koca-layout-slots-topbar](references/koca-layout-slots-topbar.md)

### 多页签自定义
- 如何重载多页签组件？如何自定义多页签的工具图标？ → See [koca-layout-slots-tagbar](references/koca-layout-slots-tagbar.md)
- 如何配置 tagbar.tools？支持哪些配置方式？ → See [koca-layout-slots-tagbar](references/koca-layout-slots-tagbar.md)

### 登录页自定义
- 如何重载登录页组件？如何配置登录页的显示选项？ → See [koca-layout-slots-login](references/koca-layout-slots-login.md)
- 登录页支持哪些配置项？如何显示或隐藏忘记密码、手机号登录等功能？ → See [koca-layout-slots-login](references/koca-layout-slots-login.md)

### Logo 自定义
- 如何替换 Logo 图片？如何重载 Logo 组件？ → See [koca-layout-slots-logo](references/koca-layout-slots-logo.md)
- Logo 配置有哪两种方式？如何隐藏 Logo？ → See [koca-layout-slots-logo](references/koca-layout-slots-logo.md)

### 路由布局自定义
- 如何自定义整个路由布局？如何重载 routerLayout 组件？ → See [koca-layout-slots-router](references/koca-layout-slots-router.md)
- 路由布局自定义与导航栏模式配置有什么区别？ → See [koca-layout-slots-router](references/koca-layout-slots-router.md)

### 其他组件自定义
- 如何自定义侧边栏 sider、首页 homePage、菜单触发器 trigger、关于我们 aboutus 等组件？ → See [koca-layout-slots-overview](references/koca-layout-slots-overview.md)
