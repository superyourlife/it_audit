## 基础用法

可体验到滑块最小值、最大值、步长、当前选中值。

```vue preview
<template>
  <kui-slider v-model="value" style="padding:20px"> </kui-slider>
</template>
<script>
export default {
  data() {
    return {
      value: 20,
    };
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-slider :modelValue="20" style="padding:20px" disabled> </kui-slider>
</template>
```

## 竖向滑块

```vue preview
<template>
  <kui-slider
    v-model="slider1"
    style="padding:20px"
    :min="form.min"
    :max="form.max"
    :step="form.step"
    :showStops="form.showStops"
    :showTooltip="form.showTooltip"
    :formatTooltip="form.isFormatTooltip ? formatTooltip : null"
    :showInput="form.showInput"
    :range="form.range"
    :width="300"
    :vertical="true"
    height="150px"
  >
  </kui-slider>
</template>
<script>
export default {
  data() {
    return {
      form: {
        min: 0,
        max: 100,
        step: 1,
        showStops: false,
        showTooltip: true,
        isFormatTooltip: false,
        showInput: false,
        range: false,
        vertical: false,
      },
      slider1: 30,
      items: [
        {
          mold: "number",
          prop: "min",
          label: "最小值",
        },
        {
          mold: "number",
          prop: "max",
          label: "最大值",
        },
        {
          mold: "number",
          prop: "step",
          label: "步长",
        },
        {
          mold: "switch",
          prop: "showStops",
          label: "间断点",
        },
        {
          mold: "switch",
          prop: "showTooltip",
          label: "显示 Tooltip",
        },
        {
          mold: "switch",
          prop: "isFormatTooltip",
          label: "格式化 Tooltip",
        },
        {
          mold: "switch",
          prop: "showInput",
          label: "显示输入框",
        },
        {
          mold: "switch",
          prop: "range",
          label: "范围选择",
        },
        {
          mold: "switch",
          prop: "vertical",
          label: "竖向模式",
        },
      ],
    };
  },
  methods: {
    formatTooltip(val) {
      return val / 100;
    },
  },
};
</script>
```

## 带刻度值

用于特殊的输入场景。

```vue preview
<template>
  <kui-slider
    v-model="value"
    style="padding:20px"
    width="370"
    :marks="{
      0: '0°C',
      20: '20°C',
      40: '40°C',
      60: '60°C',
      80: '80°C',
      100: '100°C',
    }"
  >
  </kui-slider>
</template>
<script>
export default {
  data() {
    return {
      value: 20,
    };
  },
};
</script>
```

## 带输入框

与输入框搭配使用，对数值进行精确输入、快速的调整。

```vue preview
<template>
  <div style="display: flex; align-items: center;">
    <kui-slider
      v-model="value"
      style="padding:20px"
      width="270"
      :show-tooltip="false"
    >
    </kui-slider>
    <kui-number v-model="value" type="text" />
  </div>
</template>
<script>
export default {
  data() {
    return {
      value: 30,
    };
  },
};
</script>
```

## 显示标记

设置 marks 来自定义显示离散值的文字标记。

```vue preview
<template>
  <kui-slider v-model="value" style="padding:20px" :marks="marks" />
</template>
<script>
import { h } from "vue";
export default {
  data() {
    return {
      value: 60,
      marks: {
        0: "0°C",
        15: "15°C",
        37: "37°C",
        50: {
          style: {
            color: "#1989FA",
          },
          label: h("strong", {}, "50%"),
        },
      },
    };
  },
};
</script>
```
