## 基础用法

含时、分、秒，时、分这两种构成的时间选择。

```vue preview
<template>
  <div>
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      label-width="100"
      item-width="270"
    ></kui-form>
    <br />
    <kui-time
      placeholder="请选择时间"
      v-model="value"
      :is-range="form.isRange"
      :width="270"
      format="HH:mm"
      :icon-float="form.iconFloat"
    >
    </kui-time>
  </div>
</template>
<script>
export default {
  data() {
    return {
      form: {
        isRange: false,
        iconFloat: "right",
      },
      value: "",
    };
  },
};
</script>
```

## 范围选择器

用于某一段时间的选择。

```vue preview
<template>
  <div>
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      label-width="100"
      item-width="270"
    ></kui-form>
    <br />
    <kui-time
      placeholder="请选择时间"
      :is-range="form.isRange"
      :width="270"
      v-model="value3"
      :icon-float="form.iconFloat"
    >
    </kui-time>
  </div>
</template>
<script>
export default {
  data() {
    return {
      form: {
        isRange: true,
        iconFloat: "right",
      },
      value3: [new Date(2016, 9, 10, 8, 40), new Date(2016, 9, 10, 9, 40)],
    };
  },
};
</script>
```

## 禁用状态

禁止输入，或者范围选择中禁止编辑时间。

```vue preview
<template>
  <kui-time icon-float="right" placeholder="请选择时间" disabled> </kui-time
  ><br /><br />
  <kui-time
    :is-range="true"
    icon-float="right"
    placeholder="请选择时间"
    disabled
  >
  </kui-time>
  <br /><br />
  <kui-time
    placeholder="请选择时间"
    :is-range="true"
    :width="270"
    v-model="value3"
    icon-float="right"
    readonly="true"
    start-placeholder="2022-8-8"
  >
  </kui-time>
  <br /><br />
  <kui-time
    placeholder="请选择时间"
    :is-range="true"
    :width="270"
    v-model="value3"
    icon-float="right"
    readonly="true"
    start-placeholder="2022-8-8"
    end-placeholder="2022-9-9"
  >
  </kui-time>
</template>
<script>
export default {
  data() {
    return {
      value3: null,
    };
  },
};
</script>
```

## 带默认值

有默认值的情况，如默认系统时间。

```vue preview
<template>
  <kui-time v-model="value6" icon-float="right" placeholder="请选择时间">
  </kui-time>
</template>
<script>
export default {
  data() {
    return {
      value6: new Date(),
    };
  },
};
</script>
```
