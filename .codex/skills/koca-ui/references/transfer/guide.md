## 基础用法

需要两框之间的元素迁移时，便于元素的选择。

```vue preview
<template>
  <kui-transfer
    style="margin:20px"
    v-model="transfer1"
    :options="data"
    :filterable="false"
    filter-placeholder="请输入搜索内容"
  >
  </kui-transfer>
</template>
<script>
export default {
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 15; i++) {
        data.push({
          value: i,
          label: `选项 ${i}`,
          // disabled: i % 4 === 0,
        });
      }
      return data;
    };
    return {
      data: generateData(),
      transfer1: [],
    };
  },
};
</script>
```

## 带搜索框

支持搜索功能，当穿梭框中数据量较大时，让用户更快捷的定位待操作数据项。

```vue preview
<template>
  <kui-transfer
    style="margin:20px"
    v-model="transfer1"
    :options="data"
    :filterable="true"
    filter-placeholder="请输入搜索内容"
  >
  </kui-transfer>
</template>
<script>
export default {
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 15; i++) {
        data.push({
          value: i,
          label: `备选项 ${i}`,
          // disabled: i % 4 === 0,
        });
      }
      return data;
    };
    return {
      data: generateData(),
      transfer1: [],
    };
  },
};
</script>
```

## 与 tree 树形组合

选项列表中含有树形结构。

```vue preview
<template>
  <kui-transfer
    style="margin:20px"
    v-model="transfer1"
    :options="data"
    :filterable="false"
    filter-placeholder="请输入搜索内容"
  >
  </kui-transfer>
</template>
<script>
export default {
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 15; i++) {
        data.push({
          value: i,
          label: `备选项 ${i}`,
          // disabled: i % 4 === 0,
        });
      }
      return data;
    };
    return {
      data: generateData(),
      transfer1: [],
    };
  },
};
</script>
```

## 自定义渲染数据、底部、操作按钮

穿梭框的数据渲染、底部、操作按钮都可以自定义渲染。

```vue preview
<template>
  <div>
    <kui-transfer
      v-model="value"
      style="text-align: left; display: inline-block;margin:20px;"
      filterable
      :left-default-checked="[2, 3]"
      :right-default-checked="[1]"
      :render-content="renderFunc"
      :titles="['可选数据', '已选数据']"
      :button-texts="[]"
      :options="data"
      @change="handleChange"
    >
      <template #left-footer>
        <kui-button class="transfer-footer" size="small">操作</kui-button>
      </template>
      <template #right-footer>
        <kui-button class="transfer-footer" size="small">操作</kui-button>
      </template>
    </kui-transfer>
  </div>
</template>
<script>
export default {
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 20; i++) {
        data.push({
          value: `选项 ${i}`,
          label: `这里是副文本`,
          disabled: i % 7 === 0,
        });
      }
      return data;
    };
    return {
      data: generateData(),
      value: [1],
      value4: [1],
      renderFunc(h, option) {
        return option.value + "-" + option.label;
      },
    };
  },
  methods: {
    handleChange(value, direction, movedKeys) {
      console.log(value, direction, movedKeys);
    },
  },
};
</script>
```

```vue preview
<template>
  <div>
    <kui-transfer
      v-model="value"
      style="text-align: left; display: inline-block;margin:20px;"
      filterable
      :left-default-checked="[2, 3]"
      :right-default-checked="[1]"
      :render-content="renderFunc"
      :titles="['可选数据', '已选数据']"
      :button-texts="[]"
      :options="data"
      @change="handleChange"
    >
      <template #left-footer>
        <kui-button
          style="margin-left:15px;"
          class="transfer-footer"
          size="small"
          >文本</kui-button
        >
        <kui-button :type="null" class="transfer-footer" size="small"
          >文本</kui-button
        >
      </template>
      <template #right-footer>
        <kui-button
          style="margin-left:15px;"
          class="transfer-footer"
          size="small"
          >文本</kui-button
        >
        <kui-button :type="null" class="transfer-footer" size="small"
          >文本</kui-button
        >
      </template>
    </kui-transfer>
  </div>
</template>
<script>
export default {
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 20; i++) {
        data.push({
          value: `选项 ${i}`,
          label: `这里是副文本`,
          disabled: i % 7 === 0,
        });
      }
      return data;
    };
    return {
      data: generateData(),
      value: [1],
      value4: [1],
      renderFunc(h, option) {
        return `${option.value} - ${option.label}`;
      },
    };
  },
  methods: {
    handleChange(value, direction, movedKeys) {
      console.log(value, direction, movedKeys);
    },
  },
};
</script>
```

## 允许拖拽排序

支持通过上下拖拽数据项调整其排列顺序。

```vue preview
<template>
  <kui-transfer> </kui-transfer>
</template>
```
