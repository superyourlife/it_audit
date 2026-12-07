### Number 类型

使用 `mold: "number"` 配置前后输入框为数字类型，支持 `max`、`min` 设置范围。

```vue
<template>
  <div>
    <p>range:{{ range }}</p>
    <kui-range
      v-model="range"
      :begin="begin"
      :end="end"
      separator=" - "
      tips="提示信息"
      width="200px"
      @change="handleChange"
    >
    </kui-range>
  </div>
</template>
<script lang="ts" setup>
import { ref } from "vue";
const range = ref([6, 8]);
const begin = ref({ mold: "number", max: 9, min: 0 });
const end = ref({ mold: "number", max: 19, min: 0 });
const handleChange = (val) => {
  console.log(val);
};
</script>
```
