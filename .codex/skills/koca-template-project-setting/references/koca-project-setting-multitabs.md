---
name: koca-project-setting-multitabs
description: KOCA TEMPLATE 多页签相关配置（multiTabsSetting）
---

## 多页签相关配置

通过 `multiTabsSetting` 配置多页签的显示、缓存、拖拽等功能。

### 配置项

```typescript
multiTabsSetting: {
  cache: true,
  // Turn on
  show: true,
  // Is it possible to drag and drop sorting tabs
  canDrag: true,
  // Turn on quick actions
  showQuick: true,
  // Whether to show the refresh button
  showRedo: true,
  // Whether to show the collapse button
  showFold: true,
  // 菜单收藏功能开关
  favorMenu: false,
  // 是否取消圆角
  noBorderRadius: false, // V4.7.0
  // 页签打开过多的提示开关
  excessiveTipEnabled: false, // V5.3.0
  // 页签过多提示的页签阈值
  excessiveThreshold: 20, // V5.3.0
  // 提示中删除最早打开多少页签
  deletePreviousNum: 10, // V5.3.0
}
```

### 配置说明

- **cache**: 是否缓存页签内容
- **show**: 是否显示多页签
- **canDrag**: 是否可以拖拽排序页签
- **showQuick**: 是否开启快速操作
- **showRedo**: 是否显示刷新按钮
- **showFold**: 是否显示折叠按钮
- **favorMenu**: 菜单收藏功能开关
- **noBorderRadius**: 是否取消圆角（V4.7.0）
- **excessiveTipEnabled**: 页签打开过多的提示开关（V5.3.0）
- **excessiveThreshold**: 页签过多提示的页签阈值（V5.3.0）
- **deletePreviousNum**: 提示中删除最早打开多少页签（V5.3.0）

### 使用场景

- **控制页签显示**: 通过 `show` 控制是否显示多页签
- **启用页签缓存**: 通过 `cache` 控制是否缓存页签内容
- **启用拖拽排序**: 通过 `canDrag` 控制是否可以拖拽排序页签
- **配置页签限制**: 通过 `excessiveTipEnabled` 和 `excessiveThreshold` 配置页签数量限制
