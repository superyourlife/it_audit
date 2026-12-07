### 文本过长tooltip

配置`show-tooltip`文本过长可显示文字提示

配置`tooltip-max-width`过长时显示的文字提示的最大宽度

```vue
<template>
  <kui-input
    v-model="input"
    placeholder="请输入内容"
    required
    show-tooltip
    tooltip-max-width="200"
    @input="handleInput"
    clearable
  />
</template>
<script lang="ts" setup>
import { ref } from 'vue'
const input = ref('请输入内容请输入内容请输入内容请输入内容请输入内容请输入内容')
const handleInput = (val:any) => {
  console.log(val)
}
</script>

```
