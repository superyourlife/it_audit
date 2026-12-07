---
name: koca-menu-overview
description: KOCA TEMPLATE 菜单系统概述，包括菜单数据结构、菜单类型和菜单与路由的关系
---

## 菜单数据结构

菜单项的类型定义：

```typescript
export interface Menu {
  menuName: string        // 菜单名
  menuId: string          // 菜单id
  menuStatus: string      // 菜单状态
  menuIcon?: string       // 菜单图标
  menuType: string        // 菜单类型
  path: string           // 路径
  menuUrl: string        // 菜单链接
  loadType: string       // 加载类型
  fullPath?: string      // path包含参数时的完整路径
  disabled?: boolean     // 是否禁用
  children?: Menu[]      // 子菜单
  meta?: Partial<RouteMeta>  // 路由元信息
  hideMenu?: boolean     // 是否隐藏菜单
}
```

## 菜单类型

菜单从来源上分为三种类型，通过 `permissionMode` 配置切换：

```typescript
export enum PermissionModeEnum {
  BACK = 'BACK',    // 远程菜单：从后台服务获取
  FRONT = 'FRONT',  // 本地菜单：由路由生成
  ALL = 'ALL',      // 全量菜单：前两者的合集
}
```

在项目配置中设置：

```typescript
permissionMode: PermissionModeEnum.BACK
```

## 菜单与路由的关系

**重要提示**：菜单必须和路由匹配才能显示。

菜单链接配置转换规范：菜单链接中的查询参数会被转换为路由的 meta 和 query：

```typescript
// 菜单链接示例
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
- `metalayout` - 设置布局
- `metaignoreKeepAlive` - 忽略缓存
- `metahideTab` - 隐藏页签
- `metahideMenu` - 隐藏菜单
