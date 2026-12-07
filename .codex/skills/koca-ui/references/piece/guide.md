## 基础片

类似提示框，可分为迷你、小、中。

```vue preview
<template>
  <div>
    <kui-piece size="default">文字内容（default）</kui-piece>
    <br />
    <kui-piece size="small">文字内容（small）</kui-piece>
    <br />
    <kui-piece size="large">文字内容（large）</kui-piece>
  </div>
</template>
```

## 不同状态

可根据不同场景进行状态展示，含默认、警告、成功。

```vue preview
<template>
  <div>
    <kui-piece>文字内容（默认）</kui-piece>
    <br />
    <kui-piece type="warning">文字内容（警告）</kui-piece>
    <br />
    <kui-piece type="success">文字内容（成功）</kui-piece>
  </div>
</template>
<!-- <script></script> -->
```

## 固定高度

内容较多时，可根据页面布局固定高度，便于查看。

```vue preview
<template>
  <kui-piece height="200">固定高度的提示片</kui-piece>
</template>
```

<!-- <title-com title="推荐/错误示范"></title-com>

暂无 -->
