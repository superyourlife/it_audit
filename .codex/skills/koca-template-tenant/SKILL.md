---
name: koca-template-tenant
description: MUST 用于在 KOCA TEMPLATE 项目中实现多租户功能。ALWAYS 使用 @szkingdom.koca/cli@4.5.0 创建项目时选择 admin-tenant 模块（^4.6.0）。覆盖租户模块安装配置、租户下拉选择组件、租户切换和状态管理、租户菜单显示逻辑、租户首页配置。适用于需要多租户隔离和管理的企业级应用场景。框架版本要求 @szkingdom.koca/template 4.6.0 及以上。
---

KOCA TEMPLATE 多租户功能的最佳实践、常见配置和使用模式。

### 模块安装和配置
- [如何安装和配置租户模块] → See [tenant-module-setup](references/tenant-module-setup.md)

### 租户选择组件
- [如何配置和使用租户下拉选择组件] → See [tenant-select-component](references/tenant-select-component.md)
- [如何设置租户列表数据] → See [tenant-select-component](references/tenant-select-component.md)

### 租户切换
- [如何切换租户] → See [tenant-switch](references/tenant-switch.md)
- [如何清空租户] → See [tenant-switch](references/tenant-switch.md)
- [如何通过代码管理租户状态] → See [tenant-switch](references/tenant-switch.md)

### 租户菜单
- [顶部菜单混合模式下的菜单显示规则] → See [tenant-menu](references/tenant-menu.md)
- [顶部菜单模式下的菜单显示规则] → See [tenant-menu](references/tenant-menu.md)

### 租户首页
- [如何配置租户首页路由] → See [tenant-home](references/tenant-home.md)
- [如何自定义租户首页组件] → See [tenant-home](references/tenant-home.md)
