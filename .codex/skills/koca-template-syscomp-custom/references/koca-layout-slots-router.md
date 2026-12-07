---
name: koca-layout-slots-router
description: KOCA TEMPLATE 项目中路由布局组件自定义配置方法，用于自定义整个框架布局结构。
---

## 编写指南

KOCA TEMPLATE 支持通过 `layoutSlots.routerLayout` 配置自定义整个路由布局组件，用于实现完全自定义的布局结构。

### 1. 重载路由布局组件

**重载整个路由布局：**
```ts
layoutSlots: {
  routerLayout: () => import("/@/custom-layout.vue")
}
```

### 2. 路由布局与导航栏模式的区别

**导航栏模式配置（menuSetting.type）：**
```ts
import { LayoutEnum } from "@szkingdom.koca/template/enums";

menuSetting: {
  type: LayoutEnum.MIX,  // 使用内置的混合模式
}
```

系统提供的导航栏模式：
- `LayoutEnum.SIDEBAR`: 左侧菜单模式
- `LayoutEnum.MIX_SIDEBAR_SUB`: 左侧菜单混合模式
- `LayoutEnum.MIX`: 顶部菜单混合模式
- `LayoutEnum.TOP_MENU`: 顶部菜单模式
- `LayoutEnum.FULLSCREEN`: 内容全屏模式

**路由布局自定义（layoutSlots.routerLayout）：**
```ts
layoutSlots: {
  routerLayout: () => import("/@/custom-layout.vue")
}
```

当配置了 `routerLayout` 后，会完全使用自定义的布局组件，不再使用系统内置的导航栏模式。

### 3. 自定义路由布局组件示例

**自定义布局组件：**
```vue
<template>
  <div class="custom-router-layout">
    <!-- 自定义顶部栏 -->
    <header class="custom-header">
      <CustomTopbar />
    </header>
    
    <!-- 自定义侧边栏 -->
    <aside class="custom-sidebar">
      <CustomSidebar />
    </aside>
    
    <!-- 内容区域 -->
    <main class="custom-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import CustomTopbar from './components/CustomTopbar.vue';
import CustomSidebar from './components/CustomSidebar.vue';
</script>

<style scoped>
.custom-router-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.custom-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
}

.custom-sidebar {
  width: 200px;
  background: #f0f0f0;
}

.custom-content {
  flex: 1;
  overflow: auto;
}
</style>
```

### 4. 使用场景

- **完全自定义布局**: 需要实现系统内置模式无法满足的布局结构时，使用 `routerLayout`
- **特殊布局需求**: 需要特殊的布局方式（如三栏布局、特殊响应式布局等）时，使用 `routerLayout`
- **品牌定制**: 需要完全符合品牌设计规范的布局时，使用 `routerLayout`

### 5. 注意事项

- **完全替换**: 配置 `routerLayout` 后，会完全替换系统内置的布局，需要自行实现所有布局功能
- **路由渲染**: 自定义布局组件中需要使用 `<router-view />` 来渲染路由内容
- **状态管理**: 如果需要使用框架的状态管理功能（如菜单、用户信息等），需要在自定义组件中自行集成
- **组件导入**: 使用动态导入 `() => import("...")` 的方式导入自定义组件
- **优先级**: `routerLayout` 的优先级高于 `menuSetting.type`，配置了 `routerLayout` 后，`menuSetting.type` 将不再生效

### 6. 与 menuSetting.type 的选择

**使用 menuSetting.type 的场景：**
- 系统内置的布局模式已经满足需求
- 只需要切换不同的内置布局模式
- 不需要完全自定义布局结构

**使用 routerLayout 的场景：**
- 系统内置的布局模式无法满足需求
- 需要完全自定义布局结构
- 需要特殊的布局交互方式
