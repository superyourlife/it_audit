---
name: koca-template-state-management
description: MUST be used for KOCA TEMPLATE Vue3 state management tasks. Covers Pinia store modules including app, dict, multipleTab, permission, user, and lock stores. ALWAYS use store modules from @szkingdom.koca/template/store for global state management. Covers store creation patterns, getters, actions, and state types.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 状态管理最佳实践、Pinia store 模块使用方法和自定义 store 创建模式。

### 状态管理概述
- 如何创建新的 store 模块？如何定义 store 的类型和导出函数？ → See [koca-state-management-overview](references/koca-state-management-overview.md)
- KOCA TEMPLATE 内置了哪些 store 模块？目录结构是什么？ → See [koca-state-management-overview](references/koca-state-management-overview.md)

### 系统-App Store
- 如何获取系统配置信息？如何获取顶栏、菜单、多页签配置？ → See [koca-state-management-app](references/koca-state-management-app.md)
- 如何设置当前选中的一级菜单？如何使用 setTopMenu 方法？ → See [koca-state-management-app](references/koca-state-management-app.md)
- AppStore 的 state 类型包含哪些字段？如何获取项目配置和 API 配置？ → See [koca-state-management-app](references/koca-state-management-app.md)

### 字典-Dict Store
- 如何获取字典项列表？如何使用 getOpts 方法？ → See [koca-state-management-dict](references/koca-state-management-dict.md)
- 如何获取字典项翻译？如何使用 translate 方法？ → See [koca-state-management-dict](references/koca-state-management-dict.md)
- 如何在组件中使用 dict 属性快速实现字典数据翻译？ → See [koca-state-management-dict](references/koca-state-management-dict.md)
- 如何自定义字典接口？如何适配不同的字典数据结构？ → See [koca-state-management-dict](references/koca-state-management-dict.md)

### 多页签-MultipleTab Store
- 如何获取多页签列表？如何获取 keep-alive 缓存列表？ → See [koca-state-management-multipleTab](references/koca-state-management-multipleTab.md)
- 如何添加页签？如何关闭页签？如何使用 addTab 和 closeTab 方法？ → See [koca-state-management-multipleTab](references/koca-state-management-multipleTab.md)
- 如何获取正确的路由信息？如何使用 getRoute getter？ → See [koca-state-management-multipleTab](references/koca-state-management-multipleTab.md)

### 权限-Permission Store
- 如何获取菜单数据？如何获取路由和 menuId 的映射表？ → See [koca-state-management-permission](references/koca-state-management-permission.md)
- 如何获取正确的路由信息？如何使用 getRoute 方法根据 fullPath 获取路由？ → See [koca-state-management-permission](references/koca-state-management-permission.md)
- 权限数据分为哪三类？如何控制按钮权限和页签权限？ → See [koca-state-management-permission](references/koca-state-management-permission.md)

### 用户-User Store
- 如何获取用户信息？如何获取 Token 和角色列表？ → See [koca-state-management-user](references/koca-state-management-user.md)
- UserStore 的 state 类型包含哪些字段？如何获取用户基本信息？ → See [koca-state-management-user](references/koca-state-management-user.md)

### 锁屏-Lock Store
- 如何获取锁屏信息？如何使用 LockStore？ → See [koca-state-management-lock](references/koca-state-management-lock.md)
