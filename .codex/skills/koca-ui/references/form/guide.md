## 基础表单

基础的表单样式，有输入框、下拉选择框、单选框、多选框、开关等组成；验证、提交规则。

```vue preview
<template>
  <kui-form class="demo-form-base" :model="form" label-width="100px">
    <kui-form-item label="姓名：" prop="name">
      <kui-input
        placeholder="请输入内容"
        v-model="form.name"
      ></kui-input> </kui-form-item
    ><br /><br />
    <kui-form-item label="手机号码：" prop="telNumber">
      <kui-input
        placeholder="请输入内容"
        v-model="form.telNumber"
      ></kui-input> </kui-form-item
    ><br /><br />
    <kui-form-item label="接收短信：" prop="delivery">
      <kui-switch v-model="form.delivery"></kui-switch> </kui-form-item
    ><br /><br />
    <kui-form-item label="性别：" prop="resource">
      <kui-radio-group
        v-model="form.resource"
        :options="[
          { value: '1', label: '男' },
          { value: '2', label: '女' },
        ]"
      ></kui-radio-group> </kui-form-item
    ><br /><br />
    <kui-form-item label="课程：" prop="type">
      <kui-checkbox-group
        v-model="form.type"
        :options="[
          { value: '0', label: '语文' },
          { value: '1', label: '数学' },
          { value: '2', label: '英语' },
        ]"
      >
      </kui-checkbox-group>
    </kui-form-item>
    <br /><br />
    <kui-form-item style="margin-left:80px">
      <kui-button type="primary" @click="onSubmit">提交</kui-button>
      <kui-button
        style="background:rgb(234,230,230);color:black;border-style:none;"
        @click="resetForm('form')"
        >重置</kui-button
      >
    </kui-form-item>
  </kui-form>
</template>
<script>
export default {
  data() {
    return {
      form: {
        name: "",
        telNumber: "",
        delivery: false,
        resource: "",
        type: [],
      },
    };
  },
  methods: {
    onSubmit() {
      console.log("submit!");
    },
    resetForm(formName) {
      // 需要在kui-form-item上加prop
      this.$refs[formName].resetFields();
    },
  },
};
</script>
<style></style>
```

## 标题对齐方式

根据具体业务需求，选择标题对齐方式，默认为右对齐（如右边、顶部对齐方式）。

```vue preview
<template>
  <div style="padding:20px">
    <div class="demo-tab-icon-btn1">
      <button
        @click="changeValueBace"
        :class="value ? 'btnOne isActiving' : 'btnOne unActived'"
      >
        标题右对齐
      </button>
      <button
        @click="changeValueCard"
        :class="value ? 'btnTwo unActived' : 'btnTwo isActiving'"
      >
        标题顶部对齐
      </button>
    </div>
    <br />
    <br />
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      labelWidth="120"
      itemWidth="700"
      :label-position="value ? 'right' : 'top'"
      :btns="btns"
      :field-arr="fieldArr"
    ></kui-form>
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
      value: true,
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
  methods: {
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
  },
};
</script>
<style>
.demo-tab-icon-btn1 {
  display: flex;
  justify-content: center;
  width: 203px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn1 .btnOne,
.demo-tab-icon-btn1 .btnTwo {
  border-style: none;
  margin: 1px auto;
  width: 100px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```

<!-- ## 表单分列

包含一列、两列。
:::up-down
```html
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

## 表单项联动

当在同一表单中，表单项有关联时，可以进行显示、禁用等操作。

```vue preview
<template>
  <kui-form class="demo-form-base" :model="form" label-width="100px">
    <kui-form-item label="Type：" prop="resource">
      <kui-radio-group
        v-model="form.resource"
        :options="[
          { value: '1', label: 'A' },
          { value: '2', label: 'B' },
        ]"
      ></kui-radio-group>
    </kui-form-item>
    <br /><br />
    <kui-form-item label="Select A：" prop="name">
      <kui-input
        placeholder="Please enter name A"
        v-model="form.name"
      ></kui-input> </kui-form-item
    ><br /><br />
    <kui-form-item label="Remark：" prop="telNumber">
      <kui-textarea
        v-model="value"
        placeholder="A remark"
        width="200px"
        rows="2"
        resize="horizontal"
      >
      </kui-textarea>
    </kui-form-item>
    <br /><br />
    <kui-form-item label="Type：" prop="resourceA">
      <kui-radio-group
        v-model="form.resourceA"
        :options="[
          { value: '1', label: 'A' },
          { value: '2', label: 'B' },
        ]"
      ></kui-radio-group>
    </kui-form-item>
    <br /><br />
    <kui-form-item label="Select A：" prop="name">
      <kui-input
        placeholder="Please enter name A"
        v-model="form.name"
      ></kui-input> </kui-form-item
    ><br /><br />
    <kui-form-item label="Remark：" prop="telNumber">
      <kui-textarea
        v-model="value"
        placeholder="A remark"
        width="200px"
        rows="2"
        resize="horizontal"
      >
      </kui-textarea>
    </kui-form-item>
  </kui-form>
</template>
<script>
export default {
  data() {
    return {
      form: {
        name: "",
        telNumber: "",
        delivery: false,
        resource: "",
        type: [],
      },
    };
  },
  methods: {
    onSubmit() {
      console.log("submit!");
    },
    resetForm(formName) {
      // 需要在kui-form-item上加prop
      this.$refs[formName].resetFields();
    },
  },
};
</script>
<style></style>
```

## 表单分组

表单项较多时，可将同纬度、有关联性、操作方式相同的表单项分成一组展示，同时提升视觉效果。

```vue preview
<template>
  <div>
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      labelWidth="120"
      itemWidth="700"
      :btns="btns"
      :field-arr="fieldArr"
    ></kui-form>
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
      form: {
        userNo: "",
        userName: "",
        userStatus: "",
        userCode: "",
        userType: "",
        birthday: "",
        QQ: "",
        fax: "",
      },
      items: [
        {
          label: "人员代码",
          prop: "userNo",
          // 自定义效验
          rules: [{ validator: validatePass, trigger: "blur" }],
          required: true,
        },
        {
          label: "姓名",
          prop: "userName",
          rules: { valid: "ch[1,8]" },
          required: true,
        },
        {
          mold: "radio",
          label: "人员状态",
          prop: "userStatus",
          options: [
            { value: "0", label: "正常" },
            { value: "1", label: "注销" },
          ],
          required: true,
        },
        {
          label: "人员代码",
          prop: "userCode",
          required: true,
        },
        {
          mold: "select",
          label: "人员类型",
          prop: "userType",
          options: [
            { value: "0", label: "个人" },
            { value: "1", label: "机构" },
          ],
        },
        {
          mold: "date",
          label: "出生日期",
          prop: "birthday",
        },
        {
          label: "QQ号",
          prop: "QQ",
        },
        {
          label: "传真",
          prop: "fax",
        },
      ],
      // btns: [
      //   {
      //     text: "校验表单",
      //     click: this.valid,
      //   },
      //   {
      //     text: "清除校验",
      //     click: this.clearValidate,
      //   },
      // ],
      fieldArr: [
        // {
        //   title: "自定义效验规则",
        //   propArr: ["userNo", "userName", "userStatus"],
        // },
        {
          title: "其他信息",
          propArr: ["userCode", "userType", "birthday"],
        },
        {
          title: "扩展信息",
          propArr: ["QQ", "fax"],
        },
      ],
    };
  },
  mounted() {
    this.$refs.form.disabledFields(["userName"]);
  },
  methods: {
    valid() {
      this.$refs.form.valid(
        () => {
          alert("校验通过！");
        },
        () => {
          alert("校验不通过！");
        },
      );
    },
    clearValidate() {
      this.$refs.form.clearValidate();
    },
  },
};
</script>
```

## 表单项校验

对有限制性的表单项进行及时校验（如只能输入数字、字母等）。

```vue preview
<template>
  <kui-form ref="form" :model="form">
    <kui-field title="自定义校验规则">
      <kui-form-item label="人员代码" prop="userNo" :rules="userNoRules">
        <kui-input v-model="form.userNo"></kui-input>
      </kui-form-item>
      <kui-form-item
        label="姓名"
        prop="userName"
        :rules="userNameRules"
        :required="true"
      >
        <kui-input v-model="form.userName"></kui-input> </kui-form-item
      ><br /><br />
      <kui-form-item label="人员状态" prop="userStatus" :required="true">
        <kui-radio-group
          v-model="form.userStatus"
          :options="userStatusOpts"
        ></kui-radio-group>
      </kui-form-item>
    </kui-field>
  </kui-form>
</template>
<script>
export default {
  name: "FormComponents",
  data() {
    var validatePass = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("不能为空"));
      } else {
        callback();
      }
    };
    return {
      form: {
        userNo: "",
        userName: "",
        userStatus: "",
      },
      userStatusOpts: [
        { value: "0", label: "正常" },
        { value: "1", label: "注销" },
      ],
      userTypeOpts: [
        { value: "0", label: "个人" },
        { value: "1", label: "机构" },
      ],
      userNoRules: [
        {
          validator: validatePass,
          trigger: "blur",
        },
        {
          required: true,
        },
      ],
      userNameRules: [{ valid: "ch[1,8]" }],
    };
  },
};
</script>
```

## 提交校验

提交整个表单时，对所有的表单进行校验、反馈。

```vue preview
<template>
  <kui-form ref="form" :model="form">
    <kui-field title="自定义校验规则">
      <kui-form-item label="人员代码" prop="userNo" :rules="userNoRules">
        <kui-input v-model="form.userNo"></kui-input>
      </kui-form-item>
      <kui-form-item
        label="姓名"
        prop="userName"
        :rules="userNameRules"
        :required="true"
      >
        <kui-input v-model="form.userName"></kui-input> </kui-form-item
      ><br /><br />
      <kui-form-item label="人员状态" prop="userStatus" :required="true">
        <kui-radio-group
          v-model="form.userStatus"
          :options="userStatusOpts"
        ></kui-radio-group>
      </kui-form-item>
    </kui-field>
    <kui-field title="其他信息">
      <kui-form-item label="人员代码" prop="userCode" :required="true">
        <kui-input v-model="form.userCode"></kui-input>
      </kui-form-item>
      <kui-form-item label="人员类型" prop="userType">
        <kui-select
          v-model="form.userType"
          :options="userTypeOpts"
        ></kui-select> </kui-form-item
      ><br /><br />
      <kui-form-item label="出生日期" prop="birthday">
        <kui-date v-model="form.birthday"></kui-date>
      </kui-form-item>
    </kui-field>
    <kui-field title="扩展信息" prop="QQ">
      <kui-form-item label="QQ">
        <kui-input v-model="form.QQ"></kui-input>
      </kui-form-item>
      <kui-form-item label="传真" prop="fax">
        <kui-input v-model="form.fax"></kui-input>
      </kui-form-item>
    </kui-field>
    <template class="form-btns btns-center">
      <kui-button @click="valid">校验表单</kui-button>
      <kui-button @click="clearValidate">清除校验</kui-button>
    </template>
  </kui-form>
</template>
<script>
export default {
  name: "FormComponents",
  data() {
    var validatePass = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("不能为空"));
      } else {
        callback();
      }
    };
    return {
      form: {
        userNo: "",
        userName: "",
        userStatus: "",
        userCode: "",
        userType: "",
        birthday: "",
        QQ: "",
        fax: "",
      },
      userStatusOpts: [
        { value: "0", label: "正常" },
        { value: "1", label: "注销" },
      ],
      userTypeOpts: [
        { value: "0", label: "个人" },
        { value: "1", label: "机构" },
      ],
      userNoRules: [
        {
          validator: validatePass,
          trigger: "blur",
        },
        {
          required: true,
        },
      ],
      userNameRules: [{ valid: "ch[1,8]" }],
    };
  },
  methods: {
    valid() {
      this.$refs.form.valid(
        () => {
          alert("校验通过！");
        },
        () => {
          alert("校验不通过！");
        },
      );
    },
    clearValidate() {
      this.$refs.form.clearValidate();
    },
  },
};
</script>
```

## 对齐方式

根据新增或修改排版，选择标题对齐方式，默认为右对齐（如右边、左边对齐方式）。

```vue preview
<template>
  <div style="padding:20px">
    <div class="demo-tab-icon-btn1">
      <button
        @click="changeValueBace"
        :class="value ? 'btnOne isActiving' : 'btnOne unActived'"
      >
        标题右对齐
      </button>
      <button
        @click="changeValueCard"
        :class="value ? 'btnTwo unActived' : 'btnTwo isActiving'"
      >
        标题左对齐
      </button>
    </div>
    <br />
    <br />
    <kui-form
      ref="form"
      :model="form"
      :items="items"
      class="form-layout"
      :col-num="2"
      :label-position="value ? 'right' : 'left'"
      :side-offset="1"
      :col-offset="2"
    ></kui-form>
  </div>
</template>
<script>
export default {
  name: "FormLayout",
  data() {
    return {
      value: true,
      form: {
        userNo: "",
        userName: "",
        userStatus: "",
        userCode: "",
        userType: "",
        birthday: "",
        nationality: "",
        citizenship: "",
        nativePlace: "",
        zipCode: "",
        sex: "",
        remark: "",
      },
      items: [
        {
          prop: "userCode",
          label: "人员代码",
        },
        {
          mold: "select",
          prop: "userType",
          label: "人员类型",
          clearable: true,
        },
        {
          mold: "date",
          prop: "birthday",
          label: "出生日期",
        },
        {
          mold: "select",
          prop: "sex",
          label: "性别",
          clearable: true,
        },
        {
          mold: "select",
          prop: "nationality",
          label: "民族",
          clearable: true,
          remote: true,
          remoteMethod: this.remoteMethod,
        },
        {
          mold: "select",
          prop: "citizenship",
          label: "国籍",
          clearable: true,
        },
        {
          mold: "select",
          prop: "education",
          label: "学历",
          clearable: true,
        },
        {
          prop: "nativePlace",
          label: "籍贯",
        },
        {
          prop: "zipCode",
          label: "邮编",
        },
        {
          mold: "textarea",
          prop: "remark",
          label: "备注信息",
          maxlength: 64,
          showWordLimit: true,
          colspan: 2,
        },
      ],
      btns: [
        {
          text: "校验表单",
          click: this.valid,
        },
        {
          text: "清除校验",
          click: this.clearValidate,
        },
      ],
    };
  },
  methods: {
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
    valid() {
      this.$refs.form.valid(
        () => {
          alert("校验通过！");
        },
        () => {
          alert("校验不通过！");
        },
      );
    },
    clearValidate() {
      this.$refs.form.clearValidate();
    },
    remoteMethod(query) {
      setTimeout(() => {
        this.ropts = [
          {
            value: "1",
            label: "正常-远程",
          },
          {
            value: "2",
            label: "冻结-远程",
          },
          {
            value: "3",
            label: "禁用选项-远程",
            disabled: true,
          },
          {
            value: "4",
            label: "注销-远程",
          },
          {
            value: "5",
            label: "其他-远程",
          },
        ];
      }, 1000);
    },
  },
};
</script>
<style>
.demo-tab-icon-btn1 {
  display: flex;
  justify-content: center;
  width: 203px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn1 .btnOne,
.demo-tab-icon-btn1 .btnTwo {
  border-style: none;
  margin: 1px auto;
  width: 100px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```
