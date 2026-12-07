---
name: koca-multipletab-config
description: KOCA TEMPLATE 多页签相关配置（multiTabsSetting），控制页签显示、缓存、拖拽等行为。
---

## 编写指南

通过 `projectSetting.multiTabsSetting` 配置多页签的显示与行为。在 `projectSetting` 或 `bootstrap` 的 `customProjectSetting` 中配置。

### 配置项

```ts
multiTabsSetting: {
  cache: true,      // 是否缓存页签内容
  show: true,       // 是否显示多页签
  canDrag: true,    // 是否支持拖拽排序页签
  showQuick: true,  // 是否开启快速操作
  showRedo: true,  // 是否显示刷新按钮
  showFold: true,  // 是否显示折叠按钮
  favorMenu: false, // 菜单收藏功能开关
}
```

### 配置说明

| 配置项 | 类型 | 说明 |
|--------|------|------|
| cache | boolean | 是否缓存页签内容（keep-alive） |
| show | boolean | 是否显示多页签区域 |
| canDrag | boolean | 是否允许拖拽排序页签 |
| showQuick | boolean | 是否显示快捷操作面板 |
| showRedo | boolean | 是否显示刷新按钮 |
| showFold | boolean | 是否显示折叠按钮 |
| favorMenu | boolean | 菜单收藏功能开关 |

### 使用场景

- 嵌入式页面需要隐藏多页签：设置 `show: false`
- 需要避免页签内容重复请求：设置 `cache: true`
- 需要用户自定义页签顺序：设置 `canDrag: true`
- 需要精简页签工具栏：设置 `showRedo: false` 或 `showFold: false`
