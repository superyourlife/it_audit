## 基础用法

只读表单样式。

```vue preview
<template>
  <kui-sform :model="model" :btnsInline="false" :items="items" :inline="false">
  </kui-sform>
</template>
<script>
export default {
  data() {
    return {
      model: {
        name: "小花",
        sex: 0,
        age: 16,
        date: "2020-04-10",
      },
      items: [
        {
          prop: "name",
          label: "姓名",
        },
        {
          prop: "sex",
          label: "姓别",
          options: [
            {
              value: 1,
              label: "男",
            },
            {
              value: 0,
              label: "女",
            },
          ],
        },
        {
          prop: "age",
          label: "年龄",
        },
        {
          prop: "date",
          label: "日期",
        },
      ],
    };
  },
  methods: {
    click2(val) {
      console.log(val);
      this.inline = !this.inline;
    },
  },
};
</script>
```

<!-- ## 表单分列

包含一列、两列。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

## 表单分组

表单项较多时，可将同纬度、有关联性、操作方式相同的表单项分成一组展示，同时提升视觉效果。

```vue preview
<template>
  <kui-sform
    :model="model"
    title="主标题"
    :inline="false"
    :btnsInline="false"
    :fieldArr="fieldArr"
    subTitle="副标题"
    :btns="btns"
    :items="items"
  >
  </kui-sform>
</template>
<script>
export default {
  data() {
    return {
      inline: true,
      fieldArr: [
        {
          title: "分组展示1",
          propArr: ["name", "age"],
        },
        {
          title: "分组展示2",
          propArr: ["sex", "date", "date1"],
        },
      ],
      model: {
        name: "小花",
        sex: 0,
        age: 16,
        date: "2020-04-10",
        date1: "2020-04-10",
      },
      items: [
        {
          prop: "name",
          label: "姓名",
        },
        {
          prop: "sex",
          label: "姓别",
          wrap: true,
          options: [
            {
              value: 1,
              label: "男",
            },
            {
              value: 0,
              label: "女",
            },
          ],
        },
        {
          prop: "age",
          label: "年龄",
        },
        {
          prop: "date",
          label: "日期",
        },
        {
          prop: "date1",
          label: "日期",
        },
      ],
    };
  },
  methods: {
    click2(val) {
      console.log(val);
      this.inline = !this.inline;
    },
  },
};
</script>
```
