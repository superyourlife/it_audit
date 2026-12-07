当同类信息需要区分层级关系时，可借助块组件将信息整合，帮助界面更好的展示信息层级;

将信息整理后分标题、内容等区域聚合展现，一般作为信息简洁介绍。

## 基础块

只展示文本，可自定义宽、高。

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" is-block>
      <p>
        内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字
      </p>
    </kui-field>
  </div>
</template>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```

## 带副标题

当想进一步对标题进行解释时可用副标题说明

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" sub-title="副标题" is-block>
      <p>内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字</p>
    </kui-field>
  </div>
</template>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```

## 带折叠图标

展开或收起正文。

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" :closable="true" is-block>
      <p>内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字</p>
    </kui-field>
  </div>
</template>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```

## 无数据

当无数据时显示空数据样式。

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" is-empty is-block>
      <p>内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字</p>
    </kui-field>
  </div>
</template>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```

## 加载中

数据较多或网络较慢时显示加载中样式。

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" is-block>
      <span style="color:blue;font-size:30px;margin-left:50%"
        ><i class="el-icon-loading"></i
      ></span>
    </kui-field>
  </div>
</template>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```

## 带按钮&插槽

标题右侧带按钮、插槽。

```vue preview
<template>
  <div class="field-demo">
    <kui-field title="标题" is-block :btns="[{ text: '按钮' }]">
      <p>内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字</p>
    </kui-field>
  </div>
  <br />
  <div class="field-demo">
    <kui-field is-block title="标题">
      <template #title-right>
        自定义输入框&nbsp;&nbsp;<kui-input
          width="130px"
          v-model="value"
          @keyup.native.enter="textInput(value)"
        ></kui-input>
      </template>
      <p>{{ pText }}</p>
    </kui-field>
  </div>
</template>
<script>
export default {
  data() {
    return {
      value: null,
      pText: "内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字",
    };
  },
  methods: {
    textInput(value) {
      if (value) {
        this.pText = value;
      }
    },
  },
};
</script>
<style>
.field-demo {
  background-color: #f1f5f8;
  padding: 2px 2px;
}
</style>
```
