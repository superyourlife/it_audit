---
name: koca-page-wrapper
description: KOCA TEMPLATE 项目中 PageWrapper 组件的使用方法和属性配置。
---

## 编写指南

PageWrapper 是 KOCA TEMPLATE 框架提供的页面包裹组件，用于统一页面布局和样式管理。**所有页面必须使用 PageWrapper 组件包裹。**

### 1. 基本用法

**基本结构：**
```vue
<template>
  <PageWrapper>
    <!-- 页面内容 -->
  </PageWrapper>
</template>

<script setup lang="ts">
import { PageWrapper } from '@szkingdom.koca/template';
</script>
```

### 2. 核心属性

**fixedHeight：**
- 类型：`boolean`
- 默认值：`false`
- 说明：固定主体区域高度，使页面高度固定不随内容变化
- **使用场景：** 需要固定页面高度，特别是包含表格的查询管理页面

**contentFullHeight：**
- 类型：`boolean`
- 默认值：`false`
- 说明：主体区域是否占满整个屏幕高度
- **使用场景：** 需要页面内容区域占满整个视口高度

**contentBackground：**
- 类型：`boolean`
- 默认值：`-`
- 说明：为主体区域添加背景色
- **使用场景：** 需要区分内容区域和页面背景

**dense：**
- 类型：`boolean`
- 默认值：`false`
- 说明：为 true 将会取消主题区域 margin，使内容更紧凑
- **使用场景：** 需要紧凑布局，减少边距

**contentStyle：**
- 类型：`object`
- 默认值：`-`
- 说明：主体区域的内联样式对象
- **使用场景：** 需要自定义主体区域的样式

**contentClass：**
- 类型：`string`
- 默认值：`-`
- 说明：主体区域的 CSS 类名
- **使用场景：** 需要为主体区域添加自定义样式类

### 3. 常用组合

**固定高度且占满屏幕：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <!-- 页面内容 -->
  </PageWrapper>
</template>
```

**固定高度、占满屏幕并添加背景：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight contentBackground>
    <!-- 页面内容 -->
  </PageWrapper>
</template>
```

**紧凑布局：**
```vue
<template>
  <PageWrapper dense>
    <!-- 页面内容 -->
  </PageWrapper>
</template>
```

**自定义样式：**
```vue
<template>
  <PageWrapper 
    contentClass="custom-page-class"
    :contentStyle="{ padding: '20px' }"
  >
    <!-- 页面内容 -->
  </PageWrapper>
</template>
```

### 4. 注意事项

- **强制要求：** 所有页面必须使用 PageWrapper 组件包裹，这是 KOCA 框架的规范要求
- **固定高度场景：** 对于查询管理页面，通常需要同时设置 `fixedHeight` 和 `contentFullHeight` 属性
- **表格页面：** 包含表格的页面建议使用 `fixedHeight contentFullHeight` 组合，以便表格高度能够自适应窗口大小
