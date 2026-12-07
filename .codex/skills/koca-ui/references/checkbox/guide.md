## 基础用法

常用于表单中数据多选的场景。

```vue preview
<template>
  <div class="demo">
    <kui-checkbox-group
      v-model="check1"
      :border="form.isBorder"
      :is-button="form.isButton"
      :text-color="form.textColor"
      :fill="form.fillColor"
      :loading="form.loading"
      :min="form.min"
      :max="form.max"
      :options="[
        { value: 'top', label: '选项一' },
        { value: 'bottom', label: '选项二' },
        { value: 'left', label: '选项三' },
        { value: 'right', label: '选项四' },
      ]"
    ></kui-checkbox-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      check1: ["top"],
      form: {
        isBorder: false,
        isButton: false,
        textColor: "white",
        fillColor: "blue",
        min: 0,
        max: 4,
        loading: false,
      },
    };
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <div class="demo">
    <kui-checkbox-group
      v-model="check1"
      :border="form.isBorder"
      :is-button="form.isButton"
      :text-color="form.textColor"
      :fill="form.fillColor"
      :loading="form.loading"
      :min="form.min"
      :max="form.max"
      disabled="true"
      :options="[
        { value: 'top', label: '选中禁用状态' },
        { value: 'bottom', label: '未选中禁用状态' },
      ]"
    ></kui-checkbox-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      check1: ["top"],
      form: {
        isBorder: false,
        isButton: false,
        textColor: "white",
        fillColor: "blue",
        min: 0,
        max: 2,
        loading: false,
      },
    };
  },
};
</script>
```

## 全选/半选

常用于表格、穿梭框。设置 `indeterminate` 属性展示半选效果

```vue preview
<template>
  <div class="demo">
    <kui-checkbox-group
      v-model="check1"
      :border="form.isBorder"
      :is-button="form.isButton"
      :text-color="form.textColor"
      :fill="form.fillColor"
      :loading="form.loading"
      :min="form.min"
      :max="form.max"
      disabled="true"
      :options="[
        { value: 'top', label: '选中禁用状态' },
        { value: 'bottom', label: '未选中禁用状态' },
      ]"
    ></kui-checkbox-group>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      check1: ["top"],
      form: {
        isBorder: false,
        isButton: false,
        textColor: "white",
        fillColor: "blue",
        min: 0,
        max: 2,
        loading: false,
      },
    };
  },
};
</script>
```
