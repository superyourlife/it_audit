## 基础用法

简约模式，不包含工具栏。

```vue preview
<template>
  <div class="demo">
    <kui-button @click="setData">生成数据</kui-button>
    <kui-button @click="getData">获取数据</kui-button>
    <kui-button @click="clearData">清空数据</kui-button>
    <br /><br />
    <kui-json-editor
      ref="editor"
      type="json"
      v-model="data"
      mode="write"
      :copy-btn-visible="true"
      @after-copy="afterCopy"
    ></kui-json-editor>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      data: { a: 1 },
      jsonData: "{age:15}",
    };
  },
  methods: {
    setData() {
      this.$refs.editor.setData(this.jsonData);
    },
    getData() {
      const data = this.$refs.editor.getData();
      console.log(data);
    },
    clearData() {
      this.$refs.editor.editor.setText("");
    },
    afterCopy() {
      this.$message.success("复制成功");
    },
  },
};
</script>
```
