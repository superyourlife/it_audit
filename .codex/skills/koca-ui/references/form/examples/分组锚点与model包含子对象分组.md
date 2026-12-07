### 分组锚点& model 包含子对象分组

`model`： 支持一层子对，格式: `{..., aa: { bb: 1, ...}}`, aa 之下的子对象可以单独分为一组

```vue
<template>
  <kui-form
    ref="formRef"
    :model="form"
    :items="items"
    :col-num="1"
    :btns="btns"
    :field-arr="fieldArr"
    :form-height="300"
    show-anchor
    @anchor-click="anchorClick"
    @validate="handleValidate"
  ></kui-form>
</template>
<script lang="ts" setup>
import { reactive, ref } from "vue";
import { KuiMessage } from "@szkingdom.koca/ui";

const validatePass = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("不能为空"));
  } else {
    callback();
  }
};

const formRef = ref();

const form = reactive({
  userNo: "123",
  list: [
    { key: "key1", value: "value1" },
    { key: "key2", value: "value2" },
    { key: "key3", value: "value3" },
    { key: "key4", value: "value4" },
  ],
  userName: "",
  userStatus: "",
  userCode: "",
  userType: "",
  birthday: "",
  QQ: "123",
  fax: "",
  groups: {
    name1: "wuyanzu",
    age: "20221102",
    address: "深圳",
  },
  groups1: {
    name1: "",
    age: "",
    address: "",
  },
});

const items = [
  {
    label: "表格号",
    prop: "userNo",
    required: true,
  },
  {
    mold: "table-edit",
    label: "",
    prop: "list",
    required: true,
    itemWidth: "500",
    moldProps: {
      data: form.list, // table-edit的data是必填项，所以此处需要data
      items: [
        {
          prop: "key",
          label: "键",
        },
        {
          prop: "value",
          label: "值",
        },
      ],
    },
  },
  {
    mold: "select",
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
    rules: [{ validator: validatePass, trigger: "blur" }],
    required: true,
  },
  {
    mold: "radio-group",
    label: "人员类型",
    prop: "userType",
    options: [
      { value: "0", label: "个人" },
      { value: "1", label: "机构" },
    ],
    required: true,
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
  {
    label: "zz名字",
    prop: "groups.name1",
    required: true,
  },
  {
    label: "zz日期",
    prop: "groups.age",
    mold: "date",
  },
  {
    label: "zz地址",
    prop: "groups.address",
  },
  {
    label: "22名字",
    prop: "groups1.name1",
  },
  {
    label: "22日期",
    prop: "groups1.age",
    mold: "date",
    required: true,
  },
  {
    label: "22地址",
    prop: "groups1.address",
    required: true,
  },
];
const btns = [
  {
    text: "校验表单",
    type: "primary",
    click: valid,
  },
  {
    text: "清除校验",
    type: "primary",
    click: clearValidate,
  },
];
const fieldArr = [
  {
    title: "编辑表格",
    propArr: ["list"],
  },
  {
    title: "一组",
    groupKey: "groups",
    propArr: ["groups.name1", "groups.age", "groups.address"],
  },
  {
    title: "二组",
    groupKey: "groups1",
    propArr: ["groups1.name1", "groups1.age", "groups1.address"],
  },

  {
    title: "其他信息",
    propArr: ["userCode", "userType", "birthday"],
  },
  {
    title: "扩展信息",
    propArr: ["QQ", "fax"],
  },
];
function valid() {
  formRef.value.valid(
    (val) => {
      console.log(val);
      alert("校验通过！");
    },
    () => {
      alert("校验不通过！");
    },
  );
}
function clearValidate() {
  formRef.value.clearValidate();
}
function anchorClick(index: number) {
  console.log(index);
  KuiMessage.success("点击了锚点" + index);
}
function handleValidate(prop: string, flag: boolean, msg: string) {
  console.log(prop, flag, msg);
}
</script>
```
