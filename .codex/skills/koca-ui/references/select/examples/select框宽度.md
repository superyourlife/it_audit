### select框宽度

为`kui-select`设置`width`属性即可设置input框长度

通常如果输入框在form表单内，我们可以为form组件设置`input-width`属性来控制输入框的长度

我们亦可单独为input组件设置`input-width`属性，同时设置`width`和`input-width`时，`input-width`优先级更高

```vue
<template>
  <kui-select v-model="val" :options="options" width="300"></kui-select>
  <kui-form :model="form" :items="items" input-width="400"></kui-form>
  <kui-select
    v-model="val"
    :options="options"
    width="300"
    input-width="500"
  ></kui-select>
</template>

<script lang="ts" setup>
import { ref, reactive, computed } from "vue";
const val = ref("");

const options = [
  { value: 1, label: "JavaScriptJavaScriptJavaScriptJavaScript" },
  { value: 2, label: "Golang" },
  { value: 3, label: "Rust" },
  { value: 4, label: "Python" },
];
const form = reactive({
  name: "",
});
const items = computed(() => [
  {
    mold: "input",
    prop: "name",
    label: "姓名",
    clearable: true,
  },
]);
</script>
```
