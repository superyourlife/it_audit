### 设置 z-index

使用`z-index`自定义 dialog 的 zIndex 层级

```vue
<template>
  <kui-button @click="dialogVisible = true">点击打开对话框</kui-button>
  <kui-dialog
    ref="kDialog"
    title="我是对话框标题"
    v-model="dialogVisible"
    :z-index="2000"
  >
    我是对话框内容
  </kui-dialog>
</template>

<script lang="ts" setup>
import { ref } from "vue";
const dialogVisible = ref(false);
</script>
```
