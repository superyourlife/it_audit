## 右侧增减

可直接在输入框内修改数值，还可以使用输入框右侧的箭头按钮增大或减小数值。可设置数值范围。

```vue preview
<template>
  <kui-number v-model="value" controls-position="right"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 0,
    };
  },
};
</script>
```

## 两侧增减

可直接在输入框内修改数值，还可以使用输入框右侧的箭头按钮增大或减小数值。可设置数值范围。

```vue preview
<template>
  <kui-number v-model="value"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 0,
    };
  },
};
</script>
```

## 步进

允许定义递增递减的步进控制

设置`step`属性可以控制步长。

```vue preview
<template>
  <kui-number v-model="value" :step="2" controls-position="right"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 5,
    };
  },
};
</script>
```

## 严格步进

`step-strictly`属性接受一个`Boolean`。 如果这个属性被设置为`true`，则只能输入步进的倍数。

```vue preview
<template>
  <kui-number
    v-model="value"
    :step="2"
    step-strictly
    controls-position="right"
  ></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 5,
    };
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-number v-model="value" disabled controls-position="right"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 66,
    };
  },
};
</script>
```

## 小数输入

可设置数值的精度、步长。

```vue preview
<template>
  <kui-number
    v-model="value"
    controls-position="right"
    :precision="2"
    :step="0.1"
  ></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 0.4,
    };
  },
};
</script>
```

## 带默认值

可以设置输入框的默认值。

```vue preview
<template>
  <kui-number v-model="value" controls-position="right"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 100,
    };
  },
};
</script>
```

## 自适应宽度

可设置计数器的宽度，常用于较大数值的输入场景。

```vue preview
<template>
  <kui-number
    v-model="value"
    controls-position="right"
    width="400"
  ></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 10000,
    };
  },
};
</script>
```

## 不设置数值范围

不设置最大值和最小值

```vue preview
<template>
  <kui-number v-model="value" controls-position="right"></kui-number>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: 1,
    };
  },
};
</script>
```
