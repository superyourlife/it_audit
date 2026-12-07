---
name: koca-layout-slots-tagbar
description: KOCA TEMPLATE 项目中多页签组件自定义配置方法，包括整体重载和工具图标配置。
---

## 编写指南

KOCA TEMPLATE 支持通过 `layoutSlots.tagbar` 配置自定义多页签组件，可以整体重载多页签，也可以配置多页签的工具图标。

### 1. 整体重载多页签

**简单重载：**
```ts
layoutSlots: {
  tagbar: () => import("/@/custom-tagbar.vue");
}
```

### 2. 配置多页签工具图标

**类型定义：**
```ts
export interface ToolItem {
  component: Component;
  class: string;
  props: object;
}

tagbar?:
  | Component
  | {
      tools: (string | ToolItem)[];
    };
```

**默认工具图标配置：**
```ts
import { TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  tagbar: {
    tools: [
      TagbarToolEnum.REFRESH,  // 刷新
      TagbarToolEnum.REDO,     // 重做
      TagbarToolEnum.CLOSE,    // 关闭
      TagbarToolEnum.FULLSCREEN, // 全屏
    ],
  }
}
```

**删除工具图标：**
```ts
layoutSlots: {
  tagbar: {
    tools: [
      TagbarToolEnum.REFRESH,
      TagbarToolEnum.REDO,
      // 移除了 TagbarToolEnum.CLOSE
    ],
  }
}
```

**自定义工具图标组件：**
```ts
layoutSlots: {
  tagbar: {
    tools: [
      { 
        component: () => import("/@/layouts/custom-tagbar-tool.vue"),
        class: "custom-tool",
        props: {}
      },
      TagbarToolEnum.REFRESH,
      TagbarToolEnum.REDO,
    ],
  }
}
```

**混合使用字符串和自定义组件：**
```ts
import { TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  tagbar: {
    tools: [
      TagbarToolEnum.REFRESH,
      { component: () => import("/@/custom-tool.vue"), class: "", props: {} },
      TagbarToolEnum.CLOSE,
    ],
  }
}
```

### 3. 使用场景

- **整体替换**: 需要完全自定义多页签外观和行为时，使用整体重载
- **工具定制**: 只需要修改多页签的工具图标时，使用 `tools` 配置
- **功能扩展**: 需要添加自定义工具功能时，使用自定义组件配置

### 4. 注意事项

- **工具顺序**: 通过调整 `tools` 数组顺序可调整工具图标的展示顺序
- **组件导入**: 使用动态导入 `() => import("...")` 的方式导入自定义组件
- **类型支持**: `tools` 支持字符串枚举值（如 `TagbarToolEnum.REFRESH`）或 `ToolItem` 对象
