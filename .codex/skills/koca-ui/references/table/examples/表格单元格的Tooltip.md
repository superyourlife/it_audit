### 表格单元格的Tooltip

```vue
<template>
  <kui-table :data="tableData" :items="items" border style="width: 100%" />
</template>

<script lang="ts" setup>
const tableData = [
  {
    date: '2016-05-02-2016-05-02-2016-05-02',
    name: '王小虎王小虎王小虎王小虎王小虎王小虎王小虎王小虎王小虎',
    address: '上海市普陀区金沙江路 1518 弄',
  },
  {
    date: '2016-05-04',
    name: '王小虎',
    address: '上海市普陀区金沙江路 1517 弄',
  },
  {
    date: '2016-05-01',
    name: '王小虎',
    address: '上海市普陀区金沙江路 1519 弄',
  },
  {
    date: '2016-05-03',
    name: '王小虎',
    address: '上海市普陀区金沙江路 1516 弄',
  },
]
const items = [
  { type: 'index', label: '序号', index: 1, width: 80 },
  {
    prop: 'date',
    label: '日期（正常情况）',
  },
  {
    prop: 'name',
    label: '姓名（renderType）',
    renderType:"tag",
    renderProps:{
      type:"danger"
    }
  },
  {
    prop: 'address',
    label: '地址（renderCell）',
    renderCell: (row, _, column, $index}) => {
      return "深圳市南山区粤海街道高新南五道"
    }
  },

  {
    type: 'button',
    label: '操作',
    width: 260,
    btns: [
      {
        text: '按钮1',
        click(row, column, $index) {
          console.log(row, column, $index)
        },
      },
      {
        text: '按钮2',
      },
      {
        text: '按钮3',
      },
      {
        text: '按钮4',
      },
      {
        text: '按钮5',
      },
    ],
  },
]
</script>
```
