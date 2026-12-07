### 显示 HTML 内容

内容属性可以设置为 HTML 字符串。

:::warning

`content`属性虽然支持传入 HTML 片段，但是在网站上动态渲染任意 HTML 是非常危险的，因为容易导致 XSS 攻击。 因此在`raw-content`打开的情况下，请确保 `content`的内容是可信的，永远不要将用户提交的内容赋值给`content`属性。

:::

```vue
<template>
  <kui-tooltip
    content="<span>The content can be <strong>HTML</strong></span>"
    raw-content
  >
    <kui-button type="">hover me</kui-button>
  </kui-tooltip>
</template>
```
