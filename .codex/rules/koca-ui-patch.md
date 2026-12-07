---
trigger: always_on
---

# koca-ui 组件库用法最佳实践

## kui-icon

用法一：结合 kui-icon 使用

`kui-icon`为图标提供额外的属性，提供的详细属性请继续阅读

```vue
<template>
  <kui-icon :size="20">
    <Keyboard />
  </kui-icon>
</template>

<script setup lang="ts">
  import { Keyboard } from "@szkingdom.koca/icons-vue";
</script>
```

## kui-form

1. 当使用items的方式配置表单项，且需要插槽（没法配置的方式实现表单项）渲染表单项时，插槽的用法可参考：

````vue
<template>
  <kui-form :model="model1" :items="items1" item-width="300" label-width="100">
    <template #disabled="item">
      // 注意此处作用域插槽获取值的方式
      <kui-radio-group v-model="model1.disabled" :options="item.options"></kui-radio-group>
    </template>
  </kui-form>
</template>
<script lang="ts" setup>
  import { ref, reactive } from "vue";
  import { KuiMessage } from "@szkingdom.koca/ui";
  const model1 = reactive({
    disabled: false,
  });
  const items1 = reactive([
    {
      mold: "radio-group",
      prop: "disabled",
    },
  ]);
</script>
``` 2. 当使用items的方式配置表单项，moldProps可配置的内容和mold对应的控件属性一致； 3.
插槽只能配置表单项，不能配置按钮； 4.
当需要作为【搜索区域】使用（带查询、重置按钮）时，可优先考虑使用btns属性。
````
