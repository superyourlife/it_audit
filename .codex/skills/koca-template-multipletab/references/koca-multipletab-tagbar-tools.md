---
name: koca-multipletab-tagbar-tools
description: KOCA TEMPLATE 多页签图标工具栏配置，通过 layoutSlots.tagbar.tools 增加、删除或修改页签栏工具图标。
---

## 编写指南

通过 `projectSetting.layoutSlots.tagbar.tools` 配置多页签图标工具栏。使用 `TagbarToolEnum` 枚举或自定义组件。

### 默认配置

```ts
import { TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  tagbar: {
    tools: [
      TagbarToolEnum.REFRESH,   // 刷新
      TagbarToolEnum.QUICK,    // 快捷面板
      TagbarToolEnum.FULLSCREEN // 全屏
    ],
  },
}
```

### 删除配置项

移除全屏按钮示例：

```ts
layoutSlots: {
  tagbar: {
    tools: [
      TagbarToolEnum.REFRESH,
      TagbarToolEnum.QUICK,
    ],
  }
}
```

### 修改或新增自定义组件

```ts
layoutSlots: {
  tagbar: {
    tools: [
      { component: () => import("/@/layouts/customFull.vue") },   // 自定义全屏
      { component: () => import("/@/layouts/customTimer.vue") },   // 自定义日期显示
      TagbarToolEnum.REFRESH,
      TagbarToolEnum.QUICK,
    ],
  }
}
```

### 注意事项

- `tagbar` 对应多页签栏，`topbar` 对应顶栏，两者配置互不影响
- 通过调整 `tools` 数组顺序可改变图标展示顺序
- 自定义组件需返回有效的 Vue 组件
- 配置修改后需清空 sessionStorage 以生效
