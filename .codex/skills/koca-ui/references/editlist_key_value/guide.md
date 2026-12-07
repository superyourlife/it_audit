## 基础用法

可指定编辑列项，修改即时生效。

```vue preview
<template>
  <div class="demo">
    <kui-editlist
      v-model="list"
      style="width: 100%"
      :items="items1"
    ></kui-editlist>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      list: [
        {
          name: "key1",
          role: "1",
        },
        {
          name: "key2",
          role: "2",
        },
        {
          name: "key3",
          role: "3",
        },
      ],
      items1: [
        {
          prop: "name",
          label: "键",
        },
        {
          prop: "role",
          label: "值",
          mold: "select",
          props: {
            opts: [
              // 此处opts用于kui-editlist
              { value: "1", label: "value1" },
              { value: "2", label: "value2" },
              { value: "3", label: "value3" },
            ],
          },
        },
      ],
    };
  },
  methods: {
    saveData() {},
  },
};
</script>
```

## 只读状态

配置参数禁用部分列，实现只读。

### 全部只读

```vue preview
<template>
  <div class="demo">
    <kui-editlist
      v-model="list"
      style="width: 100%"
      :items="items1"
      disabled="true"
    ></kui-editlist>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      list: [
        {
          name: "key1",
          role: "1",
        },
        {
          name: "key2",
          role: "2",
        },
        {
          name: "key3",
          role: "3",
        },
      ],
      items1: [
        {
          prop: "name",
          label: "键",
        },
        {
          prop: "role",
          label: "值",
          mold: "select",
          props: {
            opts: [
              // 此处opts用于kui-editlist
              { value: "1", label: "value1" },
              { value: "2", label: "value2" },
              { value: "3", label: "value3" },
            ],
          },
        },
      ],
    };
  },
  methods: {
    saveData() {},
  },
};
</script>
```

### 部分只读

```vue preview
<template>
  <div class="demo">
    <kui-editlist
      v-model="list"
      style="width: 100%"
      :items="items1"
    ></kui-editlist>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      list: [
        {
          name: "key1",
          role: "1",
        },
        {
          name: "key2",
          role: "2",
        },
        {
          name: "key3",
          role: "3",
        },
      ],
      items1: [
        {
          prop: "name",
          label: "键",
          props: {
            disabled: true,
          },
        },
        {
          prop: "role",
          label: "值",
          mold: "select",
          props: {
            opts: [
              // 此处opts用于kui-editlist
              { value: "1", label: "value1" },
              { value: "2", label: "value2" },
              { value: "3", label: "value3" },
            ],
          },
        },
      ],
    };
  },
  methods: {
    saveData() {},
  },
};
</script>
```

## 删除行

默认可以删除行，可配置 deleteable 为 false 禁用删除。

```vue preview
<template>
  <div class="demo">
    <kui-editlist
      v-model="list"
      style="width: 100%"
      :items="items1"
      :deleteable="false"
    ></kui-editlist>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      list: [
        {
          name: "key1",
          role: "1",
        },
        {
          name: "key2",
          role: "2",
        },
        {
          name: "key3",
          role: "3",
        },
      ],
      items1: [
        {
          prop: "name",
          label: "键",
        },
        {
          prop: "role",
          label: "值",
          mold: "select",
          props: {
            opts: [
              // 此处opts用于kui-editlist
              { value: "1", label: "value1" },
              { value: "2", label: "value2" },
              { value: "3", label: "value3" },
            ],
          },
        },
      ],
    };
  },
  methods: {
    saveData() {},
  },
};
</script>
```

## 新增行

默认可以新增行，配置 addable 为 false 取消新增按钮，配置 isAdd 可以设置点击新增按钮新增的数据

```vue preview
<template>
  <div class="demo">
    <kui-editlist
      v-model="list"
      style="width: 100%"
      :items="items1"
      :addable="false"
    ></kui-editlist>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      list: [
        {
          name: "key1",
          role: "1",
        },
        {
          name: "key2",
          role: "2",
        },
        {
          name: "key3",
          role: "3",
        },
      ],
      items1: [
        {
          prop: "name",
          label: "键",
        },
        {
          prop: "role",
          label: "值",
          mold: "select",
          props: {
            opts: [
              // 此处opts用于kui-editlist
              { value: "1", label: "value1" },
              { value: "2", label: "value2" },
              { value: "3", label: "value3" },
            ],
          },
        },
      ],
    };
  },
  methods: {
    saveData() {},
  },
};
</script>
```
