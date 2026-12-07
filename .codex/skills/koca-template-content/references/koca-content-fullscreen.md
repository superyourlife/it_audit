---
name: koca-content-fullscreen
description: KOCA TEMPLATE 中内容区域全屏的配置方式，用于页面嵌入或简化布局。
---

## 编写指南

当页面需要嵌入其他系统或仅展示内容区域时，可配置内容全屏，隐藏菜单、顶栏、多页签等框架元素。

### 1. 全局配置（projectSetting）

在 projectSetting 中配置 `fullContent`：

```ts
// projectSetting 配置
{
  fullContent: false  // 默认 false
}
```

- **`fullContent: true`**：全局启用内容全屏，取消菜单、顶栏、多页签等内容显示
- **适用场景**：页面嵌入其他系统，作为 iframe 嵌入时只需展示内容区域

### 2. 单路由配置（meta.layout）

通过路由的 `meta.layout` 对单个页面启用全屏：

```ts
{
  path: '/admin-basic/views/user/UserInfoManager/PwdReset',
  meta: {
    layout: 'fullcontent'
  }
}
```

### 3. 菜单链接配置

在菜单数据中配置 `metalayout=fullcontent`，该菜单对应的页面会以全屏模式渲染。

### 4. 使用 useFullContent 判断

通过 `useFullContent` 判断当前是否为全屏模式，用于条件渲染（如是否显示多页签）：

```ts
import { useFullContent } from '@szkingdom.koca/template/hooks';
import { useMultipleTabSetting } from '@szkingdom.koca/template/hooks';

const { getFullContent } = useFullContent();
const { getShowMultipleTab } = useMultipleTabSetting();

const getShowTabs = computed(() => {
  return unref(getShowMultipleTab) && !unref(getFullContent);
});
```
