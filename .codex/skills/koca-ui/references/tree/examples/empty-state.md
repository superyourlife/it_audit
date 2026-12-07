### 空状态

当数据为空时可配置`empty-text`设置空数据文案，默认为暂无内容

```vue
<template>
  <kui-tree :data="[]"> </kui-tree>
  <kui-tree :data="[]" empty-text="暂无数据"> </kui-tree>
</template>
```
