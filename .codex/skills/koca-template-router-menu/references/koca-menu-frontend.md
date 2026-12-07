---
name: koca-menu-frontend
description: KOCA TEMPLATE 本地菜单（前端菜单）的配置和使用方法，通过路由生成菜单
---

## 本地菜单配置

设置 `permissionMode` 为 `FRONT` 启用本地菜单：

```typescript
permissionMode: PermissionModeEnum.FRONT
```

本地菜单由路由配置自动生成，路由文件位于 `src/router/routes/modules`。

## 新增菜单

在 `src/router/routes/modules` 目录下创建路由模块文件，参考 `admin-basic.ts`：

```typescript
import type { AppRouteModule } from '@szkingdom.koca/template/router/types'
import { LAYOUT } from '@szkingdom.koca/template/router/constant'

const adminBasic: AppRouteModule[] = [
  {
    path: '/',
    name: 'ADMIN-BASIC',
    component: LAYOUT,
    children: [
      {
        path: '/admin-basic/views/user/OwnInfo',
        name: 'UserInfo',
        component: () =>
          import('/@/projects/admin-basic/views/user/OwnInfo.vue'),
        meta: {
          title: '个人信息',
        },
      },
      {
        path: '/admin-basic/views/user/OwnPwdChange',
        name: 'OwnPwdChangePage',
        component: () =>
          import('/@/projects/admin-basic/views/user/OwnPwdChange.vue'),
        meta: {
          title: '修改密码',
        },
      },
    ],
    meta: {
      title: '基础管理',
      hideMenu: true,
    },
  },
]
export default adminBasic
```

## 路由配置说明

路由配置中的关键字段：

- `name`: 路由名，注意不要重复
- `meta.title`: 该条路由转换成菜单后显示的名称
- `meta.layout`: 该条路由使用的布局形式，值：`fullcontent` 表示内容全屏显示
- `meta.hideMenu`: 当前路由不在菜单上显示
- `meta.menuId`: 菜单 id
- `meta.icon`: 设置菜单图标（仅支持 `iconfont` 类的字体图标）

## 自动加载

放在 `src/router/routes/modules` 内的文件会自动被加载，不需要手动引入。
