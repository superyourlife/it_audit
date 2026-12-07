### 展开指定节点

```vue
<template>
  <kui-button @click="handleClick">展开第一个节点</kui-button>

  <kui-tree
    ref="treeRef"
    :data="data"
    :props="{ label: (data) => `${data.label}-${data.label}` }"
    highlight-current
    :btns="btns"
    :label-width="400"
    tooltip-effect="light"
    node-key="label"
  >
  </kui-tree>
</template>

<script lang="ts" setup>
import { ref } from "vue";

interface Tree {
  label: string;
  children?: Tree[];
}

const autoExpandParent = ref(true);

const treeRef = ref(null);

const btns = [
  { text: "test", type: "text" },
  {
    text: "test",
    type: "text",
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

function handleClick() {
  const firstNode = treeRef.value?.getNode("一级 1");
  treeRef.value?.expandNode(firstNode);
}
</script>
```
