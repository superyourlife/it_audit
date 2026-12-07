## 基础用法

支持单选按钮，同时也支持切换为其他输入类型，如输字输入、日期输入。

```vue preview
<template>
  <div>
    <kui-form ref="form" :model="model" :items="items"></kui-form>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      model: {
        expandFlag: true,
        expandNum: 1,
        expandArr: [],
        change2: 0,
        change1: 0,
        day: 1,
      },
      items: [
        {
          mold: "radio-group",
          prop: "day",
          isButton: true,
          options: [
            { value: 1, label: "选项一" },
            { value: 2, label: "选项二" },
            { value: 3, label: "选项三" },
          ],
        },
        {
          mold: "number",
          prop: "day",
        },
      ],
    };
  },
  methods: {},
};
</script>
```
