### 扩展的value类型

设置`active-value`和`inactive-value`属性，接受`Boolean`, `String`或`Number`类型的值。 接受`Boolean`, `String`或`Number`类型的值。

```vue
<template>
  <el-tooltip :content="'Switch value: ' + value" placement="top">
    <kui-switch
      v-model="value"
      active-color="#13ce66"
      inactive-color="#ff4949"
      active-value="100"
      inactive-value="0"
    />
  </el-tooltip>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value = ref("100");
</script>
```
