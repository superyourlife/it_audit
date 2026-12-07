## 百分比

```vue preview
<template>
  <div>
    <kui-number-plus v-model="num1" type="hundredRatio">
      <template #append>%</template>
    </kui-number-plus>
  </div>
</template>
<script>
export default {
  data() {
    return {
      num1: 0.2,
    };
  },
};
</script>
```

## 千分比

```vue preview
<template>
  <kui-number-plus v-model="num2" type="thousandRatio">
    <template #append>‰</template>
  </kui-number-plus>
</template>
<script>
export default {
  data() {
    return {
      num2: 0.3,
    };
  },
};
</script>
```

## 小数占位符

可设置小数的位数。定长的输出，对于不足的补 0。

```vue preview
<template>
  <kui-number-plus v-model="number" step="0.1" :precision="2"></kui-number-plus>
</template>
<script>
export default {
  data() {
    return {
      number: 3.5,
    };
  },
};
</script>
```

## 金额

整数部分从右往左，每三位加一个逗号分隔。支持自定义金额单位。

默认边输入边使用气泡框显示大写。可通过属性变更为常驻输入框下方显示。

```vue preview
<template>
  <div style="padding:20px;">
    <kui-number-plus v-model="num3" type="thousandth" :showChineseNum="false">
      <template #append>元</template>
    </kui-number-plus>
    <br /><br />
    <kui-number-plus v-model="num2" type="thousandth" :showChineseNum="false">
      <template #prepend>￥</template>
    </kui-number-plus>
  </div>
</template>
<script>
export default {
  data() {
    return {
      num2: 15000000000,
      num3: 15000000000,
    };
  },
  methods: {
    getVal() {
      console.log(this.num1);
      console.log(this.num2);
      console.log(this.num3);
    },
  },
};
</script>
```
