### 导入word转换成html

:::tip 提示
需要在`toolbar`中添加`transformword2html`来开启该功能。如果word文件中带有**图片**，需要配置**自定义上传图片方法**来处理图片文件。
:::

```vue
<template>
  <KuiRichtext v-model="content" :config="config" in-wrapper></KuiRichtext>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import {
  KuiRichtext,
  type RichTextSettings,
} from "@szkingdom.koca.pro/richtext";
const content = ref("请输入您的内容……");
const config = {
  images_upload_handler: (blobInfo, progress) =>
    new Promise((resolve, reject) => {
      resolve(`data:;base64,${blobInfo.base64()}`);
      // resolve('https://p9-passport.byteacctimg.com/img/user-avatar/fc36aab9103b32e5c2da4c79a0806c66~90x90.awebp');
    }),
  toolbar: "transformword2html",
} as RichTextSettings;
</script>
```
