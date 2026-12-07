---
name: koca-router-meta
description: KOCA TEMPLATE 路由 meta 配置说明，包括 RouteMeta 接口定义和通过 query 参数配置 meta 的方法
---

## RouteMeta 接口定义

```typescript
export interface RouteMeta {
  // 路由title 显示多页签名
  title: string
  // 是否忽略权限，即该条路由可绕过认证校验直接访问
  ignoreAuth?: boolean
  // 当前路由页面的布局，支持fullcontent, 为全屏
  layout?: string
  // 是否忽略KeepAlive缓存
  ignoreKeepAlive?: boolean
  // 是否固定在页签栏，不可关闭
  affix?: boolean
  // 图标，也是菜单图标
  icon?: string
  // 内嵌iframe的地址
  frameSrc?: string
  // 指定该路由切换的动画名
  transitionName?: string
  // 当前路由不再标签页显示
  hideTab?: boolean
  // 当前路由不再菜单显示
  hideMenu?: boolean
  // 设置当前选中的菜单，值为菜单路径
  currentActiveMenu?: string
  // open=single 时，当path相同，而fullPath不同的路由不在tabs新增页签，
  // 而是更新已打开的path相同的页签
  open?: string  // V5.0.1
}
```

## 通过 Query 参数配置 Meta

框架支持以 `meta` 开头的路由 query 参数来实现特殊功能，这些参数会被转换为对应的 meta 配置。

### 支持的 Query 参数

- `metatitle` - 设置路由标题（页签名称）
- `metaignoreAuth` - 忽略权限验证
- `metalayout` - 设置布局（如 fullcontent）
- `metaignoreKeepAlive` - 忽略 KeepAlive 缓存
- `metahideTab` - 隐藏页签
- `metahideMenu` - 隐藏菜单
- `metacurrentActiveMenu` - 设置当前选中的菜单
- `metaaffix` - 固定在页签栏
- `metaopen` - 页签打开模式（V5.0.1）
- `themeColor` - 主题色

### 使用示例

```typescript
router.push({
  path: '/design',
  query: {
    metatitle: "设计说明"
  }
})
```

在菜单链接中也可以使用：

```
/admin-basic/views/user/UserInfoManager/PwdReset.vue?name=xiaoming&metatitle=我的修改密码
```

## 路由配置中的 Meta

在路由配置中直接设置 meta：

```typescript
{
  path: '/admin-basic/views/user/OwnInfo',
  name: 'UserInfo',
  component: () => import('/@/projects/admin-basic/views/user/OwnInfo.vue'),
  meta: {
    title: '个人信息',
    ignoreKeepAlive: true,  // 不缓存
    hideMenu: false,         // 显示在菜单中
    affix: false,            // 不固定在页签栏
  },
}
```

## 页面缓存控制

默认开启缓存。如果某个页面不需要缓存，可以在 `router.meta` 下配置 `ignoreKeepAlive: true`：

```typescript
{
  meta: {
    ignoreKeepAlive: true  // 关闭缓存
  }
}
```
