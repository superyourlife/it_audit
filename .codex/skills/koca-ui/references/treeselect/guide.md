## 单选树选择器

提供单选的树选择器，仅可选择叶子节点。

```vue preview
<template>
  <div>
    <kui-tree-select
      v-model="value"
      :data="treeData"
      :multiple="false"
      v-bind="configModel"
    ></kui-tree-select>
  </div>
</template>
<script>
const data = [
  {
    value: "1",
    label: "一级 1",
    children: [
      {
        value: "1-1",
        label: "二级 1-1",
      },
    ],
  },
  {
    value: "2",
    label: "一级 2",
    children: [
      {
        value: "2-1",
        label: "二级 2-1",
      },
      {
        value: "2-2",
        label: "二级 2-2",
      },
    ],
  },
];
export default {
  data() {
    return {
      value: "1",
      treeData: data,
      model: {
        val: "",
      },
      items: [
        {
          mold: "tree-select",
          prop: "val",
          label: "树节点",
          data: data,
          showCheckbox: false,
          multiple: false,
          change: this.handleChange,
        },
      ],
      configModel: {
        showCheckbox: false,
        multiple: true,
        collapseTags: false,
      },
      configItems: [
        {
          mold: "radio",
          prop: "showCheckbox",
          label: "显示多选框",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "multiple",
          label: "多选",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "collapseTags",
          label: "选项收起",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
      ],
    };
  },
  watch: {
    configModel: {
      deep: true,
      handler() {
        this.model.val = "";
        this.val = "";
        for (const key in this.configModel) {
          this.items[0][key] = this.configModel[key];
        }
      },
    },
  },
  methods: {
    handleChange() {
      console.log(this.model.val);
    },
  },
};
</script>
```

## 多选树选择器

提供多选的树选择器，使用标签展示多结果项。空间有限，会折叠部分选中选项。

```vue preview
<template>
  <div>
    <kui-tree-select
      v-model="value"
      :data="treeData"
      v-bind="configModel"
      :show-checkbox="true"
      multiple="true"
    ></kui-tree-select>
  </div>
</template>
<script>
const data = [
  {
    value: "1",
    label: "一级 1",
    children: [
      {
        value: "1-1",
        label: "二级 1-1",
        children: [
          {
            value: "1-1-1",
            label: "三级 1-1-1",
          },
        ],
      },
    ],
  },
  {
    value: "2",
    label: "一级 2",
    children: [
      {
        value: "2-1",
        label: "二级 2-1",
        children: [
          {
            value: "2-1-1",
            label: "三级 2-1-1",
          },
        ],
      },
      {
        value: "2-2",
        label: "二级 2-2",
        children: [
          {
            value: "2-2-1",
            label: "三级 2-2-1",
          },
        ],
      },
    ],
  },
  {
    value: "3",
    label: "一级 3",
    children: [
      {
        value: "3-1",
        label: "二级 3-1",
        children: [
          {
            value: "3-1-1",
            label: "三级 3-1-1",
          },
        ],
      },
      {
        value: "3-2",
        label: "二级 3-2",
        children: [
          {
            value: "3-2-1",
            label: "三级 3-2-1",
          },
        ],
      },
    ],
  },
];
export default {
  data() {
    return {
      value: "1",
      treeData: data,
      model: {
        val: "",
      },
      items: [
        {
          mold: "tree-select",
          prop: "val",
          label: "树节点",
          data: data,
          showCheckbox: false,
          multiple: true,
          change: this.handleChange,
        },
      ],
      configModel: {
        showCheckbox: false,
        multiple: true,
        collapseTags: false,
      },
      configItems: [
        {
          mold: "radio",
          prop: "showCheckbox",
          label: "显示多选框",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "multiple",
          label: "多选",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "collapseTags",
          label: "选项收起",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
      ],
    };
  },
  watch: {
    configModel: {
      deep: true,
      handler() {
        this.model.val = "";
        this.val = "";
        for (const key in this.configModel) {
          this.items[0][key] = this.configModel[key];
        }
      },
    },
  },
  methods: {
    handleChange() {
      console.log(this.model.val);
    },
  },
};
</script>
```

## 可清空

与清空图标组合使用，快捷清空结果，恢复到初始状态。

```vue preview
<template>
  <div>
    <kui-tree-select
      v-model="value"
      :data="treeData"
      v-bind="configModel"
      multiple="true"
      clearable
    ></kui-tree-select>
  </div>
</template>
<script>
const data = [
  {
    value: "1",
    label: "一级 1",
    children: [
      {
        value: "1-1",
        label: "二级 1-1",
        children: [
          {
            value: "1-1-1",
            label: "三级 1-1-1",
          },
        ],
      },
    ],
  },
  {
    value: "2",
    label: "一级 2",
    children: [
      {
        value: "2-1",
        label: "二级 2-1",
        children: [
          {
            value: "2-1-1",
            label: "三级 2-1-1",
          },
        ],
      },
      {
        value: "2-2",
        label: "二级 2-2",
        children: [
          {
            value: "2-2-1",
            label: "三级 2-2-1",
          },
        ],
      },
    ],
  },
  {
    value: "3",
    label: "一级 3",
    children: [
      {
        value: "3-1",
        label: "二级 3-1",
        children: [
          {
            value: "3-1-1",
            label: "三级 3-1-1",
          },
        ],
      },
      {
        value: "3-2",
        label: "二级 3-2",
        children: [
          {
            value: "3-2-1",
            label: "三级 3-2-1",
          },
        ],
      },
    ],
  },
];
export default {
  data() {
    return {
      value: "1",
      treeData: data,
      model: {
        val: "",
      },
      items: [
        {
          mold: "tree-select",
          prop: "val",
          label: "树节点",
          data: data,
          showCheckbox: false,
          multiple: true,
          change: this.handleChange,
        },
      ],
      configModel: {
        showCheckbox: false,
        multiple: true,
        collapseTags: false,
      },
      configItems: [
        {
          mold: "radio",
          prop: "showCheckbox",
          label: "显示多选框",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "multiple",
          label: "多选",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "collapseTags",
          label: "选项收起",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
      ],
    };
  },
  watch: {
    configModel: {
      deep: true,
      handler() {
        this.model.val = "";
        this.val = "";
        for (const key in this.configModel) {
          this.items[0][key] = this.configModel[key];
        }
      },
    },
  },
  methods: {
    handleChange() {
      console.log(this.model.val);
    },
  },
};
</script>
```

## 有禁用选项

```vue preview
<template>
  <div>
    <kui-tree-select
      v-model="value"
      :data="treeData"
      v-bind="configModel"
    ></kui-tree-select>
  </div>
</template>
<script>
const data = [
  {
    value: "1",
    label: "一级 1",
    children: [
      {
        value: "1-1",
        label: "二级 1-1",
        disabled: true,
        children: [
          {
            value: "1-1-1",
            label: "三级 1-1-1",
          },
        ],
      },
    ],
  },
  {
    value: "2",
    label: "一级 2",
    disabled: true,
    children: [
      {
        value: "2-1",
        label: "二级 2-1",
        children: [
          {
            value: "2-1-1",
            label: "三级 2-1-1",
          },
        ],
      },
      {
        value: "2-2",
        label: "二级 2-2",
        children: [
          {
            value: "2-2-1",
            label: "三级 2-2-1",
          },
        ],
      },
    ],
  },
  {
    value: "3",
    label: "一级 3",
    children: [
      {
        value: "3-1",
        label: "二级 3-1",
        children: [
          {
            value: "3-1-1",
            label: "三级 3-1-1",
          },
        ],
      },
      {
        value: "3-2",
        label: "二级 3-2",
        children: [
          {
            value: "3-2-1",
            label: "三级 3-2-1",
          },
        ],
      },
    ],
  },
];
export default {
  data() {
    return {
      value: "1",
      treeData: data,
      model: {
        val: "",
      },
      items: [
        {
          mold: "tree-select",
          prop: "val",
          label: "树节点",
          data: data,
          showCheckbox: false,
          multiple: false,
          change: this.handleChange,
        },
      ],
      configModel: {
        showCheckbox: false,
        multiple: true,
        collapseTags: false,
      },
      configItems: [
        {
          mold: "radio",
          prop: "showCheckbox",
          label: "显示多选框",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "multiple",
          label: "多选",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "collapseTags",
          label: "选项收起",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
      ],
    };
  },
  watch: {
    configModel: {
      deep: true,
      handler() {
        this.model.val = "";
        this.val = "";
        for (const key in this.configModel) {
          this.items[0][key] = this.configModel[key];
        }
      },
    },
  },
  methods: {
    handleChange() {
      console.log(this.model.val);
    },
  },
};
</script>
```

## 可搜索

当用户对选项数据较为熟悉时，可使用搜索功能快速定位目标选项。

```vue preview
<template>
  <div>
    <kui-tree-select
      v-model="value"
      :data="treeData"
      v-bind="configModel"
      multiple="true"
      filterable
    ></kui-tree-select>
  </div>
</template>
<script>
const data = [
  {
    value: "1",
    label: "一级 1",
    children: [
      {
        value: "1-1",
        label: "二级 1-1",
        children: [
          {
            value: "1-1-1",
            label: "三级 1-1-1",
          },
        ],
      },
    ],
  },
  {
    value: "2",
    label: "一级 2",
    children: [
      {
        value: "2-1",
        label: "二级 2-1",
        children: [
          {
            value: "2-1-1",
            label: "三级 2-1-1",
          },
        ],
      },
      {
        value: "2-2",
        label: "二级 2-2",
        children: [
          {
            value: "2-2-1",
            label: "三级 2-2-1",
          },
        ],
      },
    ],
  },
  {
    value: "3",
    label: "一级 3",
    children: [
      {
        value: "3-1",
        label: "二级 3-1",
        children: [
          {
            value: "3-1-1",
            label: "三级 3-1-1",
          },
        ],
      },
      {
        value: "3-2",
        label: "二级 3-2",
        children: [
          {
            value: "3-2-1",
            label: "三级 3-2-1",
          },
        ],
      },
    ],
  },
];
export default {
  data() {
    return {
      value: "1",
      treeData: data,
      model: {
        val: "",
      },
      items: [
        {
          mold: "tree-select",
          prop: "val",
          label: "树节点",
          data: data,
          showCheckbox: false,
          multiple: true,
          change: this.handleChange,
        },
      ],
      configModel: {
        showCheckbox: false,
        multiple: true,
        collapseTags: false,
      },
      configItems: [
        {
          mold: "radio",
          prop: "showCheckbox",
          label: "显示多选框",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "multiple",
          label: "多选",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
        {
          mold: "radio",
          prop: "collapseTags",
          label: "选项收起",
          options: [
            {
              label: "是",
              value: true,
            },
            {
              label: "否",
              value: false,
            },
          ],
        },
      ],
    };
  },
  watch: {
    configModel: {
      deep: true,
      handler() {
        this.model.val = "";
        this.val = "";
        for (const key in this.configModel) {
          this.items[0][key] = this.configModel[key];
        }
      },
    },
  },
  methods: {
    handleChange() {
      console.log(this.model.val);
    },
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-tree-select
    disabled="true"
    v-model="value"
    :data="treeData"
    v-bind="configModel"
  ></kui-tree-select>
</template>
```
