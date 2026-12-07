---
name: koca-router-overview
description: KOCA TEMPLATE 路由系统概述，包括路由配置、模块结构、多级路由和特殊路由配置
---

## 路由配置位置

项目路由配置存放于 `src/router/routes` 下面。`src/router/routes/modules` 用于存放路由模块，在该目录下的文件会自动注册。

## 路由模块结构

在 `src/router/routes/modules` 内的 `.ts` 文件会被视为一个路由模块：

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
    ],
    meta: {
      title: '基础管理',
      hideMenu: true,
    },
  },
]
export default adminBasic
```

## 多级路由

**注意事项**：
- 整个项目所有路由 `name` 不能重复
- 所有的多级路由最终都会转成二级路由，所以不能内嵌子路由
- 除了 layout 对应的 path 前面需要加 `/`，其余子路由都不要以 `/` 开头

多级路由示例：

```typescript
import type { AppRouteModule } from '@szkingdom.koca/template/router/types';
import { getParentLayout, LAYOUT } from '@szkingdom.koca/template/router/constant';

const permission: AppRouteModule = {
  path: '/level',
  name: 'Level',
  component: LAYOUT,
  redirect: '/level/menu1/menu1-1/menu1-1-1',
  meta: {
    icon: 'ion:menu-outline',
    title: '多级菜单',
  },
  children: [
    {
      path: 'menu1',
      name: 'Menu1Demo',
      component: getParentLayout('Menu1Demo'),
      meta: {
        title: 'Menu1',
      },
      redirect: '/level/menu1/menu1-1/menu1-1-1',
      children: [
        {
          path: 'menu1-1',
          name: 'Menu11Demo',
          component: getParentLayout('Menu11Demo'),
          meta: {
            title: 'Menu1-1',
          },
          children: [
            {
              path: 'menu1-1-1',
              name: 'Menu111Demo',
              component: () => import('/@/views/demo/level/Menu111.vue'),
              meta: {
                title: 'Menu111',
              },
            },
          ],
        },
      ],
    },
  ],
};
```

## 特殊路由配置

### 外部页面嵌套

将 `frameSrc` 设置为需要跳转的地址：

```typescript
const IFrame = () => import('@szkingdom.koca/template/views/sys/iframe/FrameBlank.vue');

{
  path: 'baidu',
  name: 'Baidu',
  component: IFrame,
  meta: {
    frameSrc: 'https://baidu.com/',
    title: '百度',
  },
}
```

### 外链

将 `path` 设置为需要跳转的 HTTP 地址：

```typescript
{
  path: 'https://baidu.com/',
  name: 'External',
  component: IFrame,
  meta: {
    title: '百度',
  },
}
```

## 路由参数配置

### hidePathForChildren

本级 path 将会在子级菜单中合成完整 path 时会忽略这一层级：

```typescript
{
  path: 'tabs/:id',
  name: 'TabsParams',
  component: getParentLayout('TabsParams'),
  meta: {
    carryParam: true,
    hidePathForChildren: true, // 本级path将会在子级菜单中合成完整path时会忽略这一层级
  },
  children: [
    {
      path: 'tabs/id1', // 其上级有标记hidePathForChildren，所以本级在生成菜单时最终的path为 /level/tabs/id1
      name: 'TabsParams',
      component: getParentLayout('TabsParams'),
      meta: {
        carryParam: true,
        ignoreRoute: true,  // 本路由仅用于菜单生成，不会在实际的路由表中出现
      },
    }
  ]
}
```

### ignoreRoute

本路由仅用于菜单生成，不会在实际的路由表中出现。

## 新增路由模块

1. 在 `src/router/routes/modules` 内新增一个模块文件
2. 不需要手动引入，放在该目录内的文件会自动被加载
