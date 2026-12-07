---
name: koca-layout-slots-logo
description: KOCA TEMPLATE 项目中 Logo 组件自定义配置方法，包括图片替换和组件重载两种方式。
---

## 编写指南

KOCA TEMPLATE 支持两种 Logo 配置方式：替换 Logo 图片或重载 Logo 组件。

### 1. 替换 Logo 图片

**步骤 1：放置 Logo 图片**

将 Logo 图片放在 `src/assets/images` 目录下：

```bash
├── src
│ ├── assets 
│ │ ├── images 
│ │ │ ├── logo.png           # 正常状态 Logo
│ │ │ └── logo-collapsed.png  # 折叠状态 Logo
```

**步骤 2：修改配置文件**

修改 `config/config.json` 文件：

```json
{
  "APP_LOGO": "logo.png",
  "APP_COLLAPSED_LOGO": "logo-collapse.png"
}
```

### 2. 重载 Logo 组件

**重载 Logo 组件：**
```ts
layoutSlots: {
  logo: () => import("/@/src/layouts/logo.vue")
}
```

**隐藏 Logo：**
```ts
layoutSlots: {
  logo: () => import("/@/src/layouts/logo.vue")
},
showLogo: false  // 隐藏 Logo
```

**完整示例：**
```ts
import { HeaderToolEnum } from "@szkingdom.koca/template/enums";
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  layoutSlots: {
    logo: () => import("/@/kace-layout/customLogo.vue"),
  },
  showLogo: true,  // 显示 Logo
};

export default setting;
```

### 3. 自定义 Logo 组件示例

**自定义 Logo 组件：**
```vue
<template>
  <div class="custom-logo">
    <img :src="logoUrl" alt="Logo" />
    <span class="logo-text">{{ logoText }}</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useMenuSetting } from '@szkingdom.koca/template/hooks';

const { getCollapsed } = useMenuSetting();

const logoUrl = computed(() => {
  return getCollapsed.value 
    ? '/src/assets/images/logo-collapsed.png'
    : '/src/assets/images/logo.png';
});

const logoText = computed(() => {
  return getCollapsed.value ? 'KOCA' : 'KOCA TEMPLATE';
});
</script>

<style scoped>
.custom-logo {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
}
</style>
```

### 4. 两种方式对比

**图片替换方式：**
- ✅ 简单快速，只需替换图片文件
- ✅ 适合只需要更换 Logo 图片的场景
- ❌ 无法自定义 Logo 的交互行为
- ❌ 无法添加额外的元素（如文字、动画等）

**组件重载方式：**
- ✅ 完全自定义 Logo 的外观和行为
- ✅ 可以添加额外的元素和交互
- ✅ 可以根据菜单折叠状态动态调整
- ❌ 需要编写自定义组件代码

### 5. 使用场景

- **简单替换**: 只需要更换 Logo 图片时，使用图片替换方式
- **完全自定义**: 需要自定义 Logo 外观、添加文字或动画时，使用组件重载方式
- **动态 Logo**: 需要根据菜单状态动态显示不同 Logo 时，使用组件重载方式

### 6. 注意事项

- **图片路径**: 图片路径相对于 `src/assets/images` 目录
- **折叠状态**: 如果使用图片替换方式，需要提供正常和折叠两种状态的图片
- **组件导入**: 使用动态导入 `() => import("...")` 的方式导入自定义组件
- **显示控制**: 使用 `showLogo: false` 可以隐藏 Logo，但需要先配置 `layoutSlots.logo`
