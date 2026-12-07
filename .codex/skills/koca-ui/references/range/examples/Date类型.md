### Date 类型

使用 `mold: "date"` 配置前后输入框为日期类型，适用于日期范围选择场景。

```vue
<template>
  <div>
    <p>range:{{ range3 }}</p>
    <kui-range
      v-model="range3"
      :begin="begin3"
      :end="end3"
      separator=" - "
      tips="提示信息"
      @change="handleChange"
    >
    </kui-range>
  </div>
</template>
<script lang="ts" setup>
import { ref } from "vue";
const range3 = ref(["20190101", "20191010"]);
const begin3 = ref({ mold: "date" });
const end3 = ref({ mold: "date" });
const handleChange = (val) => {
  console.log(val);
};
</script>
```
