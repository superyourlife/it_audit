---
name: koca-template-router-menu
description: MUST be used for KOCA TEMPLATE Vue3 router and menu tasks. Covers menu configuration (backend/frontend), menu filtering, menu API, menu data adapter, route configuration, route meta, route filtering, fragment routes, and navigation. ALWAYS use permissionMode to switch between backend and frontend menu modes.
---

KOCA TEMPLATE 路由和菜单最佳实践、配置方法和使用模式。

### 菜单概述
- 什么是菜单数据结构？菜单有哪些类型？菜单与路由的关系是什么？ → See [koca-menu-overview](references/koca-menu-overview.md)
- 菜单类型有哪些？如何切换菜单类型？ → See [koca-menu-overview](references/koca-menu-overview.md)
- 菜单链接中的查询参数如何转换为路由的 meta 和 query？ → See [koca-menu-overview](references/koca-menu-overview.md)

### 远程菜单（后台菜单）
- 如何配置远程菜单？如何从后台获取菜单数据？ → See [koca-menu-backend](references/koca-menu-backend.md)
- 如何新增远程菜单？有哪些方式？ → See [koca-menu-backend](references/koca-menu-backend.md)
- 菜单链接支持哪些查询参数？如何通过菜单链接配置路由参数？ → See [koca-menu-backend](references/koca-menu-backend.md)

### 本地菜单（前端菜单）
- 如何配置本地菜单？如何通过路由生成菜单？ → See [koca-menu-frontend](references/koca-menu-frontend.md)
- 如何新增本地菜单？路由配置中的哪些字段会影响菜单显示？ → See [koca-menu-frontend](references/koca-menu-frontend.md)
- 路由模块文件放在哪里？如何自动加载？ → See [koca-menu-frontend](references/koca-menu-frontend.md)

### 菜单过滤
- 如何配置菜单过滤？如何控制哪些菜单在菜单栏中显示？ → See [koca-menu-filter](references/koca-menu-filter.md)
- validMenuFilter 支持哪些配置？默认值是什么？ → See [koca-menu-filter](references/koca-menu-filter.md)

### 菜单 API
- 如何根据 menuId 获取子级菜单数据？ → See [koca-menu-api](references/koca-menu-api.md)
- getChildrenMenus API 的使用方法和参数是什么？ → See [koca-menu-api](references/koca-menu-api.md)

### 菜单数据适配器
- 如何自定义菜单接口请求？如何格式化菜单数据？ → See [koca-menu-adapter](references/koca-menu-adapter.md)
- 菜单数据格式适配器的配置项有哪些？默认菜单数据结构是什么？ → See [koca-menu-adapter](references/koca-menu-adapter.md)
- 什么情况下需要使用菜单数据格式适配器？ → See [koca-menu-adapter](references/koca-menu-adapter.md)

### 路由配置
- 路由配置存放在哪里？路由模块的结构是什么？ → See [koca-router-overview](references/koca-router-overview.md)
- 如何配置多级路由？有哪些注意事项？ → See [koca-router-overview](references/koca-router-overview.md)
- 如何配置外部页面嵌套和外链？ → See [koca-router-overview](references/koca-router-overview.md)
- hidePathForChildren 和 ignoreRoute 的作用是什么？ → See [koca-router-overview](references/koca-router-overview.md)
- 如何新增路由模块？路由模块如何自动加载？ → See [koca-router-overview](references/koca-router-overview.md)

### 路由 Meta 配置
- RouteMeta 接口包含哪些字段？各字段的作用是什么？ → See [koca-router-meta](references/koca-router-meta.md)
- 如何通过 query 参数配置 meta？支持哪些 meta 查询参数？ → See [koca-router-meta](references/koca-router-meta.md)
- 如何在路由配置中设置 meta？如何控制页面缓存？ → See [koca-router-meta](references/koca-router-meta.md)

### 路由过滤
- 如何配置路由过滤？如何控制哪些菜单被转换为路由？ → See [koca-router-filter](references/koca-router-filter.md)
- validToRoutesFilter 支持哪些配置？与菜单过滤有什么区别？ → See [koca-router-filter](references/koca-router-filter.md)

### 零散路由（动态路由）
- 如何动态添加零散路由？如何删除零散路由？ → See [koca-router-fragment](references/koca-router-fragment.md)
- 如何获取当前所有的零散路由？ → See [koca-router-fragment](references/koca-router-fragment.md)
- 什么场景下需要使用零散路由？ → See [koca-router-fragment](references/koca-router-fragment.md)

### 路由导航
- 如何进行页面跳转？推荐使用什么方法？ → See [koca-router-navigation](references/koca-router-navigation.md)
- 如何实现路由刷新？ → See [koca-router-navigation](references/koca-router-navigation.md)
- 如何传递路由参数？支持哪些传参方式？ → See [koca-router-navigation](references/koca-router-navigation.md)
- 如何更改首页路由？首页路由有什么特点？ → See [koca-router-navigation](references/koca-router-navigation.md)
- 多标签页如何工作？如何控制页面缓存？ → See [koca-router-navigation](references/koca-router-navigation.md)
