## 基础标签

基础标题可以有不同的颜色。

```vue preview
<template>
  <div class="tag-demo">
    <kui-tag type="info">标签</kui-tag>&nbsp;&nbsp;
    <kui-tag type="success">标签</kui-tag>&nbsp;&nbsp;
    <kui-tag type="warning">标签</kui-tag>&nbsp;&nbsp;
    <kui-tag type="danger">标签</kui-tag>&nbsp;&nbsp;
    <kui-tag>标签</kui-tag>&nbsp;&nbsp;
  </div>
</template>
```

## 带图标的标签

用图标来辅助标签分类或表达标签的属性。

```vue preview
<template>
  <div class="tag-demo">
    <kui-tag icon-float="left" type="info" icon="el-icon-close">close</kui-tag
    >&nbsp;&nbsp;
    <kui-tag icon-float="left" type="warning" icon="el-icon-user">user</kui-tag
    >&nbsp;&nbsp;
    <kui-tag icon-float="left" icon="el-icon-plus">increase</kui-tag
    >&nbsp;&nbsp;
    <kui-tag icon-float="left" icon="el-icon-share">share</kui-tag>&nbsp;&nbsp;
  </div>
</template>
```

## 可删除和添加标签

可配合保存、关闭小图标使用。

```vue preview
<template>
  <div>
    <kui-tag
      v-for="tag in tags2"
      :key="tag + '2'"
      style="margin:10px;"
      class="tag-demo"
      closable
      @click="click"
      @icon-click="deleteTag(tag)"
      >{{ tag }}</kui-tag
    >
    <kui-tag
      @icon-click="addTag"
      icon="kui-icon-close"
      type="info"
      @click="addTag"
      >增加标签</kui-tag
    >
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      tags2: ["标签一", "标签二", "标签三"],
      idx: 0,
    };
  },
  methods: {
    deleteTag(tag) {
      this.tags2.splice(this.tags2.indexOf(tag), 1);
    },
    addTag() {
      this.tags2.push("新标签" + this.idx++);
    },
    click() {
      console.log("click");
    },
    iconClick(data) {
      console.log(data.userName);
    },
  },
};
</script>
<style>
*,
*::before,
*::after {
  box-sizing: border-box;
}
body {
  margin: 0;
}
.tag-demo {
  margin: 10px;
}
</style>
```

## 不同形状的标签

如圆角长方形、半边圆角长方型形状。

```vue preview
<template>
  <div class="tag-box">
    <div class="tag-demo">
      <kui-tag type="info">标签</kui-tag>&nbsp;&nbsp;
      <kui-tag type="success">标签</kui-tag>&nbsp;&nbsp;
      <kui-tag type="warning">标签</kui-tag>&nbsp;&nbsp;
      <kui-tag type="danger">标签</kui-tag>&nbsp;&nbsp;
      <kui-tag>标签</kui-tag>
    </div>
    <br />
    <div class="tag-demo">
      <kui-tag style="border-radius:15px" type="info">标签</kui-tag>&nbsp;&nbsp;
      <kui-tag style="border-radius:15px" type="success">标签</kui-tag
      >&nbsp;&nbsp;
      <kui-tag style="border-radius:15px" type="warning">标签</kui-tag
      >&nbsp;&nbsp;
      <kui-tag style="border-radius:15px" type="danger">标签</kui-tag
      >&nbsp;&nbsp;
      <kui-tag style="border-radius:15px">标签</kui-tag>
    </div>
  </div>
</template>
<style scoped></style>
```
