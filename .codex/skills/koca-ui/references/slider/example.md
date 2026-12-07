## Slider 滑块

通过拖动滑块在一个固定区间内进行选择

```vue usage

```

### 基础用法

在拖动滑块时，显示当前值

通过设置绑定值自定义滑块的初始值

```vue
<template>
  <div class="slider-demo-block">
    <span class="demonstration">默认</span>
    <kui-slider v-model="value1" />
  </div>
  <div class="slider-demo-block">
    <span class="demonstration">自定义初始值</span>
    <kui-slider v-model="value2" />
  </div>
  <div class="slider-demo-block">
    <span class="demonstration">隐藏 Tooltip</span>
    <kui-slider v-model="value3" :show-tooltip="false" />
  </div>
  <div class="slider-demo-block">
    <span class="demonstration">格式化Tooltip</span>
    <kui-slider v-model="value4" :format-tooltip="formatTooltip" />
  </div>
  <div class="slider-demo-block">
    <span class="demonstration">禁用</span>
    <kui-slider v-model="value5" disabled tips="提示信息" />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value1 = ref(0);
const value2 = ref(50);
const value3 = ref(36);
const value4 = ref(48);
const value5 = ref(42);

const formatTooltip = (val: number) => {
  return val / 100;
};
</script>
<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
}
.slider-demo-block .demonstration {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  line-height: 44px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 0;
}
.slider-demo-block .demonstration + .kui-slider {
  flex: 0 0 70%;
}
</style>
```

### 离散值

选项可以是离散的

改变`step`的值可以改变步长，通过设置`show-stops`属性可以显示间断点

```vue
<template>
  <div class="slider-demo-block">
    <span class="demonstration">不显示间断点</span>
    <kui-slider v-model="value1" :step="10" />
  </div>
  <div class="slider-demo-block">
    <span class="demonstration">显示间断点</span>
    <kui-slider v-model="value2" :step="10" show-stops />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value1 = ref(0);
const value2 = ref(0);
</script>

<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
}
.slider-demo-block .demonstration {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  line-height: 44px;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 0;
}
.slider-demo-block .demonstration + .el-slider {
  flex: 0 0 70%;
}
</style>
```

### 带有输入框的滑块

通过输入框设置精确数值

设置`show-input`属性会在右侧显示一个输入框

```vue
<template>
  <div class="slider-demo-block">
    <kui-slider v-model="value" show-input />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value = ref(0);
</script>
<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
  flex: 0 0 70%;
}
</style>
```

### 输入框不同尺寸

设置`input-size`属性可以调整输入框大小

```vue
<template>
  <div class="slider-demo-block">
    <kui-slider v-model="value1" input-size="large" show-input />
    <kui-slider v-model="value2" input-size="default" show-input />
    <kui-slider v-model="value3" input-size="small" show-input />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value1 = ref(0);
const value2 = ref(50);
const value3 = ref(36);
</script>

<style scoped>
.slider-demo-block .kui-slider {
  height: 45px;
}
</style>
```

### 范围选择

支持选择某一数值范围

设置`range`即可开启范围选择，此时绑定值是一个数组，其元素分别为最小边界值和最大边界值

```vue
<template>
  <div class="slider-demo-block">
    <kui-slider v-model="value" range show-stops :max="10" />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value = ref([4, 8]);
</script>
<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
}
</style>
```

### 垂直模式

配置 `vertical` 属性为 `true` 启用垂直模式。 在垂直模式下，必须设置 `height` 属性。

```vue
<template>
  <div class="slider-demo-block">
    <kui-slider v-model="value" vertical height="200px" />
  </div>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const value = ref(0);
</script>
<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
}
</style>
```

### 显示标记

设置 `marks` 属性可以在滑块上显示标记。

```vue
<template>
  <div class="slider-demo-block">
    <kui-slider v-model="value" range :marks="marks" />
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref } from "vue";
import type { CSSProperties } from "vue";

interface Mark {
  style: CSSProperties;
  label: string;
}

type Marks = Record<number, Mark | string>;

const value = ref([30, 60]);
const marks = reactive<Marks>({
  0: "0°C",
  8: "8°C",
  37: "37°C",
  50: {
    style: {
      color: "#1989FA",
    },
    label: "50%",
  },
});
</script>
<style scoped>
.slider-demo-block {
  display: flex;
  align-items: center;
}
.slider-demo-block .el-slider {
  margin-top: 0;
  margin-left: 12px;
}
</style>
```

### 后缀插槽

`append`：滑块后缀构造对象

```vue
<template>
  <kui-slider v-model="value" :append="append" />
  <kui-slider v-model="value3" :append="append2" />
</template>

<script lang="ts" setup>
import { ref, reactive } from "vue";

const value = ref(0);
let value2 = ref(true);
const value3 = ref(50);

const append = reactive({
  mold: "switch",
  modelValue: value2,
});
const append2 = reactive({
  text: "后缀文本",
});
</script>
```
