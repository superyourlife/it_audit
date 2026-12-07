### 表格的行添加 class

通过 `row-class-name` 给行添加 `class` ，支持传入 `string` 和 `function`

```vue
<template>
  <kui-table
    height="300"
    :items="columns"
    :data="data"
    use-virtual
    :row-class-name="setRowClassName"
  ></kui-table>
</template>
<script setup>
import { reactive } from "vue";
import { generateColumns, generateData } from "./utils";

const columns = reactive(generateColumns(10));

columns[4].fixed = "left";

const data = generateData(columns, 1000);

function setRowClassName({ row, rowIndex }) {
  return rowIndex % 2 === 0 ? "even" : "odd";
}
</script>
<style>
.odd {
  background-color: burlywood;
}
</style>
```
