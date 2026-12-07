### 图片加载失败的 fallback 行为

当展示类型为图片的时候，图片加载失败的 fallback 行为

```vue
<template>
  <div class="demo-type">
    <kui-avatar :size="60" src="https://empty" @error="errorHandler">
      <img
        src="https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png"
      />
    </kui-avatar>
  </div>
</template>

<script lang="ts" setup>
const errorHandler = () => true;
</script>
```
