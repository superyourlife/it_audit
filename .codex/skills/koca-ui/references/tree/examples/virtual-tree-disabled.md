### 大数据树-禁用复选框 ​

节点的复选框可以设置为禁用。

在示例中，属性在 `defaultProps` 中声明了 `disabled`，一些节点被设置为 `disabled：true`。 相应的复选框已禁用，不能点击。

```vue
<template>
  <kui-tree
    style="max-width: 600px"
    :data="data"
    :props="props"
    show-checkbox
    use-virtual
    :height="208"
  />
</template>
<script lang="ts" setup>
interface Tree {
  id: string;
  label: string;
  children?: Tree[];
  disabled: boolean;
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
        disabled: nodeKey.includes("2"),
      };
    });
};

const props = {
  value: "id",
  label: "label",
  children: "children",
  disabled: "disabled",
};
const data = createData(4, 30, 40);
</script>
```
