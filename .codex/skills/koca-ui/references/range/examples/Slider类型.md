### Slider 类型

使用 `mold: "slider"` 配置前后输入框为滑块类型，可通过 `width` 控制滑块宽度。

```vue
<template>
  <div>
    <p>range:{{ range2 }}</p>
    <kui-range
      v-model="range2"
      width="280"
      :begin="begin2"
      :end="end2"
      separator=" - "
      tips="提示信息"
      @change="handleChange"
    >
    </kui-range>
  </div>
</template>
<script lang="ts" setup>
import { ref } from "vue";
const range2 = ref([6, 8]);
const begin2 = ref({ mold: "slider", max: 9, min: 0, width: "40px" });
const end2 = ref({ mold: "slider", max: 19, min: 0, width: "40px" });
const handleChange = (val) => {
  console.log(val);
};
</script>
```
