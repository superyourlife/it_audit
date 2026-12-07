### 单元格 tooltip 属性设置<VersionTag>V4.4.0</VersionTag>

默认情况下，单元格内容超出后显示的 tooltip 自带一个复制按钮，通过配置 `tooltip-options` 中 `copy` 属性来关闭

:::warning
**注意**

在 V4.4.0 版本中，默认关闭复制按钮；后续版本默认开启
:::

```vue
<template>
  <kui-table
    ref="multipleTableRef"
    :data="tableData"
    :items="items"
    border
    style="width: 100%"
    :tooltip-options="{ copy: false }"
  />
</template>

<script lang="ts" setup>
import { ref } from "vue";
const multipleTableRef = ref();
const tableData = [
  {
    date: "2016-05-02",
    name: "王小虎",
    address: "上海市普陀区金沙江路 1518 弄",
  },
  {
    date: "2016-05-04",
    name: "王小虎",
    address: "上海市普陀区金沙江路 1517 弄",
  },
  {
    date: "2016-05-01",
    name: "王小虎",
    address: "上海市普陀区金沙江路 1519 弄",
  },
  {
    date: "2016-05-03",
    name: "王小虎",
    address: "上海市普陀区金沙江路 1516 弄",
  },
];
const items = [
  { type: "index", label: "序号", index: 1, width: 80 },
  {
    prop: "date",
    label: "日期",
  },
  {
    prop: "name",
    label: "姓名",
  },
  {
    prop: "address",
    label: "地址",
    width: 120,
  },
  {
    type: "button",
    label: "操作",
    width: 260,
    btns: [
      {
        text: "按钮1",
        click(row, column, $index) {
          console.log(row, column, $index);
        },
      },
      {
        text: "按钮2",
      },
      {
        text: "按钮3",
      },
      {
        text: "按钮4",
      },
      {
        text: "按钮5",
      },
    ],
  },
];
</script>
```
