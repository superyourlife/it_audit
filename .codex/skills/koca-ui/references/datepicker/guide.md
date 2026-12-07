## 日期选择器

在弹出面板中选择具体的日期，或者在框内直接输入具体的日期。

```vue preview
<template>
  <kui-date
    v-model="value0"
    placeholder="选择日期"
    value-format="YYYY年MM月DD日"
    icon-float="right"
  />
</template>
<script>
export default {
  data() {
    return {
      value0: "",
    };
  },
};
</script>
```

## 月份选择器

在弹出面板中选择月份，或者在框内直接输入月份。

```vue preview
<template>
  <kui-date
    v-model="value3"
    type="month"
    placeholder="选择月"
    format="YYYY-MM"
    value-format="YYYYMM"
  />
</template>
<script>
export default {
  data() {
    return {
      value3: "",
    };
  },
};
</script>
```

## 年份选择器

在弹出面板中选择年份，或者在框内直接输入年份。

```vue preview
<template>
  <kui-date
    v-model="value2"
    type="year"
    placeholder="选择年"
    format="YYYY"
    value-format="YYYY"
  />
</template>
<script>
export default {
  data() {
    return {
      value2: "",
    };
  },
};
</script>
```

## 周选择器

在弹出面板中选择周，或者在框内直接输入周。

```vue preview
<template>
  <kui-date
    v-model="value1"
    type="week"
    placeholder="选择周"
    format="YYYY第 ww 周"
  />
</template>
<script>
export default {
  data() {
    return {
      value1: "",
    };
  },
};
</script>
```

## 日期时间选择器

带时间的日期选择。

```vue preview
<template>
  <kui-date
    v-model="value2"
    icon-float="right"
    type="date"
    placeholder="选择日期"
    :picker-options="pickerOptions"
  />&nbsp;
  <kui-time
    placeholder="请选择时间"
    v-model="value"
    :is-range="false"
    :width="270"
    icon-float="right"
  >
  </kui-time>
</template>
<script>
export default {
  data() {
    return {
      value: "",
      value2: "",
    };
  },
};
</script>
```

## 范围选择器

支持年、月、日类型，带时间的日期。

```vue preview
<template>
  <kui-date
    v-model="valueData"
    icon-float="right"
    type="daterange"
    style="width: 400px"
    range-separator="-"
    start-placeholder="开始日期"
    end-placeholder="结束日期"
  />
  <br />
  <br />
  <kui-date
    v-model="valueMonth"
    icon-float="right"
    type="daterange"
    style="width: 400px"
    format="YYYY-MM"
    value-format="YYYYMM"
    range-separator="-"
    start-placeholder="开始月份"
    end-placeholder="结束月份"
  />
  <br />
  <br />
  <kui-date
    v-model="valueYear"
    icon-float="right"
    type="daterange"
    format="YYYY"
    value-format="YYYY"
    style="width: 400px"
    range-separator="-"
    start-placeholder="开始年份"
    end-placeholder="结束年份"
  />
  <br />
  <br />
  <kui-date
    v-model="valueData1"
    icon-float="right"
    type="daterange"
    style="width: 500px"
    range-separator="-"
    start-placeholder="开始日期"
    end-placeholder="结束日期"
  />
  <br />
  <br />
  <kui-date
    v-model="valueData2"
    icon-float="right"
    type="daterange"
    style="width: 500px"
    range-separator="-"
    start-placeholder="开始日期"
    end-placeholder="结束日期"
  />
</template>
<script>
export default {
  data() {
    return {
      valueData: "",
      valueMonth: "",
      valueYear: "",
      valueData1: "",
      valueData2: "",
    };
  },
};
</script>
```

## 禁用状态

禁止输入，或者范围选择中禁止编辑日期。

```vue preview
<template>
  <kui-date
    v-model="valueData"
    icon-float="right"
    type="date"
    style="width: 200px"
    disabled="true"
  />
  <br />
  <br />
  <kui-date
    v-model="valueYear"
    icon-float="right"
    type="daterange"
    disabled="true"
    format="YYYY"
    value-format="YYYY"
    style="width: 300px"
    range-separator="-"
    start-placeholder="开始年份"
    end-placeholder="结束年份"
  />

  <br />
  <br />
  <kui-date
    v-model="valueData1"
    icon-float="right"
    type="daterange"
    style="width: 300px"
    readonly="true"
    range-separator="-"
    start-placeholder="2022-8-8"
    end-placeholder="结束日期"
  />

  <br />
  <br />
  <kui-date
    v-model="valueData2"
    icon-float="right"
    type="daterange"
    style="width: 300px"
    readonly="true"
    range-separator="-"
    start-placeholder="2022-8-8"
    end-placeholder="2022-9-9"
  />
</template>
<script>
export default {
  data() {
    return {
      valueData: new Date(),
      valueYear: "",
      valueData1: "",
      valueData2: "",
    };
  },
};
</script>
```

## 带快捷标签

当日期信息具有规律性，作为预设日期选项，点击标签快捷输入。

```vue preview
<template>
  <kui-date
    v-model="value2"
    type="date"
    align="center"
    placeholder="选择日期"
    :picker-options="pickerOptions"
  />
  <kui-date
    v-model="value3"
    type="date"
    align="center"
    placeholder="选择日期"
    shortcuts-placement="top"
    :picker-options="pickerOptions"
  />
</template>

<script>
export default {
  data() {
    return {
      value2: "",
      value3: "",
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now();
        },
        shortcuts: [
          {
            text: "今天",
            onClick(picker) {
              picker.$emit("pick", new Date());
            },
          },
          {
            text: "昨天",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24);
              picker.$emit("pick", date);
            },
          },
          {
            text: "一周前",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() - 3600 * 1000 * 24 * 7);
              picker.$emit("pick", date);
            },
          },
        ],
      },
    };
  },
};
</script>
```

## 带默认值

有默认值的情况。

```vue preview
<template>
  <kui-date
    v-model="value"
    icon-float="right"
    placeholder="选择日期"
    value-format="YYYY年MM月DD日"
  />
</template>
<script>
export default {
  data() {
    return {
      value: new Date(),
    };
  },
};
</script>
```

## 自适应宽度

宽度根据描述内容自适应。通常在空间受限的场景使用。

```vue preview
<template>
  <kui-date
    v-model="valueAuto"
    icon-float="right"
    placeholder="选择日期"
    value-format="YYYY年MM月DD日"
  />
</template>
<script>
export default {
  data() {
    return {
      valueAuto: "",
    };
  },
};
</script>
```
