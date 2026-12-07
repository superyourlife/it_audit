## 基础表格

由表头和单元格组成，无其他拓展操作，对数据进行最基础展示。

```vue preview
<template>
  <kui-table :data="tableData" style="width: 100%">
    <kui-table-column prop="idNumber" label="编号" width="180">
    </kui-table-column>
    <kui-table-column prop="name" label="姓名" width="180"> </kui-table-column>
    <kui-table-column prop="role" label="角色">
      <template #default="{ scope }">
        <div>
          <i
            class="kui-icon-member-set"
            :style="{ color: scope.row.role === '超级管理员' ? 'red' : 'cyan' }"
          ></i>
          {{ scope.row.role }}
        </div>
      </template>
    </kui-table-column>
    <kui-table-column prop="email" label="邮箱"> </kui-table-column>
    <kui-table-column prop="operate" label="操作">
      <kui-button type="text">修改权限</kui-button>
    </kui-table-column>
  </kui-table>
</template>
<script setup>
const tableData = [
  { idNumber: "111", name: "张三", role: "管理员", email: "111@qq.com" },
  { idNumber: "222", name: "李四", role: "超级管理员", email: "222@qq.com" },
  { idNumber: "333", name: "王五", role: "管理员", email: "333@qq.com" },
  { idNumber: "444", name: "赵六", role: "管理员", email: "444@qq.com" },
];
</script>
```

## 带勾选表格

表格可进行单选/多选。

```vue preview
<template>
  <kui-table :data="tableData" style="width: 100%">
    <kui-table-select></kui-table-select>
    <kui-table-column prop="idNumber" label="编号" width="180">
    </kui-table-column>
    <kui-table-column prop="name" label="姓名" width="180"> </kui-table-column>
    <kui-table-column prop="role" label="角色">
      <template #default="{ scope }">
        <div>
          <i
            class="kui-icon-member-set"
            :style="{ color: scope.row.role === '超级管理员' ? 'red' : 'cyan' }"
          ></i>
          {{ scope.row.role }}
        </div>
      </template>
    </kui-table-column>
    <kui-table-column prop="email" label="邮箱"> </kui-table-column>
    <kui-table-column prop="operate" label="操作">
      <kui-button type="text">修改权限</kui-button>
    </kui-table-column>
  </kui-table>
</template>
<script setup>
const tableData = [
  { idNumber: "111", name: "张三", role: "管理员", email: "111@qq.com" },
  { idNumber: "222", name: "李四", role: "超级管理员", email: "222@qq.com" },
  { idNumber: "333", name: "王五", role: "管理员", email: "333@qq.com" },
  { idNumber: "444", name: "赵六", role: "管理员", email: "444@qq.com" },
];
</script>
```

## 带拖拽表格

表格行、列可进行上下、左右拖拽，可以修改数据的排列顺序。

```vue preview
<template>
  <kui-table :data="tableData" style="width: 100%" row-draggable>
    <kui-table-column prop="idNumber" label="编号" width="180">
    </kui-table-column>
    <kui-table-column prop="name" label="姓名" width="180"> </kui-table-column>
    <kui-table-column prop="role" label="角色">
      <template #default="{ scope }">
        <div>
          <i
            class="kui-icon-member-set"
            :style="{ color: scope.row.role === '超级管理员' ? 'red' : 'cyan' }"
          ></i>
          {{ scope.row.role }}
        </div>
      </template>
    </kui-table-column>
    <kui-table-column prop="email" label="邮箱"> </kui-table-column>
    <kui-table-column prop="operate" label="操作">
      <kui-button type="text">修改权限</kui-button>
    </kui-table-column>
  </kui-table>
</template>
<script setup>
import { ref } from "vue";
const tableData = ref([
  { idNumber: "111", name: "张三", role: "管理员", email: "111@qq.com" },
  { idNumber: "222", name: "李四", role: "超级管理员", email: "222@qq.com" },
  { idNumber: "333", name: "王五", role: "管理员", email: "333@qq.com" },
  { idNumber: "444", name: "赵六", role: "管理员", email: "444@qq.com" },
]);
</script>
```

## 带展开折叠表格

```vue preview
<template>
  <kui-table :data="tableData" :items="items" style="width: 100%">
    <template #expand="props">
      <p>State: {{ props.row.state }}</p>
      <p>City: {{ props.row.city }}</p>
      <p>Address: {{ props.row.address }}</p>
      <p>Zip: {{ props.row.zip }}</p>
    </template>
  </kui-table>
</template>

<script lang="ts" setup>
const items = [
  {
    type: "expand",
    width: 60,
  },
  {
    prop: "date",
    label: "日期",
  },
  {
    prop: "name",
    label: "姓名",
  },
];
const tableData = [
  {
    date: "2016-05-03",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-02",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-04",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-01",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-08",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-06",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-07",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
];
</script>
```

## 树型表格

当数据信息有清晰的层级关系时，可以使用树表格。

```vue preview
<template>
  <div>
    <kui-table
      :data="tableData"
      style="width: 100%; margin-bottom: 20px"
      row-key="id"
      border
      default-expand-all
    >
      <kui-table-column prop="date" label="Date" sortable />
      <kui-table-column prop="name" label="Name" sortable />
      <kui-table-column prop="address" label="Address" sortable />
    </kui-table>

    <kui-table
      :data="tableData1"
      style="width: 100%"
      row-key="id"
      border
      lazy
      :load="load"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <kui-table-column prop="date" label="Date" />
      <kui-table-column prop="name" label="Name" />
      <kui-table-column prop="address" label="Address" />
    </kui-table>
  </div>
</template>
<script lang="ts" setup>
interface User {
  id: number;
  date: string;
  name: string;
  address: string;
  hasChildren?: boolean;
  children?: User[];
}

const load = (
  row: User,
  treeNode: unknown,
  resolve: (date: User[]) => void,
) => {
  setTimeout(() => {
    resolve([
      {
        id: 31,
        date: "2016-05-01",
        name: "wangxiaohu",
        address: "No. 189, Grove St, Los Angeles",
      },
      {
        id: 32,
        date: "2016-05-01",
        name: "wangxiaohu",
        address: "No. 189, Grove St, Los Angeles",
      },
    ]);
  }, 1000);
};

const tableData: User[] = [
  {
    id: 1,
    date: "2016-05-02",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    id: 2,
    date: "2016-05-04",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    id: 3,
    date: "2016-05-01",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
    children: [
      {
        id: 31,
        date: "2016-05-01",
        name: "wangxiaohu",
        address: "No. 189, Grove St, Los Angeles",
      },
      {
        id: 32,
        date: "2016-05-01",
        name: "wangxiaohu",
        address: "No. 189, Grove St, Los Angeles",
      },
    ],
  },
  {
    id: 4,
    date: "2016-05-03",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
];

const tableData1: User[] = [
  {
    id: 1,
    date: "2016-05-02",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    id: 2,
    date: "2016-05-04",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    id: 3,
    date: "2016-05-01",
    name: "wangxiaohu",
    hasChildren: true,
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    id: 4,
    date: "2016-05-03",
    name: "wangxiaohu",
    address: "No. 189, Grove St, Los Angeles",
  },
];
</script>
```

## 固定表头

纵向内容过多时，可选择固定表头。

```vue preview
<template>
  <kui-table
    :data="tableData"
    :items="items"
    height="250"
    style="width: 100%"
  />
</template>

<script lang="ts" setup>
const items = [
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
  },
];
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
  {
    date: "2016-05-08",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-06",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-07",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
];
</script>
```

## 固定列

```vue preview
<template>
  <kui-table
    :data="tableData"
    :items="items"
    border
    header-align="center"
    style="width: 100%"
  />
</template>

<script lang="ts" setup>
const items = [
  {
    prop: "date",
    label: "日期",
    width: 160,
  },
  {
    prop: "name",
    label: "姓名",
    width: 140,
  },
  {
    prop: "province",
    label: "省份",
    width: 150,
  },
  {
    prop: "city",
    label: "市区",
    width: 140,
  },
  {
    prop: "address",
    label: "地址",
    width: 300,
  },
  {
    prop: "zip",
    label: "邮编",
  },
  {
    type: "button",
    label: "操作",
    width: 140,
    fixed: "right",
    btns: [
      {
        text: "删除",
        size: "small",
      },
      {
        text: "编辑",
        size: "small",
      },
    ],
  },
];

const tableData = [
  {
    date: "2016-05-02",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1518 弄",
    zip: 200333,
  },
  {
    date: "2016-05-04",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1517 弄",
    zip: 200333,
  },
  {
    date: "2016-05-01",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1519 弄",
    zip: 200333,
  },
  {
    date: "2016-05-03",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1516 弄",
    zip: 200333,
  },
  {
    date: "2016-05-02",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1518 弄",
    zip: 200333,
  },
  {
    date: "2016-05-04",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1517 弄",
    zip: 200333,
  },
  {
    date: "2016-05-01",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1519 弄",
    zip: 200333,
  },
  {
    date: "2016-05-03",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1516 弄",
    zip: 200333,
  },
];
</script>
```

## 固定表头或列

用于固定重要信息行和列，可上下、左右滑动查看或编辑信息。

```vue preview
<template>
  <kui-table
    :data="tableData"
    :items="items"
    style="width: 100%"
    height="250"
  />
</template>

<script lang="ts" setup>
const items = [
  {
    prop: "date",
    label: "日期",
    fixed: "left",
    width: 160,
  },
  {
    prop: "name",
    label: "姓名",
    width: 140,
  },
  {
    prop: "province",
    label: "省份",
    width: 150,
  },
  {
    prop: "city",
    label: "市区",
    width: 140,
  },
  {
    prop: "address",
    label: "地址",
    width: 300,
  },
  {
    prop: "zip",
    label: "邮编",
  },
  {
    type: "button",
    label: "操作",
    width: 140,
    fixed: "right",
    btns: [
      {
        text: "删除",
        size: "small",
      },
      {
        text: "编辑",
        size: "small",
      },
    ],
  },
];

const tableData = [
  {
    date: "2016-05-02",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1518 弄",
    zip: 200333,
  },
  {
    date: "2016-05-04",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1517 弄",
    zip: 200333,
  },
  {
    date: "2016-05-01",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1519 弄",
    zip: 200333,
  },
  {
    date: "2016-05-03",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1516 弄",
    zip: 200333,
  },
  {
    date: "2016-05-02",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1518 弄",
    zip: 200333,
  },
  {
    date: "2016-05-04",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1517 弄",
    zip: 200333,
  },
  {
    date: "2016-05-01",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1519 弄",
    zip: 200333,
  },
  {
    date: "2016-05-03",
    name: "王小虎",
    province: "上海",
    city: "普陀区",
    address: "上海市普陀区金沙江路 1516 弄",
    zip: 200333,
  },
];
</script>
```

## 表头自定义

对表格进行筛选、排序，可快速查找到自己想看的数据。

```vue preview
<template>
  <kui-table :data="filterTableData" style="width: 100%">
    <kui-table-column label="Date" prop="date" />
    <kui-table-column label="Name" prop="name" />
    <kui-table-column align="right">
      <template #header>
        <el-input v-model="search" size="small" placeholder="Type to search" />
      </template>
      <template #default="scope">
        <kui-button size="small" @click="handleEdit(scope.$index, scope.row)"
          >Edit</kui-button
        >
        <kui-button
          size="small"
          type="danger"
          @click="handleDelete(scope.$index, scope.row)"
          >Delete</kui-button
        >
      </template>
    </kui-table-column>
  </kui-table>
</template>

<script lang="ts" setup>
import { computed, ref } from "vue";

interface User {
  date: string;
  name: string;
  address: string;
}

const search = ref("");
const filterTableData = computed(() =>
  tableData.filter(
    (data) =>
      !search.value ||
      data.name.toLowerCase().includes(search.value.toLowerCase()),
  ),
);
const handleEdit = (index: number, row: User) => {
  console.log(index, row);
};
const handleDelete = (index: number, row: User) => {
  console.log(index, row);
};

const tableData: User[] = [
  {
    date: "2016-05-03",
    name: "Tom",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-02",
    name: "John",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-04",
    name: "Morgan",
    address: "No. 189, Grove St, Los Angeles",
  },
  {
    date: "2016-05-01",
    name: "Jessy",
    address: "No. 189, Grove St, Los Angeles",
  },
];
</script>
```

## 空数据

当表格无数据时显示空数据样式。

```vue preview
<template>
  <kui-table :data="tableData" style="width: 100%">
    <kui-table-column prop="date" label="Date" width="180" />
    <kui-table-column prop="name" label="Name" width="180" />
    <kui-table-column prop="address" label="Address" />
    <template #empty>
      <kui-empty></kui-empty>
    </template>
  </kui-table>
</template>

<script lang="ts" setup>
const tableData = [];
</script>
<style>
.kui-icon-cry {
  margin-right: 6px;
}
</style>
```

## 文本省略和提示

如内容过长则设定列宽，“···”表示同时开启 Tooltip 样式。

```vue preview
<template>
  <kui-table :items="items" :data="tableData"></kui-table>
</template>
<script lang="ts" setup>
const tableData = [
  {
    userCode: "11000001",
    userName: "张XXX",
    idType: "00",
    idCode: "123456789123456789123123",
    sex: "0",
    address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
  },
  {
    userCode: "11000002",
    userName: "张XXX",
    idType: "00",
    idCode: "123456789123456789123123",
    sex: "1",
    address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
  },
];
const items = [
  {
    prop: "userCode",
    label: "用户代码",
  },
  {
    prop: "userName",
    label: "用户姓名",
  },
  {
    prop: "idType",
    label: "证件类型",
    opts: [{ value: "00", label: "身份证" }], // opts用于表格中映射
  },
  {
    prop: "idCode",
    label: "证件号码",
  },
  {
    prop: "sex",
    label: "性别",
    opts: [
      // opts用于表格中映射
      { value: "0", label: "男" },
      { value: "1", label: "女" },
    ],
  },
  {
    prop: "address",
    label: "地址",
  },
];
</script>
```

## 多级表头

数据结构比较复杂的时候，可使用多级表头来展现数据的层次关系。

```vue preview
<template>
  <kui-table :data="tableData" style="width: 100%">
    <kui-table-column prop="date" label="Date" width="150" fixed />
    <kui-table-column label="Delivery Info">
      <kui-table-column prop="name" label="Name" width="120" />
      <kui-table-column label="Address Info">
        <kui-table-column prop="state" label="State" width="120" />
        <kui-table-column prop="city" label="City" width="120" />
        <kui-table-column prop="address" label="Address" />
        <kui-table-column prop="zip" label="Zip" width="120" />
      </kui-table-column>
    </kui-table-column>
  </kui-table>
</template>

<script lang="ts" setup>
const tableData = [
  {
    date: "2016-05-03",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-02",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-04",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-01",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-08",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-06",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
  {
    date: "2016-05-07",
    name: "Tom",
    state: "California",
    city: "Los Angeles",
    address: "No. 189, Grove St, Los Angeles",
    zip: "CA 90036",
  },
];
</script>
```

## 表尾合计行

若表格展示的是各类数字，可以在表尾显示各列的合计。

```vue preview
<template>
  <kui-table :data="tableData" border show-summary style="width: 100%">
    <kui-table-column prop="id" label="ID" width="180" />
    <kui-table-column prop="name" label="Name" />
    <kui-table-column prop="amount1" sortable label="Amount 1" />
    <kui-table-column prop="amount2" sortable label="Amount 2" />
    <kui-table-column prop="amount3" sortable label="Amount 3" />
  </kui-table>

  <kui-table
    :data="tableData"
    border
    height="200"
    :summary-method="getSummaries"
    show-summary
    style="width: 100%; margin-top: 20px"
  >
    <kui-table-column prop="id" label="ID" width="180" />
    <kui-table-column prop="name" label="Name" />
    <kui-table-column prop="amount1" label="Cost 1 ($)" />
    <kui-table-column prop="amount2" label="Cost 2 ($)" />
    <kui-table-column prop="amount3" label="Cost 3 ($)" />
  </kui-table>
</template>

<script setup>
const getSummaries = (param) => {
  const { columns, data } = param;
  const sums = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = "Total Cost";
      return;
    }
    const values = data.map((item) => Number(item[column.property]));
    if (!values.every((value) => Number.isNaN(value))) {
      sums[index] = `$ ${values.reduce((prev, curr) => {
        const value = Number(curr);
        if (!Number.isNaN(value)) {
          return prev + curr;
        } else {
          return prev;
        }
      }, 0)}`;
    } else {
      sums[index] = "N/A";
    }
  });

  return sums;
};

const tableData = [
  {
    id: "12987122",
    name: "Tom",
    amount1: "234",
    amount2: "3.2",
    amount3: 10,
  },
  {
    id: "12987123",
    name: "Tom",
    amount1: "165",
    amount2: "4.43",
    amount3: 12,
  },
  {
    id: "12987124",
    name: "Tom",
    amount1: "324",
    amount2: "1.9",
    amount3: 9,
  },
  {
    id: "12987125",
    name: "Tom",
    amount1: "621",
    amount2: "2.2",
    amount3: 17,
  },
  {
    id: "12987126",
    name: "Tom",
    amount1: "539",
    amount2: "4.1",
    amount3: 15,
  },
];
</script>
```

## 表格行、列合并

多行或多列共用一个数据时，可以合并行或列。

```vue preview
<template>
  <div>
    <kui-table
      :data="tableData"
      :span-method="arraySpanMethod"
      border
      style="width: 100%"
    >
      <kui-table-column prop="id" label="ID" width="180" />
      <kui-table-column prop="name" label="Name" />
      <kui-table-column prop="amount1" sortable label="Amount 1" />
      <kui-table-column prop="amount2" sortable label="Amount 2" />
      <kui-table-column prop="amount3" sortable label="Amount 3" />
    </kui-table>

    <kui-table
      :data="tableData"
      :span-method="objectSpanMethod"
      border
      style="width: 100%; margin-top: 20px"
    >
      <kui-table-column prop="id" label="ID" width="180" />
      <kui-table-column prop="name" label="Name" />
      <kui-table-column prop="amount1" label="Amount 1" />
      <kui-table-column prop="amount2" label="Amount 2" />
      <kui-table-column prop="amount3" label="Amount 3" />
    </kui-table>
  </div>
</template>

<script lang="ts" setup>
import type { TableColumnCtx } from "element-plus";

interface User {
  id: string;
  name: string;
  amount1: string;
  amount2: string;
  amount3: number;
}

interface SpanMethodProps {
  row: User;
  column: TableColumnCtx<User>;
  rowIndex: number;
  columnIndex: number;
}

const arraySpanMethod = ({
  row,
  column,
  rowIndex,
  columnIndex,
}: SpanMethodProps) => {
  if (rowIndex % 2 === 0) {
    if (columnIndex === 0) {
      return [1, 2];
    } else if (columnIndex === 1) {
      return [0, 0];
    }
  }
};

const objectSpanMethod = ({
  row,
  column,
  rowIndex,
  columnIndex,
}: SpanMethodProps) => {
  if (columnIndex === 0) {
    if (rowIndex % 2 === 0) {
      return {
        rowspan: 2,
        colspan: 1,
      };
    } else {
      return {
        rowspan: 0,
        colspan: 0,
      };
    }
  }
};

const tableData: User[] = [
  {
    id: "12987122",
    name: "Tom",
    amount1: "234",
    amount2: "3.2",
    amount3: 10,
  },
  {
    id: "12987123",
    name: "Tom",
    amount1: "165",
    amount2: "4.43",
    amount3: 12,
  },
  {
    id: "12987124",
    name: "Tom",
    amount1: "324",
    amount2: "1.9",
    amount3: 9,
  },
  {
    id: "12987125",
    name: "Tom",
    amount1: "621",
    amount2: "2.2",
    amount3: 17,
  },
  {
    id: "12987126",
    name: "Tom",
    amount1: "539",
    amount2: "4.1",
    amount3: 15,
  },
];
</script>
```
