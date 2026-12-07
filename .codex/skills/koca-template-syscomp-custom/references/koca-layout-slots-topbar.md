---
name: koca-layout-slots-topbar
description: KOCA TEMPLATE 项目中顶栏组件自定义配置方法，包括整体重载、工具图标配置、customSpace 配置等。
---

## 编写指南

KOCA TEMPLATE 支持通过 `layoutSlots.topbar` 配置自定义顶栏组件，可以整体重载顶栏，也可以部分重载顶栏的各个子组件。

### 1. 整体重载顶栏

**简单重载：**
```ts
layoutSlots: {
  topbar: () => import("/@/custom-topbar.vue");
}
```

### 2. 部分重载顶栏组件

**配置顶栏的各个部分：**
```ts
layoutSlots: {
  topbar: {
    index: () => import("/@/custom-index.vue"),           // 顶栏首页组件
    tenantSelect: () => import("/@/custom-tenant.vue"),   // 租户选择器
    settingDrawer: () => import("/@/custom-setting.vue"), // 设置抽屉
    customSpace: () => import("/@/custom-space.vue"),     // 自定义空间
    tools: [                                              // 工具图标
      HeaderToolEnum.SEARCH,
      HeaderToolEnum.FULLSCREEN,
    ],
  }
}
```

### 3. 自定义顶栏右侧工具图标

**ToolItem 类型定义：**
```ts
export interface ToolItem {
  component: Component;
  class: string;
  props: object;
}
```

**默认工具图标配置：**
```ts
import { HeaderToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH,    // 菜单搜索
      HeaderToolEnum.FULLSCREEN, // 浏览器全屏
      HeaderToolEnum.LOCALE,     // 国际化翻译器
      HeaderToolEnum.MESSAGE,    // 消息通知（默认关闭）
      HeaderToolEnum.ABOUT,     // 关于
    ],
  }
}
```

**删除工具图标：**
```ts
layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH,    // 保留菜单搜索
      HeaderToolEnum.FULLSCREEN, // 保留浏览器全屏
      HeaderToolEnum.ABOUT,     // 保留关于
      // 移除了 HeaderToolEnum.LOCALE
    ],
  }
}
```

**自定义工具图标组件：**
```ts
layoutSlots: {
  topbar: {
    tools: [
      { 
        component: () => import("/@/layouts/customSearch.vue"),
        class: "custom-search",
        props: {}
      },
      { 
        component: () => import("/@/layouts/customTimer.vue"),
        class: "custom-timer",
        props: {}
      },
      HeaderToolEnum.FULLSCREEN,
      HeaderToolEnum.ABOUT,
    ],
  }
}
```

**混合使用字符串和自定义组件：**
```ts
layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH,
      { component: () => import("/@/custom-tool.vue"), class: "", props: {} },
      HeaderToolEnum.FULLSCREEN,
    ],
  }
}
```

**注意**: 通过调整数组顺序可调整工具图标的展示顺序。

### 4. 配置 customSpace 自定义空间

`customSpace` 允许在顶栏添加自定义组件，可配置在顶栏左中右显示。

**配置 customSpace：**
```ts
layoutSlots: {
  topbar: {
    customSpace: () => import("/@/custom-space.vue"),
  }
},
headerSetting: {
  customSpacePlacement: "left" | "middle" | "right", // 设置位置
}
```

**完整示例：**
```ts
layoutSlots: {
  topbar: {
    customSpace: () => import("/@/layouts/custom-banner.vue"),
  }
},
headerSetting: {
  customSpacePlacement: "middle", // 显示在中间
}
```

### 5. 关闭关于功能

通过移除 `HeaderToolEnum.ABOUT` 或不在 tools 中包含它来关闭关于功能：

```ts
import { HeaderToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH,
      HeaderToolEnum.FULLSCREEN,
      HeaderToolEnum.LOCALE,
      // 移除了 HeaderToolEnum.ABOUT
    ],
  }
}
```

### 6. 使用场景

- **整体替换**: 需要完全自定义顶栏外观和行为时，使用整体重载
- **部分定制**: 只需要修改顶栏的某个部分（如工具图标、Logo 等）时，使用部分重载
- **工具扩展**: 需要添加自定义工具图标时，使用 `tools` 配置
- **空间扩展**: 需要在顶栏添加自定义内容区域时，使用 `customSpace` 配置
