<title-com title="何时使用"></title-com>

当一个模块的同类信息不能自然形成区块感，可借助卡片组件将信息整合，帮助界面信息模块感更强;

将信息整理后分类别聚合展现，一般作为简洁介绍或信息的入口。

<title-com title="场景示例"></title-com>

## 基础卡片

只查看文本，包含标题、内容。

```vue preview
<template>
  <el-card class="box-card">
    <template #header class="clearfix">
      <span style="font-weight:500">标题</span>
    </template>
    <div class="text item">
      这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容这是卡片内容
    </div>
  </el-card>
</template>

<style scoped>
  .text {
    font-size: 14px;
    line-height:24px;
  }
  .box-card {
    width: 293px;
  }
</style>
```
