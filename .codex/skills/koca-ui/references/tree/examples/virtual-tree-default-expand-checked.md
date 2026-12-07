### 大数据树-默认扩展和默认检查 ​

树节点可以在初始化阶段被设置为展开或选中。

分别通过 `default-expanded-keys` 和 `default-checked-keys` 设置默认展开和默认选中的节点

```vue
<template>
  <kui-tree
    style="max-width: 600px"
    :data="data"
    :height="208"
    :props="props"
    show-checkbox
    use-virtual
    :default-checked-keys="defaultCheckedKeys"
    :default-expanded-keys="defaultExpandedKeys"
  />
</template>
<script lang="ts" setup>
import { ref } from "vue";

interface Tree {
  id: string;
  label: string;
  children?: Tree[];
}

const getKey = (prefix: string, id: number) => {
  return `${prefix}-${id}`;
};

const createData = (
  maxDeep: number,
  maxChildren: number,
  minNodesNumber: number,
  deep = 1,
  key = "node",
): Tree[] => {
  let id = 0;
  return Array.from({ length: minNodesNumber })
    .fill(deep)
    .map(() => {
      const childrenNumber =
        deep === maxDeep ? 0 : Math.round(Math.random() * maxChildren);
      const nodeKey = getKey(key, ++id);
      return {
        id: nodeKey,
        label: nodeKey,
        children: childrenNumber
          ? createData(maxDeep, maxChildren, childrenNumber, deep + 1, nodeKey)
          : undefined,
      };
    });
};

const props = {
  value: "id",
  label: "label",
  children: "children",
};
const data = createData(4, 30, 40);
const checkedKeys: string[] = [];
const expanedKeys: string[] = [];
for (const datum of data) {
  const children = datum.children;
  if (children) {
    expanedKeys.push(datum.id);
    checkedKeys.push(children[0].id);
    break;
  }
}

const defaultCheckedKeys = ref(checkedKeys);
const defaultExpandedKeys = ref(expanedKeys);
</script>
```
