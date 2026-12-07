### 表格单元格的Tooltip

```vue
<template>
  <kui-table height="300" :items="columns" :data="data" use-virtual></kui-table>
</template>
<script setup>
import { reactive, h } from "vue";
import { generateColumns, generateData } from "./utils";

const tempColumns = generateColumns(10);

const columns = tempColumns.map((item, index) => {
  if (index === 0) {
    return {
      ...item,
      renderCell: () => {
        return h(
          "span",
          { style: "color: red" },
          "This is a tooltipThis is a tooltipThis is a tooltipThis is a tooltip",
        );
      },
    };
  }
  return item;
});

const data = generateData(columns, 1000);
</script>
```
