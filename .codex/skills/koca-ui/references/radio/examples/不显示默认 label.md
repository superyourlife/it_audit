### 不显示默认 label

```vue
<template>
  <kui-switch
    v-model="showLabel"
    active-text="展示label"
    inactive-text="不展示label"
  ></kui-switch>
  <br />
  <kui-radio
    v-model="val"
    label="选中的值1"
    :show-label="showLabel"
  ></kui-radio>
  <kui-radio v-model="val" label="选中的值2" showLabel></kui-radio>
</template>
<script setup>
import { ref } from "vue";
const val = ref("");
const showLabel = ref(true);
</script>
```
