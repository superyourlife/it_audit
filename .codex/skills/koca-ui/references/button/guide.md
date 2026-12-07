## 填充按钮

用于突出，页面主功能操作。当需要突出或者强调时使用它。同时需要注意的是，一个模块区域只允许一个主要按钮。

```vue preview
<template>
  <div>
    <kui-button class="demo-btn-one">填充按钮</kui-button>
  </div>
</template>
<style>
.demo-btn-one :hover {
  opacity: 0.8;
}
</style>
```

## 描边按钮

描边按钮常见白底加文字的形式，在视觉强调程度上弱于填充按钮，通常与填充按钮搭配成组使用。

```vue preview
<template>
  <kui-button :type="null">描边按钮 </kui-button>
</template>
```

## 文本按钮

直接使用文字作为按钮；是视觉吸引力最弱的一个按钮，通常出现在表格操作栏、标题和字段旁等。

```vue preview
<template>
  <kui-button class="demo-btn-text" type="text">文字按钮 </kui-button>
</template>
<style>
.demo-btn-text :hover {
  opacity: 0.8;
}
</style>
```

## 虚框按钮

按钮边框线为虚线，常用于表单中的添加配置项。

```vue preview
<template>
  <kui-button style="border-style:dashed" type="default">虚框按钮</kui-button>
</template>
```

## 图标按钮

图标按钮由图标+文字或图标构成；通过图标可增强识别性，以便直观理解。

```vue preview
<template>
  <kui-button icon="kui-icon-plus">新增</kui-button>
  <kui-button :type="null" icon="kui-icon-edit">编辑</kui-button>
  <kui-button :type="null" icon="kui-icon-refresh-right"></kui-button>
</template>
```

## 加载中按钮

网络较慢、异部加载等显示加载中样式。

```vue preview
<template>
  <kui-button class="demo-btn-text" :loading="true">保存</kui-button>
  <kui-button class="demo-btn-text" :loading="true" type="default"
    >取消</kui-button
  >
</template>
```

## 禁用按钮

可自定义按钮宽度，常用于表单页面等。

```vue preview
<template>
  <kui-button disabled text="普通按钮"></kui-button>
  <kui-button type="success" disabled>成功按钮</kui-button>
  <kui-button type="warning" disabled>警告按钮</kui-button>
  <kui-button type="danger" disabled>危险按钮</kui-button><br /><br />
  <kui-button :type="null" disabled>白色按钮</kui-button>
  <kui-button type="info" disabled text="禁用按钮"></kui-button>
  <kui-button :type="null" disabled text="禁用按钮"></kui-button>
  <kui-button type="text" disabled text="禁用按钮"></kui-button>
</template>
```

## 带图标按钮

带图标的文字链接，增强辨识度。

```vue preview
<template>
  <kui-button
    style="margin:0 12px"
    type="text"
    text="链接"
    icon="kui-icon-link"
  ></kui-button>
  <kui-button
    type="text"
    style="margin:0 12px"
    color="black"
    text="编辑"
    icon="kui-icon-edit"
  ></kui-button>
  <kui-button
    type="text"
    style="margin:0 12px"
    color="black"
    text="查看"
    icon="kui-icon-view"
  ></kui-button>
</template>
```

## 按钮组合

1 个填充按钮 + 小于等于 4 个描边按钮

```vue preview
<template>
  <kui-button-group>
    <kui-button>填充按钮</kui-button>
    <kui-button type="default">描边按钮</kui-button>
    <kui-button type="default">描边按钮</kui-button>
    <kui-button type="default">描边按钮</kui-button>
    <kui-button type="default">描边按钮</kui-button>
  </kui-button-group>
</template>
```
