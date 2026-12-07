## 基础用法

常用于表单数据选项的选择。

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      v-model="radio1"
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      v-model="radio1"
      :options="[
        { value: 'top', label: '选中禁用态', disabled: 'true' },
        { value: 'bottom', label: '未选中禁用态', disabled: 'true' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```

## 竖向排列

常用于问卷考题、每项文本较长横导致排换行、选项强对比的场景

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      style="display:flex;flex-direction:column;height:150px;justify-content:space-between;padding:20px;"
      v-model="radio1"
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```

## 按钮样式

视觉上更醒目，适合强调选项的场景。

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      v-model="radio1"
      :is-button="true"
      fill=""
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```

有禁用项

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      v-model="radio1"
      :is-button="true"
      fill=""
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三', disabled: 'true' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```

### 带有边框

```vue preview
<template>
  <div class="demo">
    <kui-radio-group
      v-model="radio1"
      border
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-radio-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      radio1: "top",
    };
  },
};
</script>
```
