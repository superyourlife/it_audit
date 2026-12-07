## 基础用法

简单列表展示。

```vue preview
<template>
  <kui-list :data="list" :width="300" :height="260" @node-click="handleClick">
  </kui-list>
</template>
<script>
export default {
  data() {
    return {
      labelKeyList: ["name", "age"],
      list: [
        {
          value: 0,
          label: "信息1",
        },
        {
          value: 1,
          label: "信息2222222222222222222222222222222",
        },
        {
          value: 2,
          label: "信息1",
        },
        {
          value: 3,
          label: "信息2",
        },
        {
          value: 4,
          label: "信息1",
        },
        {
          value: 5,
          label: "信息2",
        },
        {
          value: 6,
          label: "信息1",
        },
        {
          value: 7,
          label: "信息2",
        },
        {
          value: 8,
          label: "信息1",
        },
        {
          value: 9,
          label: "信息2",
        },
      ],
    };
  },
  methods: {
    handleClick(obj, idx) {
      console.log(obj, idx);
    },
  },
};
</script>
```

## 带操作按钮

右侧带操作按钮（如增、删、改等）。

```vue preview
<template>
  <kui-input
    v-model="value1"
    @blur="inputUpdata"
    type="text"
    id="inputText"
    v-show="display"
  ></kui-input>
  <kui-list
    :data="list"
    :width="300"
    :btns="btns"
    :height="260"
    @node-click="handleClick"
  >
  </kui-list>
</template>
<script>
export default {
  data() {
    return {
      value1: "",
      listIndex: null,
      display: false,
      btns: [
        {
          text: "修改",
          type: "text",
          size: "small",
          click: this.updateList,
        },
        {
          text: "删除",
          type: "text",
          size: "small",
          click: this.delList,
        },
      ],
      list: [
        {
          value: 0,
          label: "信息1",
        },
        {
          value: 1,
          label: "信息22222222222222222222222222222222",
        },
        {
          value: 2,
          label: "信息1",
        },
        {
          value: 3,
          label: "信息2",
        },
        {
          value: 4,
          label: "信息1",
        },
        {
          value: 5,
          label: "信息2",
        },
        {
          value: 6,
          label: "信息1",
        },
        {
          value: 7,
          label: "信息2",
        },
        {
          value: 8,
          label: "信息1",
        },
        {
          value: 9,
          label: "信息2",
        },
      ],
    };
  },
  methods: {
    inputUpdata(value) {
      this.value1 = value;
      this.list[this.listIndex].label = this.value1;
      this.display = false;
      this.value1 = null;
    },
    handleClick(obj, idx) {
      console.log(obj, idx);
    },
    labelKeyFunc(obj) {
      return obj.value ? "函数式构造信息1" : "函数式构造信息2";
    },
    setIcon(obj) {
      return obj.value ? "kui-icon-star" : "kui-icon-delete";
    },
    updateList(obj) {
      let text = document.querySelector("#inputText");
      this.display = !this.display;
      this.listIndex = obj.value;
    },
    delList(obj) {
      this.list = this.list.filter((item) => obj.value !== item.value);
    },
  },
};
</script>
```

## 带图标

在每个节点前添加图标，方便用户快速理解。

```vue preview
<template>
  <div>
    <kui-list :data="list" :width="300" icon="kui-icon-star"> </kui-list>
    <br />
    <kui-list :data="list" :width="300" :icon="setIcon"> </kui-list>
    <br />
  </div>
</template>
<script>
export default {
  data() {
    return {
      labelKeyList: ["name", "age"],
      list: [
        {
          value: 0,
          label: "信息1",
        },
        {
          value: 1,
          label: "信息22222222222222222222222222222222",
        },
        {
          value: 2,
          label: "信息1",
        },
      ],
    };
  },
  methods: {
    setIcon(obj) {
      return obj.value ? "kui-icon-star" : "kui-icon-delete";
    },
  },
};
</script>
```

## 可筛选

添加筛选控件。

```vue preview
<template>
  <div>
    <kui-list
      :data="data"
      :filterable="true"
      :width="400"
      :btnsToolbar="btnsToolbar1"
      :showCount="true"
      :selectable="true"
      placeholder="请输入名称进行查询"
      btnsToolbarFloat="left"
    ></kui-list>
  </div>
</template>
<script>
export default {
  data() {
    return {
      labelValue: 3,
      data: [
        {
          value: true,
          label: "信息1",
        },
        {
          value: false,
          label: "信息222222222",
        },
        {
          value: false,
          label: "信息3",
        },
      ],
      btnsToolbar1: [
        {
          text: "新增",
          icon: "kui-icon-plus",
          click: this.addList,
        },
      ],
    };
  },
  methods: {
    addList(obj) {
      let labelText = {
        value: false,
        label: `信息${++this.labelValue}`,
      };
      this.data.push(labelText);
    },
  },
};
</script>
```

## 默认选中

单选列表，默认选中一项。

```vue preview
<template>
  <div>
    <kui-list :data="list" :width="300" :height="260"> </kui-list>
  </div>
</template>
<script>
export default {
  data() {
    return {
      list: [
        {
          value: 0,
          label: "信息1",
          isCurrent: true,
        },
        {
          value: 1,
          label: "信息2",
        },
        {
          value: 2,
          label: "信息1",
        },
        {
          value: 3,
          label: "信息2",
        },
        {
          value: 4,
          label: "信息1",
        },
        {
          value: 5,
          label: "信息2",
        },
        {
          value: 6,
          label: "信息1",
        },
        {
          value: 7,
          label: "信息2",
        },
        {
          value: 8,
          label: "信息1",
        },
        {
          value: 9,
          label: "信息2",
        },
      ],
    };
  },
  methods: {},
};
</script>
```

## 大数据

数据较多时使用。

```vue preview
<template>
  <div style="height:702px;">
    <kui-list
      v-model="model"
      :data="data"
      :filterable="true"
      :showCount="true"
      :useVirtual="true"
      height="100%"
      :selectable="true"
      :btnsToolbar="btnsToolbar"
      btnsToolbarFloat="left"
      :dataChangeScrollTop="true"
      :width="700"
      selectMode="2"
      labelKey="name"
      valueKey="id"
      @select="onSelect"
    ></kui-list>
    <br />
  </div>
</template>
<script>
export default {
  data() {
    return {
      listNumber: 1000,
      dataNumber: 1000,
      data: [],
      model: {
        isSelectedAll: false,
        selectedData: [],
        excludeData: [],
      },
      btnsToolbar: [
        {
          text: "新增",
          icon: "kui-icon-plus",
          click: this.addListNumber,
        },
      ],
    };
  },
  created() {
    this.setData(this.listNumber);
  },
  methods: {
    setData(length) {
      this.data = Array.from({ length: length }, (_, idx) => ({
        id: "0x" + idx,
        name: "李华" + idx,
        age: 28,
        gender: "男",
        birth: "1990-10-20",
        height: 180,
        address: ["深圳", "广州", "武汉"][Math.floor(Math.random() * 3)] + idx,
      }));
    },
    onSelect() {
      console.log(this.model);
    },
    addListNumber() {
      let listData = {
        id: `0x${++this.dataNumber}`,
        name: `李华${this.dataNumber}`,
        age: 28,
        gender: "男",
        birth: "1990-10-20",
        height: 180,
      };
      this.data.push(listData);
    },
  },
};
</script>
<style>
.list-node,
.list-sel-item {
  box-sizing: border-box;
}
</style>
```

<!-- ## 带标题列表

一个标题，多行列表。

<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
::: -->

<!-- ## 多行文字列表

多行列表，且每行有标题+文字描述。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

<!-- ## 带图片列表

每行列表带图片。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

<title-com title="推荐/错误示范"></title-com>

文字描述避免过长，最多显示 3 行（无法完整显示时使用省略符号），鼠标悬浮后使用文字气泡展示完整内容。

<img src="./img/tuijiancuowushifan1.svg" title="" />
