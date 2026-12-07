### Table Layout

`table-layout`属性设置用于布局表格单元格、行和列的算法。

```vue
<template>
  <el-radio-group v-model="tableLayout">
    <el-radio-button label="fixed" />
    <el-radio-button label="auto" />
  </el-radio-group>
  <kui-table :data="tableData" :table-layout="tableLayout">
    <kui-table-column prop="date" label="Date" :showOverflowTooltip="false" />
    <kui-table-column prop="name" label="Name" :showOverflowTooltip="false" />
    <kui-table-column
      prop="address"
      label="Address"
      :showOverflowTooltip="false"
    />
  </kui-table>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const tableLayout = ref("fixed");

const tableData = [
  {
    date: "2016-05-03",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-02",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-04",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-01",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
];
</script>
```
