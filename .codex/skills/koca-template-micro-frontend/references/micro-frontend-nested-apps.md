---
name: micro-frontend-nested-apps
description: KOCA TEMPLATE 子应用嵌套方法，在子应用A的页面内嵌入子应用B的页面
---

## 概述

子应用嵌套是指在一个子应用的页面内嵌入另一个子应用的页面。例如：子应用 `admin-basic` 的 `manager.vue` 页面嵌套 `admin-app-access` 的某个页面。

## 配置步骤

### 1. 主应用添加子应用配置

在主应用的 `micro.wujie.json` 中，为需要嵌套的子应用添加配置，设置 `preload` 为 `true`：

```javascript
// micro.wujie.json
// 若已存在接入的子应用 admin-app-access，需添加新的子应用配置 admin-app-access-inner
// （名称与原子应用名称不同，设置 preload 为 true，其余配置项保持一致）
{
  "name": "admin-app-access",
  "entries": {
    "dev": "//localhost:8002",
    "prod": "//localhost:8002"
  },
  "prefixPath": "#/admin-app-access",
  "props": {
    "preload": true
  }
},
{
  "name": "admin-app-access-inner",
  "entries": {
    "dev": "//localhost:8002",
    "prod": "//localhost:8002"
  },
  "prefixPath": "#/admin-app-access",
  "props": {
    "preload": true
  }
}
```

**关键点**：
- 嵌套使用的子应用配置名称必须与原配置不同（如 `admin-app-access-inner`）
- 必须设置 `preload: true`
- 其他配置项（如 `entries`、`prefixPath`）保持一致

### 2. 子应用页面添加容器组件

在子应用 A（如 `admin-basic`）的页面中，添加加载子应用 B（如 `admin-app-access-inner`）的容器组件：

```vue
<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <h1>admin-basic内容</h1>
    <WujieVue
      name="admin-app-access-inner"
      :degrade="false"
      :props="{
        data: {
          linkTo: '/admin-app-access/views/api/manage/ThirdAppInfoManage',
          message: 'hello'
        }
      }"
    />
  </page-wrapper>
</template>

<script lang="ts" setup name="Mananger">
import WujieVue from "wujie-vue3";
</script>
```

**关键点**：
- 使用 `WujieVue` 组件（来自 `wujie-vue3`）
- `name` 属性设置为嵌套子应用的配置名称（如 `admin-app-access-inner`）
- `props.data.linkTo` 指定要嵌入的子应用页面路径
- `props.data` 中可以传递其他数据给嵌套的子应用

## 嵌入异构项目

KOCA 框架支持嵌入异构项目页面，根据嵌入页面数量的多少，可以使用两种不同的集成方式。

### 单页面集成

对于少量页面的集成展示，可以采用单页面集成的方式：

1. 菜单加载类型设置成 html 页面类型

### 子系统集成

对于大量页面的集成展示，可以采用子系统集成的方式。

**特点**：
- 一个子系统只会生成一个 iframe 标签
- 主系统和子系统通过 postMessage 机制来实现消息通讯

**子系统需要实现的消息**：

#### 路由跳转

子系统需要实现路由跳转逻辑：

```javascript
window.addEventListener("message", (event) => {
  const { topic, body, uid, from } = event.data;
  if (topic === "routeChange") {
    // 根据子系统实际场景自定义实现
    router.push(body);
  }
});
```

#### 页签缓存同步

子系统需要同步页签缓存状态到 keepAlive 组件的 include 属性：

```javascript
window.addEventListener("message", (event) => {
  const { topic, body, uid, from } = event.data;
  if (topic === "sysCachedTabList") {
    // 根据子系统实际场景自定义实现
    const tabStore = useMultipleTabStore();
    tabStore.cacheTabList = new Set(body.cachedTabList);
    // TODO: cachedTabList 存储路由的 fullpath，正常情况下，需要转换成路由组件的 name
  }
});
```

**注意**：KOCA 发送的 `cachedTabList` 数据中，每一项的值使用的是组件路由的 `fullpath`，而不是组件的 `name`。子系统在拿到 `cachedTabList` 后，需要转换成路由组件的 `name`，才能赋值到 keepAlive 组件的 `include` 属性。

#### 打开新页签

子系统需要打开新页签时，需要发送路由跳转消息给主系统：

```javascript
import { router } from "@szkingdom.koca/template/router";

const routerPush = (data) => {
  const msg = {
    topic: "routerPush",
    uid: "",
    from: "koca",
    body: data,
  };
  window.parent.postMessage(msg, "*");
};

// iframe模式下
if (window?.__POWERED_BY_KOCA_MICRO__) {
  routerPush({
    path,
    query,
  });
} else {
  router.push({
    path,
    query,
  });
}
```
