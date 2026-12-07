## 基础用法

用户点击按钮弹出文件选择框。

```vue preview
<template>
  <kui-upload-pro
    action="/admin/import"
    :file-list="fileList"
    template-id="org-import"
    :headers="importHeaders"
    :is-reconnect="false"
    :websocket="false"
    width="400px"
    accept="txt"
  >
    <kui-button type="default" icon="kui-icon-import" :stopClick="false"
      >导入</kui-button
    >
  </kui-upload-pro>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      fileList: [],
      importHeaders: {},
    };
  },
  created() {
    if (
      this.getLocalStorage("token", false) !== null &&
      this.getLocalStorage("token", false) !== ""
    ) {
      this.importHeaders = {
        Lang: this.getLocalStorage("language") || "zh-CN",
        Authorization: `Bearer ${this.getLocalStorage("token") || ""}`,
      };
    }
  },
  methods: {
    getLocalStorage(key, jsonFlag) {
      return jsonFlag
        ? JSON.parse(localStorage.getItem(key))
        : localStorage.getItem(key);
    },
  },
};
</script>
```

## 不同的状态

包含“初始状态”、“导入中”、“导入成功”、“导入失败” 4 种状态。

```vue preview
<template>
  <kui-upload-pro
    action="/admin/import"
    :file-list="fileList"
    template-id="org-import"
    :headers="importHeaders"
    :is-reconnect="false"
    :websocket="false"
    width="400px"
    accept="txt"
  >
    <kui-button type="default" icon="kui-icon-import" :stopClick="false"
      >导入</kui-button
    >
  </kui-upload-pro>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      fileList: [],
      importHeaders: {},
    };
  },
  created() {
    if (
      this.getLocalStorage("token", false) !== null &&
      this.getLocalStorage("token", false) !== ""
    ) {
      this.importHeaders = {
        Lang: this.getLocalStorage("language") || "zh-CN",
        Authorization: `Bearer ${this.getLocalStorage("token") || ""}`,
      };
    }
  },
  methods: {
    getLocalStorage(key, jsonFlag) {
      return jsonFlag
        ? JSON.parse(localStorage.getItem(key))
        : localStorage.getItem(key);
    },
  },
};
</script>
```

## 批量导入

批量导入通常作为一个单独的功能出现，上传的文件用列表或表格来承载。由于批量导入需要的时间较长，支持手动合并导入。

可通过设置`maxCount`来限制上传文件的数量。

```vue preview
<template>
  <div style="display: flex;">
    <kui-upload-pro
      action="/admin/import"
      :file-list="fileList"
      template-id="org-import"
      :headers="importHeaders"
      :is-reconnect="false"
      :websocket="false"
      width="auto"
      accept="txt"
    >
      <kui-button type="default" :stopClick="false">选择文件</kui-button>
    </kui-upload-pro>
    <kui-button disabled style="margin-left: 10px;">导入</kui-button>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      fileList: [],
      importHeaders: {},
    };
  },
  created() {
    if (
      this.getLocalStorage("token", false) !== null &&
      this.getLocalStorage("token", false) !== ""
    ) {
      this.importHeaders = {
        Lang: this.getLocalStorage("language") || "zh-CN",
        Authorization: `Bearer ${this.getLocalStorage("token") || ""}`,
      };
    }
  },
  methods: {
    getLocalStorage(key, jsonFlag) {
      return jsonFlag
        ? JSON.parse(localStorage.getItem(key))
        : localStorage.getItem(key);
    },
  },
};
</script>
```
