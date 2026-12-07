<title-com title="何时使用"></title-com>
⦁ 需在一对互斥选项之间切换时；

⦁ 切换状态，直接生效；

<title-com title="场景示例"></title-com>

## 基础用法

开关不带文字。常与表单 label 组合使用。

```vue preview
<template>
  <kui-switch v-model="value" active-color="#3261FF" inactive-color="#DCDCDC">
  </kui-switch>
</template>
<script>
  export default {
    data() {
      return {
        value: true,
      };
    },
  };
</script>
```

## 带文字

为了方便用户直观理解开关对应状态及含义，开关切换时文字同步切换。

```vue preview
<template>
  <kui-switch
    v-model="value"
    inner-active-text="是"
    inner-inactive-text="否"
    active-color="#3261FF"
    inactive-color="#DCDCDC"
  >
  </kui-switch>
</template>
<script>
  export default {
    data() {
      return {
        value: false,
      };
    },
  };
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-switch v-model="value1" disabled> </kui-switch>
  <kui-switch v-model="value2" disabled> </kui-switch>
</template>
<script>
  export default {
    data() {
      return {
        value1: true,
        value2: false,
      };
    },
  };
</script>
```

## 自适应宽度

宽度根据描述内容自适应。开关上的文字不超过 4 个。
```vue preview
<template>
  <kui-switch
    v-model="value"
    inner-active-text="开启"
    inner-inactive-text="关闭"
  >
  </kui-switch>
</template>
<script>
  export default {
    data() {
      return {
        value: false,
      };
    },
  };
</script>
```

## 可改变尺寸、图标

视觉上更加醒目，为了方便用户直观理解开关对应状态及含义，开关切换时图标同步切换。用于特殊场景，例如切换显示模式。
```vue preview
<template>
  <kui-switch
    v-model="value"
    inner-active-icon-class="el-icon-sunny"
    inner-inactive-icon-class="el-icon-moon"
  >
  </kui-switch>
</template>
<script>
  export default {
    data() {
      return {
        value: false,
      };
    },
  };
</script>
```

<title-com title="推荐 & 错误示范"></title-com>

开关文案要求准确简洁，推荐使用开关控制的内容，避免加入逻辑词语或与开发作用相反的词语。

<img src="./img/tuijiancuowushifan1.svg" title="" />

当开关按钮上的文字较长时，推荐使用 label + 开关。避免将长文案放在开关按钮上。

<img src="./img/tuijiancuowushifan2.svg" title="" />

开和关的状态需分别使用不同文案时，可自定义按钮的图标或文案，必要时还可提供解释说明。避免将文案放在开关按钮的左右两侧。

<img src="./img/tuijiancuowushifan3.svg" title="" />

需要直接反馈或生效，推荐使用 switch 开关，不使用 checkbox 多选框。

<img src="./img/tuijiancuowushifan4.svg" title="" />
