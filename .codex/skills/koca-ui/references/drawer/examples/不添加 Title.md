### 不添加 Title

当你不需要标题的时候，你可以将标题移除。

通过 `withHeader` 属性为 false 来控制是否显示标题。 如果你的应用需要具备可访问性，请务必设置好 `title`。

```vue
<template>
  <kui-button type="primary" style="margin-left: 16px" @click="drawer = true">
    打开
  </kui-button>

  <kui-drawer v-model="drawer" title="我是标题" :with-header="false">
    <span>你好！</span>
  </kui-drawer>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
const drawer = ref(false)
</script>

```
