### 节点 tooltip 属性设置<VersionTag>V4.4.0</VersionTag>

可配置`show-overflow-tooltip`关闭单元格内容超出后显示的 tooltip，默认为 `true`

默认情况下，单元格内容超出后显示的 tooltip 自带一个复制按钮，通过配置 `tooltip-options` 中 `copy` 属性来关闭。

:::warning
**注意**

1. 需要设置 `label-width` ，节点内容超出后才会出现 tooltip

2. 在 V4.4.0 版本中，默认关闭复制按钮；后续版本默认开启

:::

```vue
<template>
  <kui-tree
    :data="data"
    :props="{ label: (data) => `${data.label}-${data.label}` }"
    highlight-current
    :btns="btns"
    :label-width="400"
    @node-click="handleNodeClick"
    :tooltip-options="{ copy: false }"
    default-expand-all
    :show-overflow-tooltip="true"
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
