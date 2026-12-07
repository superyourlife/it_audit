### 自定义 Size
很多时候, 内建的大小不满足设计师的要求, 我们可以通过传入自己定义的大小 (数字类型) 来设置

```vue
<template>
  <kui-slider v-model="size"></kui-slider>
    <br />
  <kui-space :size="size">
    <kui-button>Button</kui-button>
    <kui-button>Button</kui-button>
    <kui-button>Button</kui-button>
  </kui-space>
</template>

<script>
export default {
  data() {
    return {
      size: 8,
    };
  },
};
</script>

```

:::tip
不要与使用依赖父元素百分比宽度 (高度) 的元素一起使用, 例如 `ElSlider`, 这样会造成光标不同步
:::
