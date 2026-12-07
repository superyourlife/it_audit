---
name: koca-router-navigation
description: KOCA TEMPLATE 路由导航方法，包括页面跳转、路由刷新、路由参数传递和首页路由配置
---

## 页面跳转

页面跳转建议采用项目提供的 `useGo` hook：

```typescript
import { useGo } from '@szkingdom.koca/template/hooks'
import { defineComponent } from 'vue'

export default defineComponent({
  setup() {
    const go = useGo()

    // 跳转到指定路由
    go()
    go(PageEnum.Home)
    
    return {}
  },
})
```

## 路由刷新

项目中采用**重定向**方式实现路由刷新：

```typescript
import { useRedo } from '@szkingdom.koca/template/hooks'
import { defineComponent } from 'vue'

export default defineComponent({
  setup() {
    const redo = useRedo()
    // 执行刷新
    redo()
    return {}
  },
})
```

## 路由参数传递

### Params 传参

```typescript
// 路由配置
{
  name: 'child',
  path: 'child/:id',
  component: Child
}

// 使用 - 路由显示参数 child/123
import { useRouter } from 'vue-router'
const router = useRouter()
router.push({ name: 'child', params: { id: '123' } })
router.push(`child/${id}`)

// 获取数据
import { useRoute } from 'vue-router'
const route = useRoute()
route.params.id
```

### Query 传参

```typescript
// 路由配置
{
  name: 'child',
  path: 'child',
  component: Child
}

// 使用 - 路由显示参数 child?id=123
import { useRouter } from 'vue-router'
const router = useRouter()
router.push({ path: 'child', query: { id: '123' } })
router.push(`child?id=${id}`)

// 获取数据
import { useRoute } from 'vue-router'
const route = useRoute()
route.query.id
```

### State 传参

如果传递的参数没有被定义为路径的一部分，可以使用 state：

```typescript
router.push({ name: 'somewhere', state: { myData } })

// 获取
history.state.myData
```

### Meta 传参

在导航守卫中通过 meta 传递数据：

```typescript
router.beforeEach(async to => {
  if (to.meta.shouldFetch) {
    to.meta.data = await fetchSomething()
  }
})
```

## 更改首页路由

首页路由是应用程序的默认路由，当不输入其他任何路由时，会自动重定向到该路由。

配置位置：`projectSetting.ts` 中的 `pagePath.BASE_HOME`：

```typescript
const setting: ProjectConfig = {
  pagePath: {
    BASE_HOME: '/home',  // 更改此处即可
    BASE_LOGIN: PageEnum.BASE_LOGIN,
    ERROR_PAGE: PageEnum.ERROR_PAGE,
    ABOUTUS_PAGE: PageEnum.ABOUTUS_PAGE
  },
}
```

首页路由在 Tab 上是固定的，即使设置 `affix: false` 也不允许关闭。

## 多标签页

标签页使用 `keep-alive` 和 `router-view` 实现，切换 tab 后还能保存切换之前的状态。

默认开启缓存。如果某个页面不需要缓存，可以在 `router.meta` 下配置 `ignoreKeepAlive: true`：

```typescript
{
  meta: {
    ignoreKeepAlive: true  // 关闭缓存
  }
}
```
