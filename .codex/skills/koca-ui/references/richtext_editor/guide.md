⦁ 当需要输入并编辑文本样式（字体、字号、字重、对齐、行高等）时。

⦁ 当需要上传图片到服务器时。

## 完整模式

显示全部工具栏菜单

```vue preview
<template>
  <kui-richtext v-model="content"></kui-richtext>
</template>
<script>
import { KuiRichtext } from "@szkingdom.koca.pro/richtext";
export default {
  name: "Demo",
  components: {
    KuiRichtext,
  },
  data() {
    return {
      content: "",
    };
  },
};
</script>
```
