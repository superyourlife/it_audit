---
name: koca-menu-backend
description: KOCA TEMPLATE 远程菜单（后台菜单）的配置和使用方法
---

## 远程菜单配置

设置 `permissionMode` 为 `BACK` 启用远程菜单：

```typescript
permissionMode: PermissionModeEnum.BACK
```

远程菜单通过接口从后台获取，框架会自动处理菜单数据的获取和转换。

## 新增菜单

有两种方式新增菜单：

1. **系统页面新增**：在 `参数管理 => 系统菜单管理` 页面上新增菜单数据
2. **SQL初始化**：通过后台SQL初始化菜单数据

## 菜单链接配置

菜单链接支持查询参数，这些参数会被转换为路由的 meta 和 query：

```typescript
// 菜单链接配置示例
/admin-basic/views/user/UserInfoManager/PwdReset.vue?name=xiaoming&metatitle=我的修改密码

// 转换后的路由数据
{
  path: '/admin-basic/views/user/UserInfoManager/PwdReset',
  fullPath: '/admin-basic/views/user/UserInfoManager/PwdReset.vue?name=xiaoming&metatitle=我的修改密码',
  meta: {
    title: '我的修改密码'
  },
  query: {
    name: 'xiaoming',
    title: '我的修改密码'
  }
}
```

支持的 meta 查询参数：
- `metatitle` - 修改页签标题
- `metalayout` - 设置布局（如 fullcontent）
- `metaignoreKeepAlive` - 忽略缓存
- `metahideTab` - 隐藏页签
- `metahideMenu` - 隐藏菜单

## 菜单数据格式

远程菜单需要符合框架的菜单数据结构，详见菜单数据格式适配器文档。
