## 基础用法

用户点击按钮弹出文件选择框。

```vue preview
<template>
  <kui-upload
    class="upload-demo"
    style="padding:20px;"
    action="https://jsonplaceholder.typicode.com/posts/"
    :on-preview="handlePreview"
    :on-remove="handleRemove"
    :before-remove="beforeRemove"
    :list-type="form.listtype"
    :limit="5"
    :on-exceed="handleExceed"
    :file-list="fileList"
    :on-success="handleSuccess"
    :on-download-success="handleDownloadSuccess"
  >
    <kui-button
      size="small"
      icon="kui-icon-upload"
      :type="null"
      :stopClick="false"
      >点击上传</kui-button
    >
    <template #tip> 图片支持jpg、png格式，不超过3M </template>
  </kui-upload>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      form: {
        listtype: "text",
      },
      items: [],
    };
  },
  methods: {
    handleRemove(file, fileList) {
      console.log(fileList);
    },
    handlePreview(file) {
      console.log("handlePreview");
    },
    handleExceed(files, fileList) {
      this.$message.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
          files.length + fileList.length
        } 个文件`,
      );
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确定移除 ${file.name}？`);
    },
    handleSuccess(res, file) {},
    handleDownloadSuccess(res, file) {},
  },
};
</script>
```

## 不同状态

包含“初始状态”、“上传中”、“上传成功”、“上传失败” 4 种状态。

```vue preview
<template>
  <div class="demo">
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      label-width="100"
      item-width="270"
    ></kui-form>
    <br />
    <kui-upload
      class="upload-demo"
      style="padding:20px;"
      action="https://jsonplaceholder.typicode.com/posts/"
      :on-preview="handlePreview"
      :on-remove="handleRemove"
      :before-remove="beforeRemove"
      :list-type="form.listtype"
      :limit="3"
      :on-exceed="handleExceed"
      :file-list="fileList"
      :on-success="handleSuccess"
      :on-download-success="handleDownloadSuccess"
    >
      <kui-button
        size="small"
        icon="kui-icon-upload"
        :type="null"
        :stopClick="false"
        >点击上传</kui-button
      >
      <template #tip> 图片支持jpg、png格式，不超过3M </template>
    </kui-upload>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      form: {
        listtype: "text",
      },
      fileList: [
        {
          name: "wallpaper.jpg",
          url: "./wallpaper.jpg",
        },
        {
          name: "wallhaven.jpg",
          url: "./wallhaven.jpg",
        },
      ],
    };
  },
  methods: {
    handleRemove(file, fileList) {
      console.log(file, fileList);
    },
    handlePreview(file) {
      console.log(file);
    },
    handleExceed(files, fileList) {
      this.$message.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
          files.length + fileList.length
        } 个文件`,
      );
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确定移除 ${file.name}？`);
    },
    handleSuccess(res, file) {},
    handleDownloadSuccess(res, file) {},
  },
};
</script>
```

## 拖拽上传

支持拖拽文件到指定区域上传。

```vue preview
<template>
  <kui-upload
    style="padding:20px"
    action="https://jsonplaceholder.typicode.com/posts/"
    :file-list="fileList"
    drag
  >
    <i class="kui-icon-upload"></i>
    <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
  </kui-upload>
</template>
```

<!-- ## 头像上传
常搭配预览、删除、重传操作。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

## 照片墙上传

用户可以上传（支持批量上传）图片并在列表中显示缩略图。当上传照片数到达限制后，上传按钮禁用。

```vue preview
<template>
  <div class="demo">
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      label-width="100"
      item-width="270"
    ></kui-form>
    <br />
    <kui-upload
      action="https://jsonplaceholder.typicode.com/posts/"
      :on-preview="handlePreview"
      :on-remove="handleRemove"
      :before-remove="beforeRemove"
      :list-type="form.listtype"
      :limit="5"
      :on-exceed="handleExceed"
      :file-list="fileList"
      :allowDownload="true"
      :on-success="handleSuccess"
      :on-download-success="handleDownloadSuccess"
    >
      <div style="position:relative;width:100%;height:100%">
        <i
          style="position:absolute;top:51px;left:57px;"
          class="kui-icon-plus"
        ></i>
        <div style="position:absolute;top:83px;left:45px;">上传图片</div>
      </div>
    </kui-upload>
  </div>
</template>

<script>
export default {
  name: "Demo",
  data() {
    return {
      form: {
        listtype: "picture-card",
      },
      fileList: [
        {
          name: "wallpaper.jpg",
          url: "https://fuss10.elemecdn.com/3/63/4e7f3a15429bfda99bce42a18cdd1jpeg.jpeg?imageMogr2/thumbnail/360x360/format/webp/quality/100",
          type: "blob",
        },
        {
          name: "wallhaven.jpg",
          url: "https://fuss10.elemecdn.com/3/63/4e7f3a15429bfda99bce42a18cdd1jpeg.jpeg?imageMogr2/thumbnail/360x360/format/webp/quality/100",
          type: "url",
        },
      ],
    };
  },
  methods: {
    handleRemove(file, fileList) {
      console.log(fileList);
    },
    handlePreview(file) {
      console.log("handlePreview");
    },
    handleExceed(files, fileList) {
      this.$message.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
          files.length + fileList.length
        } 个文件`,
      );
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确定移除 ${file.name}？`);
    },
    handleSuccess(res, file) {},
    handleDownloadSuccess(res, file) {},
  },
};
</script>
```

<!-- ## 批量上传
批量上传通常作为一个单独的功能出现，上传的内容用列表或表格来承载。由于批量上传需要的时间较长，支持手动统一上传。
可设置上传文件的最大数量。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

<!-- ## 文件夹上传
支持上传一个文件夹里的所有文件。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

## 手动上传

支持上传一个文件夹里的所有文件。

```vue preview
<template>
  <kui-upload
    style="padding:20px"
    class="upload-demo"
    action="https://jsonplaceholder.typicode.com/posts/"
    :on-preview="handlePreview"
    :on-remove="handleRemove"
    :before-remove="beforeRemove"
    :list-type="form.listtype"
    multiple="true"
    :limit="5"
    :on-exceed="handleExceed"
    :file-list="fileList"
    :allowDownload="true"
    :on-success="handleSuccess"
    :on-download-success="handleDownloadSuccess"
  >
    <kui-button
      size="small"
      icon="kui-icon-upload"
      :type="null"
      :stopClick="false"
      >点击上传</kui-button
    >
  </kui-upload>
</template>

<script>
export default {
  name: "Demo",
  data() {
    return {
      form: {
        listtype: "text",
      },
    };
  },
  methods: {
    handleRemove(file, fileList) {
      console.log(fileList);
    },
    handlePreview(file) {
      console.log("handlePreview");
    },
    handleExceed(files, fileList) {
      this.$message.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
          files.length + fileList.length
        } 个文件`,
      );
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确定移除 ${file.name}？`);
    },
    handleSuccess(res, file) {},
    handleDownloadSuccess(res, file) {},
  },
};
</script>
```

## 支持下载

允许用户下载文件列表里的文件，默认使用文件地址的方式进行下载。

```vue preview
<template>
  <kui-upload
    class="upload-demo"
    style="padding:20px;"
    action="https://jsonplaceholder.typicode.com/posts/"
    :on-preview="handlePreview"
    :on-remove="handleRemove"
    :before-remove="beforeRemove"
    :list-type="form.listtype"
    multiple
    :limit="5"
    allow-download="true"
    :on-exceed="handleExceed"
    :file-list="fileList"
    :allowDownload="true"
    :on-success="handleSuccess"
    :on-download-success="handleDownloadSuccess"
  >
    <kui-button
      size="small"
      icon="kui-icon-upload"
      type="null"
      :stopClick="false"
      >点击上传</kui-button
    >
  </kui-upload>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      form: {
        listtype: "text",
      },
      items: [],
      fileList: [
        {
          name: "wallpaper.jpg",
          url: "./wallpaper.jpg",
        },
        {
          name: "wallhaven.jpg",
          url: "./wallhaven.jpg",
        },
      ],
    };
  },
  methods: {
    handleRemove(file, fileList) {
      console.log(fileList);
    },
    handlePreview(file) {
      console.log("handlePreview");
    },
    handleExceed(files, fileList) {
      this.$message.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
          files.length + fileList.length
        } 个文件`,
      );
    },
    beforeRemove(file, fileList) {
      return this.$confirm(`确定移除 ${file.name}？`);
    },
    handleSuccess(res, file) {},
    handleDownloadSuccess(res, file) {},
  },
};
</script>
```
