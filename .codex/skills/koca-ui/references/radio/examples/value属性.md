### value属性

如果`kui-radio`元素未设置`value`的值，那么将使用`label`的值作为`value`，`kui-radio-button` 元素同理。

```vue
<template>
  <div class="demo-space">
    <p>未设置value属性</p>
    <kui-radio v-model="selectedVa1" label="水果A"></kui-radio>
    <kui-radio v-model="selectedVa1" label="水果B"></kui-radio>
    <div>当前选中值：{{ selectedVa1 }}</div>
  </div>
  <div class="demo-space">
    <p>设置value属性</p>
    <kui-radio v-model="selectedVa2" label="水果A" value="apple"></kui-radio>
    <kui-radio v-model="selectedVa2" label="水果B" value="banana"></kui-radio>
    <div>当前选中值：{{ selectedVa2 }}</div>
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const selectedVa1 = ref("");
const selectedVa2 = ref("");
</script>

<style scoped>
.demo-space {
  margin-bottom: 2rem;
  padding: 1rem;
  border: 1px solid #eee;
}
</style>
```
