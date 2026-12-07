## 基础展示树形

基础的树形结构展示。

```vue preview
<template>
  <kui-tree
    :data="data"
    :props="defaultProps"
    @node-click="handleNodeClick"
  ></kui-tree>
</template>
<script>
export default {
  data() {
    return {
      data: [
        {
          label: "一级 1",
          children: [
            {
              label: "二级 1-1",
              children: [
                {
                  label: "三级 1-1-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 2",
          children: [
            {
              label: "二级 2-1",
              children: [
                {
                  label: "三级 2-1-1",
                },
              ],
            },
            {
              label: "二级 2-2",
              children: [
                {
                  label: "三级 2-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 3",
          children: [
            {
              label: "二级 3-1",
              children: [
                {
                  label: "三级 3-1-1",
                },
              ],
            },
            {
              label: "二级 3-2",
              children: [
                {
                  label: "三级 3-2-1",
                },
              ],
            },
          ],
        },
      ],
      defaultProps: {
        children: "children",
        label: "label",
      },
    };
  },
  methods: {
    handleNodeClick(data) {
      console.log(data);
    },
  },
};
</script>
```

## 带多选框树形

在基础树结构上提供多选框控件。

```vue preview
<template>
  <kui-tree
    :data="data"
    :props="defaultProps"
    :multiple="true"
    width="300"
  ></kui-tree>
</template>
<script>
export default {
  data() {
    return {
      data: [
        {
          label: "1",
          children: [
            {
              label: "1-1",
              children: [
                {
                  label: "1-1-1",
                },
                {
                  label: "1-1-2",
                },
              ],
            },
            {
              label: "1.2",
              children: [
                {
                  label: "1-2-1",
                },
                {
                  label: "1-2-2",
                },
              ],
            },
          ],
        },
        {
          label: "2",
          children: [
            {
              label: "2-1",
              children: [
                {
                  label: "2-1-1",
                },
              ],
            },
            {
              label: "2-2",
              children: [
                {
                  label: "2-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "3",
          children: [
            {
              label: "3-1",
              children: [
                {
                  label: "3-1-1",
                },
              ],
            },
            {
              label: "3-2",
              children: [
                {
                  label: "3-2-1",
                },
              ],
            },
          ],
        },
      ],
      defaultProps: {
        children: "children",
        label: "label",
      },
    };
  },
  methods: {
    handleNodeClick(data) {
      console.log(data);
    },
  },
};
</script>
```

## 带图标树形

每个层级可自定义添加图标，更清晰的知道标题的含义。

```vue preview
<template>
  <kui-tree
    :data="data"
    icon="el-icon-eleme"
    :props="defaultProps"
    @node-click="handleNodeClick"
  ></kui-tree>
</template>
<script>
export default {
  data() {
    return {
      data: [
        {
          label: "一级 1",
          children: [
            {
              label: "二级 1-1",
              children: [
                {
                  label: "三级 1-1-1",
                },
              ],
            },
            {
              label: "二级 1-2",
              children: [
                {
                  label: "三级 1-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 2",
          children: [
            {
              label: "二级 2-1",
              children: [
                {
                  label: "三级 2-1-1",
                },
              ],
            },
            {
              label: "二级 2-2",
              children: [
                {
                  label: "三级 2-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 3",
          children: [
            {
              label: "二级 3-1",
              children: [
                {
                  label: "三级 3-1-1",
                },
              ],
            },
            {
              label: "二级 3-2",
              children: [
                {
                  label: "三级 3-2-1",
                },
              ],
            },
          ],
        },
      ],
      defaultProps: {
        children: "children",
        label: "label",
      },
    };
  },
  methods: {
    handleNodeClick(data) {
      console.log(data);
    },
  },
};
</script>
```

## 带操作树形

可对节点进行操作（如增、删、改、拖动等）。

```vue preview
<template>
  <div>
    <kui-tree
      ref="tree"
      v-model="treeVal"
      width="400"
      :data="data"
      :multiple="model.multiple"
      :icon="model.icon"
      :indent="model.indent"
      :expand-on-click-node="model.expandOnClickNode"
      :check-on-click-node="model.checkOnClickNode"
      :accordion="model.accordion"
      :expand="expand"
      :draggable="model.draggable"
      :show-check-key="showCheckKey"
      :hoverShowCheck="model.hoverShowCheck"
      :btns="btns"
      :label-width="200"
    ></kui-tree>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      treeVal: "1",
      btns: [
        {
          type: "text",
          text: "按钮1",
        },
        {
          type: "text",
          text: "按钮2",
          click: this.btnClick,
        },
        {
          type: "text",
          text: "按钮3",
          click: this.btnClick,
        },
      ],
      model: {
        multiple: false,
        icon: "el-icon-eleme",
        expandOnClickNode: true,
        checkOnClickNode: true,
        accordion: false,
        filter: "",
        draggable: false,
        expandFlag: true,
        hoverShowCheck: true,
        expandNum: 1,
        expandArr: [],
        change: 0,
      },
      data: [
        {
          label: "一级 1",
          children: [
            {
              label: "二级 1-1",
              children: [
                {
                  label: "三级 1-1-1",
                },
                {
                  label: "三级 1-1-2",
                },
              ],
            },
          ],
        },
        {
          label: "一级 2",
          children: [
            {
              label: "二级 2-1",
              children: [
                {
                  label: "三级 2-1-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 3",
          children: [
            {
              label: "二级 3-1",
              children: [
                {
                  label: "三级 3-1-1",
                },
              ],
            },
            {
              label: "二级 3-2",
              children: [
                {
                  label: "三级 3-2-1",
                },
              ],
            },
          ],
        },
      ],
    };
  },
  computed: {
    expand() {
      if (this.model.change === 0) {
        return this.model.expandFlag;
      } else if (this.model.change === 1) {
        return this.model.expandNum;
      } else {
        return this.model.expandArr;
      }
    },
  },
  methods: {
    changeHoverShowCheck() {
      this.$refs.tree.createRoot(this.data);
    },
    showCheckKey(data) {
      if (data.label === "没有多选框") {
        return false;
      }
      return true;
    },
    filter(val) {
      this.$refs.tree.filter(val);
    },
    btnClick(data) {
      console.log(data.label);
    },
  },
};
</script>
```

## 显示连接线

针对子项层级较深且较多的情况，需要更明确表示子父级关系。

```vue preview
<template>
  <kui-tree
    :data="data"
    :label-key="labelKey"
    expand
    :showIndentLine="true"
  ></kui-tree>
</template>
<script>
export default {
  data() {
    return {
      labelKey: "label",
      data: [
        {
          id: 1,
          label: "一级 1",
          children: [
            {
              id: 4,
              label: "二级 1-1",
              children: [
                {
                  id: 9,
                  label: "三级 1-1-1",
                },
                {
                  id: 10,
                  label: "三级 1-1-2",
                },
              ],
            },
          ],
        },
        {
          id: 2,
          label: "一级 2",
          children: [
            {
              id: 5,
              label: "二级 2-1",
            },
            {
              id: 6,
              label: "二级 2-2",
            },
          ],
        },
        {
          id: 3,
          label: "一级 3",
          children: [
            {
              id: 7,
              label: "二级 3-1",
            },
            {
              id: 8,
              label: "二级 3-2",
              children: [
                {
                  id: 11,
                  label: "三级 3-2-1",
                },
                {
                  id: 12,
                  label: "三级 3-2-2",
                },
                {
                  id: 13,
                  label: "三级 3-2-3",
                },
              ],
            },
          ],
        },
      ],
    };
  },
};
</script>
```

## 可拖拽的树

可拖拽的树节点，进行位置互换。

```vue preview
<template>
  <kui-tree
    :data="data"
    draggable="true"
    :props="defaultProps"
    @node-click="handleNodeClick"
  ></kui-tree>
</template>
<script>
export default {
  data() {
    return {
      data: [
        {
          label: "一级 1",
          children: [
            {
              label: "二级 1-1",
              children: [
                {
                  label: "三级 1-1-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 2",
          children: [
            {
              label: "二级 2-1",
              children: [
                {
                  label: "三级 2-1-1",
                },
              ],
            },
            {
              label: "二级 2-2",
              children: [
                {
                  label: "三级 2-2-1",
                },
              ],
            },
          ],
        },
        {
          label: "一级 3",
          children: [
            {
              label: "二级 3-1",
              children: [
                {
                  label: "三级 3-1-1",
                },
              ],
            },
            {
              label: "二级 3-2",
              children: [
                {
                  label: "三级 3-2-1",
                },
              ],
            },
          ],
        },
      ],
      defaultProps: {
        children: "children",
        label: "label",
      },
    };
  },
  methods: {
    handleNodeClick(data) {
      console.log(data);
    },
  },
};
</script>
```
