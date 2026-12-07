## 基础大数据表格

Table 表格的组合。

```vue preview
<template>
  <kui-big-data-table
    :columns="columns"
    :data="data"
    :width="700"
    :height="400"
    fixed
  />
</template>

<script lang="ts" setup>
import { ref } from "vue";
const generateData = (length = 200, prefix = "row-") => {
  return Array.from({ length }).map((_, ind) => {
    return {
      id: `${prefix}${ind}`,
      "column-0": `column-0 ${ind}`,
      "column-1": `column-1 ${ind}`,
      "column-2": `column-2 ${ind}`,
    };
  });
};

const handleAdd = (...args) => {
  console.log("add");
  console.log(args);
};

const columns = [
  {
    type: "selection",
  },
  {
    type: "index",
  },
  {
    prop: "column-0",
    label: "Column 0",
    width: 150,
  },
  {
    prop: "column-1",
    label: "Column 1",
    width: 150,
  },
  {
    prop: "column-2",
    label: "Column 2",
    width: 150,
  },
  {
    prop: "column-3",
    label: "Column 3",
    width: 150,
  },
  {
    type: "button",
    width: 200,
    btns: [
      {
        text: "新增",
        click: handleAdd,
      },
      {
        text: "编辑",
      },
      {
        text: "删除",
      },
      {
        text: "测试1",
      },
      {
        text: "测试2",
      },
    ],
  },
];

const data = generateData(1000);
</script>
```
