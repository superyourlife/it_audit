## 基础用法

可指定表单数据、表单列项。

```vue preview
<template>
  <div>
    <kui-table-edit
      ref="kuiTableEdit"
      :data="data"
      :items="items"
      :addable="false"
      :deleteable="true"
      :saveable="false"
    ></kui-table-edit>
  </div>
</template>

<script>
export default {
  data() {
    return {
      data: [
        { key: "key1", value: "value1" },
        { key: "key2", value: "value2" },
        { key: "key3", value: "value3" },
      ],
      items: [
        {
          prop: "key",
          label: "键",
          width: "250px",
        },
        {
          prop: "value",
          label: "值",
          width: "250px",
        },
      ],
    };
  },
};
</script>
```

## 新增一组数据

新增数据可以是一行或者多行。

```vue preview
<template>
  <div>
    <kui-table-edit
      ref="kuiTableEdit"
      :data="data"
      :items="items"
      @save="saveData"
      @rowSave="rowSave"
      @onAdd="onAdd"
    ></kui-table-edit>
  </div>
</template>
<script>
export default {
  data() {
    return {
      data: [
        { key: "key1", value: "value1" },
        { key: "key2", value: "value2" },
        { key: "key3", value: "value3" },
      ],
      items: [
        {
          prop: "key",
          label: "键",
          width: "250px",
        },
        {
          prop: "value",
          label: "值",
          width: "250px",
        },
      ],
    };
  },
  methods: {
    saveData(data) {
      console.log(data);
    },
    rowSave(row) {
      console.log(row);
    },
    onAdd() {
      this.$refs.kuiTableEdit.addData();
    },
  },
};
</script>
```
