### 表格设置 select 用法

在`items`选项中`mold`设置为 `select` ，在 `props` 选项中按照 `kui-select` 中的配置进行设置。如果需要使用 `dict` 字典，则在 `props` 中设置 `dict` 。默认情况下，配置了 `dict` 或者 `options` 后显示的数据为 `value` ,因此，当设置了 `mold` 是 `select` 建议通过设置 `formatter` 方法自定义单元格显示。

```vue
<template>
  <kui-table-edit
    ref="kuiTableEditRef"
    :data="data.value"
    :items="items"
    draggable
    @save="saveData"
    @rowSave="rowSave"
    @onAdd="onAdd"
  ></kui-table-edit>
</template>
<script lang="ts" setup>
import { reactive, ref } from "vue";
const data = reactive({
  value: [
    {
      xuehao: "1",
      name: "张三",
      age: "1",
      score: "99",
    },
  ],
});
const kuiTableEditRef = ref();
const items = [
  {
    prop: "xuehao",
    label: "学号",
    width: "250px",
  },
  {
    prop: "name",
    label: "姓名",
    width: "250px",
  },
  {
    prop: "age",
    label: "年龄",
    width: "250px",
    mold: "select",
    formatter: (data, item) => {
      return item.label;
    },
    props: {
      options: [
        {
          label: "25岁",
          value: "1",
        },
        {
          label: "26岁",
          value: "2",
        },
        {
          label: "27岁",
          value: "3",
        },
      ],
    },
    events: {
      onChange: changeAge,
    },
  },
  {
    prop: "score",
    label: "成绩",
    width: "250px",
  },
];
function saveData(data) {
  console.log(data);
}

function rowSave(row) {
  console.log(row);
}

function onAdd() {
  kuiTableEditRef.value.addData();
}

function changeAge(val) {
  console.log(val);
}
</script>

```
