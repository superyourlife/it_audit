## 基础用法

根据输入的内容，动态过滤含输入关键字的匹配项并显示在弹出面板。须提供一个初始列表。

```vue preview
<template>
  <kui-autocomplete
    v-model="value"
    :select="select"
    :fetch-suggestions="querySearchAsync"
    placeholder="请输入"
  ></kui-autocomplete>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
    };
  },
  methods: {
    querySearchAsync(val, callback) {
      callback([
        { value: "1", label: "建议1" },
        { value: "2", label: "建议2" },
        { value: "3", label: "建议3" },
        { value: "4", label: "建议4" },
        { value: "5", label: "建议5" },
      ]);
    },
    select(val) {
      console.log(val);
    },
  },
};
</script>
```

## 历史建议

根据历史输入，激活输入框即在弹出面板中列出输入建议。

```vue preview
<template>
  <kui-row>
    <kui-col :span="12">
      <kui-autocomplete
        v-model="value"
        :select="select"
        placeholder="请输入"
        :fetch-suggestions="querySearchAsync"
      ></kui-autocomplete>
    </kui-col>
  </kui-row>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
    };
  },
  methods: {
    querySearchAsync(val, callback) {
      callback([
        { value: "1", label: "建议1" },
        { value: "2", label: "建议2" },
        { value: "3", label: "建议3" },
        { value: "4", label: "建议4" },
        { value: "5", label: "建议5" },
      ]);
    },
    select(val) {
      console.log(val);
    },
  },
};
</script>
```

## 默认建议

适用于建议项少且内容既定的场景，激活输入框即在弹出面板中列出所有输入建议。

```vue preview
<template>
  <kui-row>
    <kui-col :span="12">
      <kui-autocomplete
        v-model="value"
        :select="select"
        placeholder="请输入"
        :fetch-suggestions="querySearchAsync"
      ></kui-autocomplete>
    </kui-col>
  </kui-row>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
    };
  },
  methods: {
    querySearchAsync(val, callback) {
      callback([
        { value: "1", label: "建议1" },
        { value: "2", label: "建议2" },
        { value: "3", label: "建议3" },
        { value: "4", label: "建议4" },
        { value: "5", label: "建议5" },
      ]);
    },
    select(val) {
      console.log(val);
    },
  },
};
</script>
```

## 自定义模板

适用于需要显示标题文本的场景。

```vue preview
<template>
  <kui-autocomplete
    v-model="value"
    :select="select"
    :fetch-suggestions="querySearchAsync"
    style="width: 240px;"
  >
    <template #default="{ item }">
      <div class="name" v-text="item.label"></div>
      <span class="addr" v-text="item.address"></span>
    </template>
  </kui-autocomplete>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
    };
  },
  methods: {
    querySearchAsync(val, callback) {
      callback([
        { value: "1", label: "建议1", address: "上海市嘉定区新郁路817号" },
        {
          value: "2",
          label: "建议2",
          address: "上海长宁区金钟路968号9号楼地下一层",
        },
      ]);
    },
    select(val) {
      console.log(val);
    },
  },
};
</script>
<style>
.name {
  text-overflow: ellipsis;
  overflow: hidden;
}
.addr {
  font-size: 10px;
  color: #b4b4b4;
}
</style>
```

## 加载

默认需要手动点击加载显示更多建议选项。

```vue preview
<template>
  <kui-autocomplete
    v-model="value"
    :select="select"
    :fetch-suggestions="querySearchAsync"
    :infinite-scroll="infiniteScroll"
    :no-more-method="noMoreMethod"
    :infinite-fetch-suggestions="infiniteFetchSuggestions"
    infinite-load-type="click"
  >
  </kui-autocomplete>
</template>

<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
      infiniteScroll: true,
      data: [
        { value: "1", label: "建议1" },
        { value: "2", label: "建议2" },
        { value: "3", label: "建议3" },
        { value: "4", label: "建议4" },
        { value: "5", label: "建议5" },
      ],
    };
  },
  methods: {
    querySearchAsync(val, callback) {
      callback(this.data);
    },
    noMoreMethod(val, suggestions) {
      if (suggestions.length < 20) {
        return false;
      }
      return true;
    },
    infiniteFetchSuggestions(val, callback) {
      let len = this.data.length;
      setTimeout(() => {
        this.data.push({ value: len + 1 + "", label: "建议" + (len + 1) });
        callback();
      }, 1000);
    },
    select(val) {
      console.log(val);
    },
  },
};
</script>
```
