---
name: micro-frontend-multiple-apps
description: KOCA TEMPLATE 在一个路由页面嵌入多个子应用的方法
---

## 概述

在一个路由页面中可以嵌入多个子应用，使用 `WujieSubAppPlaceholder` 组件实现。

## 配置步骤

### 1. 主应用配置子应用列表信息

在 `config/micro.wujie.json` 中配置多个子应用：

```javascript
// 路径：${workspaceFolder}/config/micro.wujie.json
{
  "USE_MICRO_FRAME": "wujie",
  "MICRO_APPS": [
    {
      "name": "admin-basic",
      "entries": {
        "dev": "//localhost:7001/apps/admin-basic/",
        "prod": "http://localhost:7001/admin-basic/"
      },
      "prefixPath": "#/admin-basic",
      "alive": true
    },
    {
      "name": "gateway",
      "entries": {
        "dev": "//localhost:7003/apps/gateway/",
        "prod": "http://localhost:7003/gateway/"
      },
      "prefixPath": "#/gateway",
      "alive": true
    }
  ]
}
```

### 2. 启动主应用

```bash
pnpm serve.main
```

**注意**：修改 `micro.wujie.json` 文件后，需要重新启动 `pnpm serve.main` 命令。

### 3. 启动子应用

分别启动各个子应用（如 gateway、admin-basic）

### 4. 使用 WujieSubAppPlaceholder 组件

在一个页面内集成多个子应用：

```vue
<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <h2 class="p-20px">展示多个子应用</h2>
    <div class="split-pane">
      <splitpane :splitSet="settingLR">
        <template #paneL>
          <SubAppPlaceholder url="/admin-basic/views/user/UserInfoManager" />
        </template>
        <template #paneR>
          <div class="dv-b">
            <SubAppPlaceholder url="/gateway/views/manage/KongConnections" />
          </div>
        </template>
      </splitpane>
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
import splitpane, { ContextProps } from "@szkingdom.koca/template/components/SplitPane";
import SubAppPlaceholder from "@szkingdom.koca/template/micro/WujieSubAppPlaceholder.vue";
import { reactive } from "vue";

const settingLR: ContextProps = reactive({
  minPercent: 20,
  defaultPercent: 40,
  split: "vertical",
});
</script>
```

**关键点**：
- 使用 `SubAppPlaceholder` 组件，通过 `url` 属性指定子应用的页面路径
- 可以结合 `splitpane` 等布局组件实现多个子应用的并排展示
- 每个 `SubAppPlaceholder` 对应一个子应用的页面
