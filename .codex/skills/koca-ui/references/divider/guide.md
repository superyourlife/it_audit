## 水平分割线

对不同章节的文本段落进行分割。

```vue preview
<template>
  <div class="demo-divider-basic">
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider></kui-divider>
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider></kui-divider>
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider></kui-divider>
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
  </div>
</template>
<style>
.demo-divider-basic {
  width: 559px;
  padding: 20px;
  border: 30px solid rgb(240, 240, 240);
}
</style>
```

## 垂直分割线

通常用来做行内的垂直分割线，不能带文字。

```vue preview
<template>
  <div>
    <span>正直</span>
    <kui-divider direction="vertical"></kui-divider>
    <span>进取</span>
    <kui-divider direction="vertical"></kui-divider>
    <span>协作</span>
    <kui-divider direction="vertical"></kui-divider>
    <span>创造</span>
  </div>
</template>
```

## 带文案分割线

带文案分割线

```vue preview
<template>
  <div class="demo-divider-basic">
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider content-position="left"><b>Text</b></kui-divider>
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider><b>Text</b></kui-divider>
    <span
      >A design is a plan or specification for the construction of an
      object.</span
    >
    <kui-divider content-position="right"><b>Text</b></kui-divider>
  </div>
</template>
```
