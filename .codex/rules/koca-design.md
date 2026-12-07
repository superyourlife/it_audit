---
trigger: always_on
---

# koca前端页面设计准则

## 常见布局

`koca-ui`提供了用于布局的容器组件，方便快速搭建页面的基本结构。当**页面或页面内区域指定了如下布局时，可参考示例代码及对应组件文档**，完成布局。

### 左右布局示例

使用`aside`插槽来实现左右布局，`aside-width`设置左边布局的宽度 is-block是否block模块，是的话，将给aside,默认插槽,header,footer元素加上边距以及白色底色。可配置`is-reverse`反转`aside`和内容的方向。

```vue
<template>
  <kui-layout
    aside-width="200px"
    is-block
    main-not-block
    is-part
    minWidth="300px"
    minHeight="400px"
  >
    <template #aside>Aside</template>
    content
  </kui-layout>
</template>
```

### 上中下布局示例

```vue
<template>
  <kui-layout height="300" is-block>
    <template #header>
      <div>头部</div>
    </template>
    <div>内容</div>
    <template #footer>
      <div>尾部</div>
    </template>
  </kui-layout>
</template>
```

### 上下布局示例

```vue
<template>
  <kui-layout height="300" is-block>
    <template #header>
      <div>头部</div>
    </template>
    <div>内容</div>
  </kui-layout>
</template>
```

### 复杂布局示例（layout组件相互嵌套）
整体左右布局，内容区域上中下布局。

```vue
<template>
  <div class="layout-demo">
    <kui-layout
      aside-width="200px"
      is-block
      main-not-block
      is-part
      minWidth="300px"
      minHeight="400px"
    >
      <template #aside>Aside</template>
      <kui-layout height="300" is-block style="height:100%;">
        <template #header>
          <div>头部</div>
        </template>
        内容
        <template #footer>
          <div>尾部</div>
        </template>
      </kui-layout>
    </kui-layout>
  </div>
</template>
```
