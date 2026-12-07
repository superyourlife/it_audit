## 基础用法

固定高度、用于多行文本的输入框。设置输入的最大字符数并展示字符数。

```vue preview
<template>
  <div>
    <kui-textarea
      v-model="value"
      placeholder="请输入"
      :readonly="false"
      :rows="5"
      width="200px"
      rows="3"
      resize="none"
      show-word-limit="true"
      :maxlength="20"
    >
    </kui-textarea>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value: "",
    };
  },
};
</script>
```

## 不同状态

常用的状态包含只读、禁用、错误。

```vue preview
<template>
  <div>
    <kui-textarea
      v-model="value1"
      placeholder="只读多行文本框"
      :readonly="true"
      :rows="5"
      width="200px"
      rows="3"
      resize="none"
      :maxlength="20"
    >
    </kui-textarea>
    <br /><br />
    <kui-textarea
      v-model="value2"
      placeholder="禁用多行文本框"
      :readonly="false"
      disabled="true"
      width="200px"
      rows="3"
      resize="none"
      :maxlength="20"
    >
    </kui-textarea>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      value1: "只读多行文本框",
      value2: "",
      value3: "",
    };
  },
};
</script>
```
