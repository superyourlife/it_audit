---
name: koca-layout-patterns
description: KOCA TEMPLATE 项目中常见的页面布局模式和实现方法。
---

## 编写指南

KOCA TEMPLATE 框架推荐使用 PageWrapper 配合 KOCA UI 的 kui-layout 组件来实现各种页面布局。本文档介绍常见的布局模式和实现方法。

### 1. 单栏布局

**布局结构：** 单一内容区域，无侧边栏和头部

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight contentBackground>
    <!-- 内容区域 -->
  </PageWrapper>
</template>
```

### 2. 侧边栏布局

**布局结构：** 左侧侧边栏 + 主内容区

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout is-block aside-width="200px">
      <template #aside>
        <!-- 侧边栏内容 -->
      </template>
      <div>
        <!-- 主内容区 -->
      </div>
    </kui-layout>
  </PageWrapper>
</template>
```

**关键属性：**
- `is-block`：使布局块级显示
- `aside-width`：设置侧边栏宽度

### 3. 头部布局

**布局结构：** 顶部头部 + 主内容区

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout is-block>
      <template #header>
        <!-- 头部内容 -->
      </template>
      <div>
        <!-- 主内容区 -->
      </div>
    </kui-layout>
  </PageWrapper>
</template>
```

### 4. 侧边栏 + 头部布局

**布局结构：** 左侧侧边栏 + 顶部头部 + 主内容区

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout aside-width="200px" is-block main-not-block is-part>
      <template #aside>
        <!-- 侧边栏内容 -->
      </template>
      <kui-layout is-block>
        <template #header>
          <!-- 头部内容 -->
        </template>
        <div>
          <!-- 主内容区 -->
        </div>
      </kui-layout>
    </kui-layout>
  </PageWrapper>
</template>
```

**关键属性：**
- `main-not-block`：主内容区不使用块级布局
- `is-part`：作为部分布局使用

### 5. 多行布局

**布局结构：** 侧边栏 + 多行主内容区

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout aside-width="200px" is-block main-not-block is-part>
      <template #aside>
        <!-- 侧边栏内容 -->
      </template>
      <kui-layout-field content-direction="row">
        <kui-layout-field is-block height="300px">
          <!-- 第一行内容 -->
        </kui-layout-field>
        <kui-layout-field is-block>
          <!-- 第二行内容 -->
        </kui-layout-field>
        <kui-layout-field is-block>
          <!-- 第三行内容 -->
        </kui-layout-field>
      </kui-layout-field>
    </kui-layout>
  </PageWrapper>
</template>
```

**关键属性：**
- `content-direction="row"`：内容方向为行（垂直排列）
- `height`：设置固定高度

### 6. 多列布局

**布局结构：** 多列内容区域

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout-field content-direction="column">
      <kui-layout-field is-block width="300px">
        <!-- 第一列内容 -->
      </kui-layout-field>
      <kui-layout-field is-block>
        <!-- 第二列内容 -->
      </kui-layout-field>
      <kui-layout-field is-block>
        <!-- 第三列内容 -->
      </kui-layout-field>
    </kui-layout-field>
  </PageWrapper>
</template>
```

**关键属性：**
- `content-direction="column"`：内容方向为列（水平排列）
- `width`：设置固定宽度

### 7. 注意事项

- **PageWrapper 必须使用：** 所有布局都必须包裹在 PageWrapper 组件中
- **固定高度：** 对于需要表格高度自适应的页面，必须使用 `fixedHeight contentFullHeight` 组合
- **布局组件：** kui-layout 和 kui-layout-field 是 KOCA UI 组件库提供的布局组件
- **嵌套布局：** 可以通过嵌套 kui-layout 和 kui-layout-field 实现复杂的布局结构
