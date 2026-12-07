## 基础抽屉

展示性的信息内容，带有黑色蒙层，点击触发按钮抽屉从右滑出，点击遮罩区关闭。

```vue preview
<template>
  <div class="demo">
    <kui-button @click="visible = true">基础抽屉</kui-button>
    <kui-drawer title="标题" :btns="btns" v-model="visible">
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
      <p>我是抽屉内容，我是抽屉内容</p>
    </kui-drawer>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      visible: false,
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
    };
  },
};
</script>
```

## 带表单抽屉

在抽屉中使用表单。

```vue preview
<template>
  <div>
    <kui-button @click="visible = true">表单抽屉</kui-button>
    <kui-drawer
      ref="drawer"
      title="标题"
      v-model="visible"
      direction="rtl"
      custom-class="demo-drawer"
      :btns="btns"
    >
      <kui-form ref="form" :model="form" :items="items"></kui-form>
    </kui-drawer>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    var validatePass = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("不能为空"));
      } else {
        callback();
      }
    };
    return {
      visible: false,
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
      form: {
        userCode: "",
        userType: "",
        birthday: "",
        QQ: "",
        fax: "",
        nameTwo: "",
      },
      items: [
        {
          mold: "select",
          label: "所属类别",
          prop: "userCode",
          required: true,
          options: [
            { value: "0", label: "test" },
            { value: "1", label: "demo" },
          ],
        },
        {
          mold: "select",
          label: "服务",
          prop: "userType",
          required: true,
          options: [
            { value: "0", label: "KCBP服务" },
            { value: "1", label: "KOCA服务" },
          ],
        },
        {
          mold: "select",
          label: "名称",
          prop: "birthday",
          options: [
            { value: "0", label: "服务器" },
            { value: "1", label: "虚拟机" },
          ],
        },
      ],
    };
  },
};
</script>
```

## 带分组抽屉

在抽屉中使用表单。

```vue preview
<template>
  <div class="demo">
    <kui-button @click="visible = true">分组抽屉</kui-button>
    <kui-drawer title="标题" :btns="btns" v-model="visible">
      <kui-form
        ref="form"
        :model="form"
        :items="items"
        labelWidth="120"
        :field-arr="fieldArr"
      ></kui-form>
    </kui-drawer>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    var validatePass = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("不能为空"));
      } else {
        callback();
      }
    };
    return {
      visible: false,
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
      form: {
        userCode: "",
        userType: "",
        birthday: "",
        QQ: "",
        fax: "",
        nameTwo: "",
      },
      items: [
        {
          mold: "select",
          label: "所属类别",
          prop: "userCode",
          required: true,
          options: [
            { value: "0", label: "test" },
            { value: "1", label: "demo" },
          ],
        },
        {
          mold: "select",
          label: "服务",
          prop: "userType",
          required: true,
          options: [
            { value: "0", label: "KCBP服务" },
            { value: "1", label: "KOCA服务" },
          ],
        },
        {
          mold: "select",
          label: "名称",
          prop: "birthday",
          options: [
            { value: "0", label: "服务器" },
            { value: "1", label: "虚拟机" },
          ],
        },
        {
          mold: "select",
          label: "应用信息",
          prop: "QQ",
          required: true,
          options: [
            { value: "0", label: "test" },
            { value: "1", label: "demo" },
          ],
        },
        {
          mold: "select",
          label: "状态",
          prop: "fax",
          required: true,
          options: [
            { value: "0", label: "可用" },
            { value: "1", label: "不可用" },
          ],
        },
        {
          mold: "select",
          label: "名称",
          prop: "nameTwo",
          options: [
            { value: "0", label: "服务器" },
            { value: "1", label: "虚拟机" },
          ],
        },
      ],
      fieldArr: [
        {
          title: "基础信息",
          propArr: ["userCode", "userType", "birthday"],
        },
        {
          title: "更多信息",
          propArr: ["QQ", "fax", "nameTwo"],
        },
      ],
    };
  },
};
</script>
```

## 不同方向抽屉

抽屉自定义位置 “上下左右”。

```vue preview
<template>
  <div>
    <kui-button @click="changeTop">上方抽屉</kui-button>&nbsp;&nbsp;
    <kui-button @click="changeBottom">下方抽屉</kui-button>&nbsp;&nbsp;
    <kui-button @click="changeLeft">左侧抽屉</kui-button>&nbsp;&nbsp;
    <kui-button @click="changeRight">右侧抽屉</kui-button>
    <kui-drawer
      title="标题"
      :btns="btns"
      :direction="direction"
      v-model="visible"
      :size="size"
    >
      <p>我是抽屉内容</p>
      <p>我是抽屉内容</p>
      <p>我是抽屉内容</p>
      <p>我是抽屉内容</p>
      <p>我是抽屉内容</p>
      <p>我是抽屉内容</p>
    </kui-drawer>
  </div>
</template>
<script>
export default {
  data() {
    return {
      visible: false,
      direction: "rtl",
      size: "",
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
    };
  },
  methods: {
    changeTop() {
      this.visible = true;
      this.direction = "ttb";
      this.size = "400px";
    },
    changeBottom() {
      this.visible = true;
      this.direction = "btt";
      this.size = "400px";
    },
    changeLeft() {
      this.visible = true;
      this.direction = "ltr";
      this.size = "500px";
    },
    changeRight() {
      this.visible = true;
      this.direction = "rtl";
      this.size = "500px";
    },
  },
};
</script>
```

## 不同尺寸抽屉

抽屉自定义尺寸“小大”。

```vue preview
<template>
  <kui-button @click="changeSmall">小尺寸抽屉</kui-button>&nbsp;&nbsp;
  <kui-button @click="changeBig">大尺寸抽屉</kui-button>
  <kui-drawer title="标题" :btns="btns" v-model="visible" :size="size">
    <p>{{ text }}</p>
    <p>我是抽屉内容</p>
    <p>我是抽屉内容</p>
  </kui-drawer>
</template>
<script>
export default {
  data() {
    return {
      visible: false,
      direction: "rtl",
      size: "",
      text: "我是抽屉内容",
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
    };
  },
  methods: {
    changeBig() {
      this.visible = true;
      this.text = "我是抽屉内容我是抽屉内容我是抽屉内容我是抽屉内容";
    },
    changeSmall() {
      this.visible = true;
      this.text = "我是抽屉内容";
    },
  },
};
</script>
```

## 多层抽屉

关闭抽屉时，重要信息需要二次确认，对话框确认后关闭抽屉。

```vue preview
<template>
  <div class="demo">
    <kui-button @click="visible = true">多层抽屉</kui-button>
    <kui-drawer
      title="标题"
      :btns="btns"
      :beforeClose="beforeClose"
      v-model="visible"
    >
      <div>
        <span>我是抽屉内容</span>
        <p>我是抽屉内容</p>
        <p>我是抽屉内容</p>
      </div>
    </kui-drawer>
    <kui-dialog
      ref="dialog1"
      title="标题"
      width="30%"
      v-model="visible1"
      :show-ok-btn="true"
      :show-cancel-btn="true"
      :cancel-callback="cancelCallback"
      :ok-callback="cancelCallback"
    >
      我是对话框内容
      <p>我是对话框内容</p>
      <p>我是对话框内容</p>
    </kui-dialog>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      visible: false,
      visible1: false,
      btns: [
        {
          text: "取消",
          key: "cancel",
          type: null,
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
        {
          text: "确认",
          key: "ok",
          click: () => {
            this.visible = false;
            // this.$refs.drawer.closeDrawer();
          },
        },
      ],
    };
  },
  methods: {
    beforeClose(done) {
      this.visible1 = true;
    },
    cancelCallback() {
      this.visible1 = false;
      setTimeout(() => {
        this.visible = false;
      }, 200);
    },
  },
};
</script>
```
