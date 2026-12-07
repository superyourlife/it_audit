### 基础用法

基础的树形结构展示

```vue
<template>
  <kui-tree
    :data="data"
    :props="{ label: (data: any) => `${data.label}-${data.label}` }"
    highlight-current
    :btns="btns"
    :label-width="400"
    tooltip-effect="light"
    accordion
    :indent="12"
    :hover-show-check="true"
    :is-current-show-check="true"
    node-key="label"
    @node-click="handleNodeClick"
  >
  </kui-tree>
</template>

<script lang="ts" setup>
interface Tree {
  label: string;
  children?: Tree[];
}

const handleNodeClick = (data: Tree) => {
  console.log(data);
};

const btns = [
  { text: "test", type: "text" },
  {
    text: "test",
    type: "text",
    click: handleNodeClick,
  },
];

const data: Tree[] = [
  {
    label: "一级 1",
    children: [
      {
        label: "二级 1-1",
        children: [
          {
            label:
              "三级 1-1-1123123123123123123123三级 1-1-1123123123123123123123三级 1-1-1123123123123123123123",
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
];

const defaultProps = {
  children: "children",
  label: "label",
};
</script>
```
