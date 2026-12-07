### 禁用状态

可将 Tree 的某些节点设置为禁用状态

通过`disabled`设置禁用状态。

```vue
<template>
  <kui-tree :data="data" :props="defaultProps" show-checkbox />
</template>

<script lang="ts" setup>
const defaultProps = {
  children: "children",
  label: "label",
  disabled: "disabled",
};

const data = [
  {
    id: 1,
    label: "Level one 1",
    children: [
      {
        id: 3,
        label: "Level two 2-1",
        children: [
          {
            id: 4,
            label: "Level three 3-1-1",
          },
          {
            id: 5,
            label: "Level three 3-1-2",
            disabled: true,
          },
        ],
      },
      {
        id: 2,
        label: "Level two 2-2",
        disabled: true,
        children: [
          {
            id: 6,
            label: "Level three 3-2-1",
          },
          {
            id: 7,
            label: "Level three 3-2-2",
            disabled: true,
          },
        ],
      },
    ],
  },
];
</script>
```
