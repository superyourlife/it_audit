---
name: koca-template-micro-frontend
description: MUST be used for KOCA TEMPLATE Vue3 micro-frontend tasks. Covers micro-frontend architecture setup, main app configuration, sub-app integration, message communication protocol, multiple apps embedding, and nested apps. ALWAYS use __POWERED_BY_KOCA_MICRO__ to detect if running in micro-frontend mode. Requires @szkingdom.koca/template version >= 6.0.0.
---

KOCA TEMPLATE 微前端解决方案最佳实践、配置方法和使用模式。

### 微前端概述和主应用改造
- 什么是 KOCA 微前端解决方案？技术背景是什么？ → See [micro-frontend-overview](references/micro-frontend-overview.md)
- 如何将现有项目改造成主应用？需要哪些配置？ → See [micro-frontend-overview](references/micro-frontend-overview.md)
- 如何配置子应用列表？micro.wujie.json 的配置项有哪些？ → See [micro-frontend-overview](references/micro-frontend-overview.md)
- 主应用的启动命令是什么？如何部署主应用？ → See [micro-frontend-overview](references/micro-frontend-overview.md)

### 子应用接入
- 如何接入子应用？需要哪些步骤？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)
- 如何检查子应用的依赖版本？版本要求是什么？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)
- 如何调整子应用的运行地址？开发和生产环境如何配置？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)
- 如何判断当前是否运行在微前端模式下？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)
- 子应用如何处理会话过期？如何发送会话过期消息？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)
- 子应用如何进行路由跳转？如何发送路由跳转消息？ → See [micro-frontend-sub-app-integration](references/micro-frontend-sub-app-integration.md)

### 消息通讯协议
- 微前端消息通讯的协议结构是什么？消息体包含哪些字段？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- 如何发送和接收消息？通用消息机制是什么？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- 子应用可以发送哪些消息？各消息的作用是什么？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- 子应用可以接收哪些消息？各消息的作用是什么？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- appMounted 消息的数据结构是什么？如何发送和接收？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- sessionExpiration 消息如何发送？数据结构是什么？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)
- 主系统如何向子应用传递认证信息、菜单权限、字典数据等？ → See [micro-frontend-message-protocol](references/micro-frontend-message-protocol.md)

### 多子应用嵌入
- 如何在一个路由页面嵌入多个子应用？ → See [micro-frontend-multiple-apps](references/micro-frontend-multiple-apps.md)
- WujieSubAppPlaceholder 组件如何使用？ → See [micro-frontend-multiple-apps](references/micro-frontend-multiple-apps.md)
- 如何配置多个子应用？如何启动多个子应用？ → See [micro-frontend-multiple-apps](references/micro-frontend-multiple-apps.md)

### 子应用嵌套
- 如何在子应用A的页面内嵌入子应用B的页面？ → See [micro-frontend-nested-apps](references/micro-frontend-nested-apps.md)
- 子应用嵌套需要哪些配置？preload 的作用是什么？ → See [micro-frontend-nested-apps](references/micro-frontend-nested-apps.md)
- WujieVue 组件如何使用？如何传递数据给嵌套的子应用？ → See [micro-frontend-nested-apps](references/micro-frontend-nested-apps.md)
- 如何嵌入异构项目？单页面集成和子系统集成有什么区别？ → See [micro-frontend-nested-apps](references/micro-frontend-nested-apps.md)
- 异构子系统需要实现哪些消息？路由跳转和页签缓存如何同步？ → See [micro-frontend-nested-apps](references/micro-frontend-nested-apps.md)
