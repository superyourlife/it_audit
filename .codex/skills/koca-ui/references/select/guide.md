## 单选选择器

提供单选的选择器，选取后只展示单个内容。

```vue preview
<template>
  <kui-select v-model="value" placeholder="请选择" :options="options" />
</template>
<script>
export default {
  data() {
    return {
      value: 1,
      options: [
        {
          value: 1,
          label: "黄金糕",
        },
        {
          value: 2,
          label: "双皮奶",
        },
        {
          value: 3,
          label: "蚵仔煎",
        },
        {
          value: 4,
          label: "龙须面",
        },
        {
          value: 5,
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 多选选择器

框的宽度不够显示所有选项结果时，使用“+n”传达剩余选项的数量。

```vue preview
<template>
  <kui-select
    v-model="value"
    placeholder="请选择"
    :options="options"
    :collapse-tags="true"
    width="240"
    @change="change"
    multiple
    check-all
    optionsWidth="200px"
  />
</template>
<script>
export default {
  data() {
    return {
      value: ["选项1", "选项2"],
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
  methods: {
    change(val) {
      console.log(val);
    },
  },
};
</script>
```

## 分组选择器

对信息进行分组的选择器，能够直观呈现方便用户辨识。在有层级关系，但选项内容较少的场景下使用。

```vue preview
<template>
  <kui-select v-model="value" placeholder="请选择" :options="options" />
</template>
```

## 无边框

通常在空间受限、需要轻量化选择的场景使用。

```vue preview
<template>
  <kui-select v-model="value" placeholder="请选择" :options="options" />
</template>
<script>
export default {
  data() {
    return {
      value: 1,
      options: [
        {
          value: 1,
          label: "黄金糕",
        },
        {
          value: 2,
          label: "双皮奶",
        },
        {
          value: 3,
          label: "蚵仔煎",
        },
        {
          value: 4,
          label: "龙须面",
        },
        {
          value: 5,
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-select
    v-model="value"
    placeholder="请选择"
    :options="options"
    disabled="true"
  />
</template>
```

## 有禁用选项

```vue preview
<template>
  <kui-select v-model="value" :options="options" />
</template>
<script>
export default {
  data() {
    return {
      value: "",
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
          disabled: true,
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 可清空

与清空图标组合使用，快捷清空结果，恢复到初始状态。

```vue preview
<template>
  <kui-select
    v-model="value"
    label-separater="--"
    :labelKey="labelKey"
    placeholder="请选择"
    :options="options"
    clearable
  />
</template>
<script>
export default {
  data() {
    return {
      value: "",
      labelKey: ["value", "label"],
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 可搜索

当用户对选项数据较为熟悉时，可使用搜索功能快速定位目标选项。

```vue preview
<template>
  <kui-select
    v-model="value"
    placeholder="请选择"
    :options="options"
    filterable
  />
</template>
<script>
export default {
  data() {
    return {
      value: "",
      value2: "",
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 可创建新条目

允许用户创建新条目，并记录到选项列表中。

```vue preview
<template>
  <kui-select
    v-model="value"
    placeholder="请选择"
    :options="options"
    allow-create
    width="300px"
    default-first-option
    multiple
  />
</template>
<script>
export default {
  data() {
    return {
      value: "",
      options: [
        {
          value: "选项1",
          label: "黄金糕",
        },
        {
          value: "选项2",
          label: "双皮奶",
        },
        {
          value: "选项3",
          label: "蚵仔煎",
        },
        {
          value: "选项4",
          label: "龙须面",
        },
        {
          value: "选项5",
          label: "北京烤鸭",
        },
      ],
    };
  },
  methods: {},
};
</script>
```

## 远程搜索

输入关键字或选中选项，从服务器搜索数据。

```vue preview
<template>
  <kui-select
    v-model="value"
    placeholder="请选择"
    :remoteDelay="1000"
    :options="options"
    filterable
    remote
    :remote-method="remoteMethod"
  />
</template>
<script>
export default {
  data() {
    return {
      value: "",
      loading: false,
      options: [],
      states: [
        "Alabama",
        "Alaska",
        "Arizona",
        "Arkansas",
        "California",
        "Colorado",
        "Connecticut",
        "Delaware",
        "Florida",
        "Georgia",
        "Hawaii",
        "Idaho",
        "Illinois",
        "Indiana",
        "Iowa",
        "Kansas",
        "Kentucky",
        "Louisiana",
        "Maine",
        "Maryland",
        "Massachusetts",
        "Michigan",
        "Minnesota",
        "Mississippi",
        "Missouri",
        "Montana",
        "Nebraska",
        "Nevada",
        "New Hampshire",
        "New Jersey",
        "New Mexico",
        "New York",
        "North Carolina",
        "North Dakota",
        "Ohio",
        "Oklahoma",
        "Oregon",
        "Pennsylvania",
        "Rhode Island",
        "South Carolina",
        "South Dakota",
        "Tennessee",
        "Texas",
        "Utah",
        "Vermont",
        "Virginia",
        "Washington",
        "West Virginia",
        "Wisconsin",
        "Wyoming",
      ],
    };
  },
  mounted() {
    this.list = this.states.map((item) => {
      return { value: `value:${item}`, label: `label:${item}` };
    });
  },
  methods: {
    remoteMethod(query) {
      if (query !== "") {
        this.loading = true;
        setTimeout(() => {
          this.loading = false;
          this.options = this.list.filter((item) => {
            return item.label.toLowerCase().indexOf(query.toLowerCase()) > -1;
          });
        }, 200);
      } else {
        this.options = [];
      }
    },
  },
};
</script>
```

## 前缀图标

在选择框前添加纯展示的图标，通常为了增强辨识度而使用。

```vue preview
<template>
  <h3>等待开发</h3>
</template>
```

## 自适应宽度

常用于空间有限、轻量的特殊场景。例如，选择数据类型。

```vue preview
<template>
  <kui-select v-model="value" placeholder="请选择" :options="options" />
</template>
<script>
export default {
  data() {
    return {
      value: 1,
      options: [
        {
          value: 1,
          label: "黄金糕",
        },
        {
          value: 2,
          label: "双皮奶",
        },
        {
          value: 3,
          label: "蚵仔煎",
        },
        {
          value: 4,
          label: "龙须面",
        },
        {
          value: 5,
          label: "北京烤鸭",
        },
      ],
    };
  },
};
</script>
```

## 组合框

```vue preview
<template>
  <h3>等待开发</h3>
</template>
```
