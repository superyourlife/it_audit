## 功能对话框

| <b><span style="color:black">构成元素</span></b> | <b><span style="color:black">说明</span></b>                |
| :----------------------------------------------- | :---------------------------------------------------------- |
| <span class="add-symbols">➊</span>标题（必有）   | 必须是纯文字。                                              |
| <span class="add-symbols">➋</span>正文（必有）   | 可包含文字描述、表单、表格、步骤条。                        |
| <span class="add-symbols">➌</span>按钮（必有）   | 弹窗一般为 1~5 个按钮（取消、确认、下一步、上一步、解绑）。 |
| <span class="add-symbols">➍</span>关闭（必有）   | 点击可关闭对话框。                                          |
| <span class="add-symbols">➎</span>遮罩层（必有） | 遮罩层覆盖全页面，遮罩下方的页面内容不响应滚动和点击。      |

<img src="./img/duihuakuangtupian.svg" title="" />

**不同尺寸对话框**
（对话框有最小尺寸“30%”、最大尺寸“70%”，根据不同分辨率按百分比进行自适应，最大高度不可超出一屏。）

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClickSmall">小尺寸</kui-button>
    <kui-button @click="handleClickBig">大尺寸</kui-button>
    <kui-dialog id="dialog-size" title="标题" v-model="visible">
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
    };
  },
  methods: {
    handleClickSmall() {
      this.visible = true;
      let box = document.getElementById("dialog-size");
      box.style.width = "60%";
      box.style.margin = "auto";
      box.style.transform = translateX("-50%");
    },
    handleClickBig() {
      this.visible = true;
      let box = document.getElementById("dialog-size");
      box.style.width = "100%";
      box.style.margin = "auto";
      box.style.transform = translateX("-50%");
    },
  },
};
</script>
<style scoped>
.el-dialog__wrapper {
  z-index: 20012;
}
</style>
```

### 只读内容的对话框

```vue preview
<template>
  <div class="demo">
    <kui-button @click="visible = true">只读对话框</kui-button>
    <kui-dialog
      ref="dialog1"
      title="标题"
      width="30%"
      v-model="visible"
      :show-ok-btn="true"
      :show-cancel-btn="false"
      :cancel-callback="cancelCallback"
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
    };
  },
};
</script>
```

### 带表单内容的对话框（一般为 2 个按钮“取消”、“确认”）

```vue preview
<template>
  <kui-button @click="visible = true">表单对话框</kui-button>
  <kui-dialog
    ref="dialog1"
    title="标题"
    style="width:60%;margin:0 auto;"
    v-model="visible"
    :show-ok-btn="true"
    :show-cancel-btn="true"
    :cancel-callback="cancelCallback"
  >
    <kui-form
      ref="form"
      :model="form"
      style=""
      :items="items"
      :btns="btns"
      class="demo-dialog-form"
      :field-arr="fieldArr"
    ></kui-form>
  </kui-dialog>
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
      form: {
        oldPassword: "",
        newPassword: "",
        clickPassword: "",
      },
      items: [
        {
          label: "旧密码",
          prop: "oldPassword",
          rules: [{ validator: validatePass, trigger: "blur" }],
          required: true,
        },
        {
          label: "新密码",
          prop: "newPassword",
          rules: { valid: "ch[1,8]" },
          required: true,
        },
        {
          label: "确认密码",
          prop: "clickPassword",
          rules: [{ validator: validatePass, trigger: "blur" }],
          required: true,
        },
      ],
    };
  },
};
</script>
<style></style>
```

### 带警告提示的对话框（如提醒、警告、失败、成功）

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClickInfo">提醒对话框</kui-button>
    <kui-button @click="handleClickWarn">警告对话框</kui-button>
    <kui-button @click="handleClickError">失败对话框</kui-button>
    <kui-button @click="handleClickSuccess">成功对话框</kui-button>
    <kui-dialog title="标题" width="30%" v-model="visible">
      <div>
        <div v-show="checkType == 1" class="demo-dialog-warn">
          <kui-alert title="消息提示的文案" type="info"> </kui-alert>
        </div>
        <div v-show="checkType == 2" class="demo-dialog-warn">
          <kui-alert title="警告提示的文案" type="warning"> </kui-alert>
        </div>
        <div v-show="checkType == 3" class="demo-dialog-error">
          <kui-alert title="错误提示的文案" type="error"> </kui-alert>
        </div>
        <div v-show="checkType == 4" class="demo-dialog-success">
          <kui-alert title="成功提示的文案" type="success"> </kui-alert>
        </div>
        <br />
        <br />
        我是对话框内容
        <p>我是对话框内容</p>
        <p>我是对话框内容</p>
      </div>
    </kui-dialog>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      visible: false,
      checkType: 1,
    };
  },
  methods: {
    handleClickInfo() {
      this.visible = true;
      this.checkType = 1;
    },
    handleClickWarn() {
      this.visible = true;
      this.checkType = 2;
    },
    handleClickError() {
      this.visible = true;
      this.checkType = 3;
    },
    handleClickSuccess() {
      this.visible = true;
      this.checkType = 4;
    },
  },
};
</script>
<style>
.demo-dialog-warn {
  position: absolute;
  top: 50px;
  left: 0;
  display: flex;
  justify-content: space-between;
  height: 40px;
  width: 100%;
}
.demo-dialog-success {
  position: absolute;
  top: 50px;
  left: 0;
  display: flex;
  justify-content: space-between;
  height: 40px;
  width: 100%;
  color: #eeeeee;
}
.demo-dialog-error {
  position: absolute;
  top: 50px;
  left: 0;
  display: flex;
  justify-content: space-between;
  height: 40px;
  width: 100%;
  color: #eeeeee;
}
</style>
```

### 带步骤条的对话框

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClick">带步骤条</kui-button>
    <kui-dialog title="标题" width="30%" v-model="visible"
      ><div class="demo-dialog-step">
        <el-steps :active="2" finish-status="success">
          <el-step></el-step>
          <el-step></el-step>
          <el-step></el-step>
        </el-steps>
      </div>
      <br />
      <br />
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
      active: 0,
    };
  },
  methods: {
    handleClick() {
      this.visible = true;
    },
    next() {
      if (this.active++ > 2) this.active = 0;
    },
  },
};
</script>
```

### 带穿梭框的对话框

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClick">带穿梭框</kui-button>
    <kui-dialog title="标题" width="650" v-model="visible">
      <kui-transfer
        v-model="transfer1"
        :options="data"
        panel-width="200px"
        :filterable="true"
        filter-placeholder="请输入搜索内容"
      >
      </kui-transfer>
    </kui-dialog>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    const generateData = (_) => {
      const data = [];
      for (let i = 1; i <= 15; i++) {
        data.push({
          value: i,
          label: `备选项 ${i}`,
          // disabled: i % 4 === 0,
        });
      }
      return data;
    };
    return {
      visible: false,
      data: generateData(),
      transfer1: [1, 2, 3, 4],
    };
  },
  methods: {
    handleClick() {
      this.visible = true;
    },
  },
};
</script>
<style scoped></style>
```

## 确认对话框

常用于删除操作的二次确认，防止数据丢失不可逆。

| <b><span style="color:black">构成元素</span></b> | <b><span style="color:black">说明</span></b>           |
| :----------------------------------------------- | :----------------------------------------------------- |
| <span class="add-symbols">➊</span>标题（必有）   | 可以是纯文字，也可以在文字前带有 icon 来明示状态。     |
| <span class="add-symbols">➋</span>正文（必有）   | 可包含文字描述、通知。                                 |
| <span class="add-symbols">➌</span>按钮（必有）   | 确认弹窗一般为 2 个按钮（“取消、确认”）。              |
| <span class="add-symbols">➍</span>关闭（可选）   | 点击可关闭弹窗。                                       |
| <span class="add-symbols">➎</span>遮罩层（可选） | 遮罩层覆盖全页面，遮罩下方的页面内容不响应滚动和点击。 |

<img src="./img/duihuakuangtupian.svg" title="" />

### 确认对话框

常用于删除操作的二次确认，防止数据丢失不可逆。

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClick">确认提示</kui-button>
    <kui-dialog ref="kDialog" width="30%" title="提示标题" v-model="visible">
      我是对话框内容
    </kui-dialog>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      visible: false,
    };
  },
  methods: {
    handleClick() {
      this.visible = true;
    },
  },
};
</script>
<style scoped></style>
```

## 消息提示对话框

| <b><span style="color:black">构成元素</span></b> | <b><span style="color:black">说明</span></b>           |
| :----------------------------------------------- | :----------------------------------------------------- |
| <span class="add-symbols">➊</span>标题（可选）   | 可以是纯文字，也可以在文字前带有 icon 来明示状态。     |
| <span class="add-symbols">➋</span>正文（必有）   | 可包含文字描述、通知。                                 |
| <span class="add-symbols">➌</span>按钮（必有）   | 通知类弹窗一般为 1 个按钮（确认）。                    |
| <span class="add-symbols">➍</span>遮罩层（可选） | 遮罩层覆盖全页面，遮罩下方的页面内容不响应滚动和点击。 |

<img src="./img/duihuakuangtupian2.svg" title="" />

### 消息提示对话框

```vue preview
<template>
  <div class="demo">
    <kui-button @click="handleClick">消息提示</kui-button>
    <kui-dialog
      ref="kDialog"
      width="30%"
      :show-cancel-btn="false"
      title="消息提示标题"
      v-model="visible"
    >
      我是对话框内容
    </kui-dialog>
  </div>
</template>
<script>
export default {
  name: "Demo",
  data() {
    return {
      visible: false,
    };
  },
  methods: {
    handleClick() {
      this.visible = true;
    },
  },
};
</script>
<style scoped></style>
```
