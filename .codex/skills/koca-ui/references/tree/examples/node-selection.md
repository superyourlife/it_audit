### 树节点的选择

本例展示如何获取和设置选中节点。获取和设置各有两种方式：通过 node 或通过 key。如果需要通过 key 来获取或设置，则必须设置`node-key`。

```vue
<template>
  <kui-checkbox v-model="checkOnClickNode">点击节点时选中节点</kui-checkbox>
  <kui-checkbox v-model="checkStrictly">父子是否相关</kui-checkbox>
  <kui-divider :margin="10" />
  <kui-tree
    ref="treeRef"
    :data="data"
    show-checkbox
    default-expand-all
    node-key="id"
    highlight-current
    :props="defaultProps"
    :check-on-click-node="checkOnClickNode"
    :check-strictly="checkStrictly"
  />

  <div class="buttons">
    <kui-button @click="getCheckedNodes">get by node</kui-button>
    <kui-button @click="getCheckedKeys">get by key</kui-button>
    <kui-button @click="setCheckedNodes">set by node</kui-button>
    <kui-button @click="setCheckedKeys">set by key</kui-button>
    <kui-button @click="resetChecked">reset</kui-button>
  </div>
</template>

<script setup>
import { ref } from "vue";

const checkOnClickNode = ref(false);
const checkStrictly = ref(false);

const treeRef = ref();

const getCheckedNodes = () => {
  console.log(treeRef.value.getCheckedNodes(false, false));
};
const getCheckedKeys = () => {
  console.log(treeRef.value.getCheckedKeys(false));
};
const setCheckedNodes = () => {
  treeRef.value.setCheckedNodes(
    [
      {
        id: 5,
        label: "Level two 2-1",
      },
      {
        id: 9,
        label: "Level three 1-1-1",
      },
    ],
    false,
  );
};
const setCheckedKeys = () => {
  treeRef.value.setCheckedKeys([3], false);
};
const resetChecked = () => {
  treeRef.value.setCheckedKeys([], false);
};

const defaultProps = {
  children: "children",
  label: "label",
};

const data = [
  {
    id: 1,
    label: "Level one 1",
    children: [
      {
        id: 4,
        label: "Level two 1-1",
        children: [
          {
            id: 9,
            label: "Level three 1-1-1",
          },
          {
            id: 10,
            label: "Level three 1-1-2",
          },
        ],
      },
    ],
  },
  {
    id: 2,
    label: "Level one 2",
    children: [
      {
        id: 5,
        label: "Level two 2-1",
      },
      {
        id: 6,
        label: "Level two 2-2",
      },
    ],
  },
  {
    id: 3,
    label: "Level one 3",
    children: [
      {
        id: 7,
        label: "Level two 3-1",
      },
      {
        id: 8,
        label: "Level two 3-2",
      },
    ],
  },
];
</script>
```
