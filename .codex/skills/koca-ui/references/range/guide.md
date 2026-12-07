## 基础用法

带有最大，最小值的范围输入。

```vue preview
<template>
  <kui-range
    v-model="range"
    :begin="begin"
    :end="end"
    separator=" - "
    @change="handleChange"
  >
  </kui-range>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      range: [6, 8],
      begin: { mold: "input", max: 9, min: 0 },
      end: { mold: "input", max: 19, min: 0 },
    };
  },
  methods: {
    handleChange(val) {
      console.log(val);
    },
  },
};
</script>
```

## 数字输入框用法

支带有最大，最小值的范围输入。

```vue preview
<template>
  <kui-range
    v-model="range"
    :begin="begin"
    :end="end"
    separator=" - "
    @change="handleChange"
  >
  </kui-range>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      range: [6, 8],
      begin: { mold: "number", max: 9, min: 0, controlsPosition: "right" },
      end: { mold: "number", max: 19, min: 0, controlsPosition: "right" },
    };
  },
  methods: {
    handleChange(val) {
      console.log(val);
    },
  },
};
</script>
```
