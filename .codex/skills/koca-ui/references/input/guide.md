## 基础用法

可以输入任意文本内容，没有格式和内容要求。

```vue preview
<template>
  <kui-input v-model="input" placeholder="请输入" :clearable="false" />
</template>
<script>
export default {
  data() {
    return {
      input: "",
    };
  },
};
</script>
```

## 可清空

快捷清空已输入的内容。

```vue preview
<template>
  <kui-input v-model="input" placeholder="请输入" clearable />
</template>
<script>
export default {
  data() {
    return {
      input: "内容",
    };
  },
};
</script>
```

## 不同状态

正常、禁用、成功、警告、错误。

```vue preview
<template>
  <kui-form ref="form" :model="form">
    <kui-form-item prop="userNo">
      <kui-input placeholder="请输入" v-model="form.userNo"></kui-input>
    </kui-form-item>
    <br />
    <kui-form-item prop="userName" :rules="userNoRules">
      <kui-input
        :disabled="true"
        placeholder="请输入"
        v-model="form.userName"
      ></kui-input>
    </kui-form-item>
    <br />
    <kui-form-item prop="userStatus" :rules="userNoRules">
      <kui-input placeholder="请输入" v-model="form.userStatus"></kui-input>
    </kui-form-item>
    <br />
    <kui-form-item prop="userName1" :rules="userNoRules">
      <kui-input placeholder="请输入" v-model="form.userName1"></kui-input>
    </kui-form-item>
  </kui-form>
</template>
<script>
export default {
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
        userName1: "",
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
  methods: {
    clearValidate() {
      this.$refs.form.clearValidate();
    },
  },
};
</script>
```

## 密码输入

```vue preview
<template>
  <kui-input v-model="input" show-password />
</template>
<script>
export default {
  name: "demoBasic",
  data() {
    return {
      input: "",
    };
  },
};
</script>
```

## 搜索框

```vue preview
<template>
  <kui-input
    v-model="value"
    placeholder="请输入"
    :suffix-icon="value == '' ? 'el-icon-search' : 'el-icon-loading'"
    :clearable="false"
  />
</template>
<script>
export default {
  data() {
    return {
      value: "",
    };
  },
};
</script>
```

## 前置/后置图标

在输入框内添加前缀或后缀图标，纯展示作用，通常为了丰富输入框的含义而使用。

```vue preview
<template>
  <kui-input
    v-model="inputOne"
    placeholder="请输入"
    suffix-icon="kui-icon-user"
    :clearable="false"
  />
  <br />
  <br />
  <kui-input
    v-model="inputTwo"
    placeholder="请输入"
    prefix-icon="kui-icon-user"
  />
</template>
<script>
export default {
  data() {
    return {
      inputOne: "",
      inputTwo: "",
    };
  },
};
</script>
```

## 前置/后置标签

在输入框前后添加纯展示标签，通常为了增强辨识度而使用。

```vue preview
<template>
  <kui-input
    v-model="input1"
    :prepend="{ text: '+86' }"
    :width="200"
    placeholder="请输入手机号"
    maxlength="11"
    style="margin-right:20px"
  >
  </kui-input>
  <br />
  <br />
  <kui-number-plus
    v-model="input2"
    :append="{ text: '元' }"
    :width="200"
    placeholder="请输入金额"
    type="thousandth"
    style="margin-right:20px"
  >
  </kui-number-plus>
  <br />
  <br />
  <kui-input
    v-model="input3"
    :prepend="{ text: 'http://' }"
    :append="{ text: '.com' }"
    :width="400"
    placeholder="请输入网址"
    style="margin-right:20px"
  >
  </kui-input>
</template>
<script>
export default {
  data() {
    return {
      input1: "",
      input2: "",
      input3: "",
    };
  },
};
</script>
```

## 后置按钮

在输入框内添加后缀按钮（图标按钮、文字按钮），有交互动作。

```vue preview
<template>
  <kui-input
    v-model="input"
    placeholder="请输入"
    suffix-icon="el-icon-edit"
    :clearable="false"
  />
</template>
<script>
export default {
  data() {
    return {
      input: "",
    };
  },
};
</script>
```

## 入内容有长度限制

```vue preview
<template>
  <kui-input
    v-model="value"
    placeholder="请输入手机号"
    :maxlength="11"
    :chchar-unit="3"
    show-word-limit
  ></kui-input>
</template>
<script>
export default {
  data() {
    return {
      value: "",
    };
  },
};
</script>
```

## 组合框

多个输入框组合，或与其他控件（如下拉）相组合，用于一些固定组合或者固定格式输入的场景，如输入电话号码

```vue preview
<template>
  <div class="demo">
    <kui-input
      placeholder="请输入"
      v-model="input2"
      suffix-icon="el-icon-search"
      :width="500"
    >
      <template #prepend>
        <kui-select
          v-model="select2"
          :options="options2"
          :width="85"
        ></kui-select>
      </template>
    </kui-input>
    <br /><br />
    <kui-input
      v-model="input3"
      placeholder="请输入"
      :width="300"
      style="margin-right:20px"
    >
      <template #prepend>
        <kui-select
          v-model="select1"
          :options="options1"
          :width="85"
        ></kui-select>
      </template>
    </kui-input>
    <br />
    <br />
    <kui-input
      v-model="input1"
      placeholder="请输入"
      :width="300"
      style="margin-right:20px"
    >
      <template #append>
        <kui-select
          v-model="select3"
          :options="options3"
          :width="85"
        ></kui-select>
      </template>
    </kui-input>
    <br />
    <br />
    <kui-input
      v-model="input4"
      placeholder="请输入网址"
      :width="500"
      style="margin-right:20px"
      :prepend="{ text: 'http://' }"
    >
      <template #append>
        <kui-select
          v-model="select4"
          :options="options4"
          :width="85"
        ></kui-select>
      </template>
    </kui-input>
    <br />
    <br />
    <kui-input
      v-model="input5"
      placeholder="请输入网址"
      :width="500"
      style="margin-right:20px"
      :prepend="{ text: 'http://' }"
    >
      <template #prepend>
        <kui-select
          v-model="select5"
          :options="options5"
          :width="120"
        ></kui-select>
      </template>
      <template #append>
        <kui-select
          v-model="select6"
          :options="options6"
          :width="85"
        ></kui-select>
      </template>
    </kui-input>
  </div>
</template>
<script>
export default {
  name: "demoBasic",
  data() {
    return {
      input1: "",
      input2: "",
      input3: "",
      input4: "",
      input5: "",
      select1: "1",
      select2: "1",
      select3: "1",
      select4: "1",
      select5: "1",
      select6: "1",
      options1: [
        { value: "1", label: "广东" },
        { value: "2", label: "广西" },
        { value: "3", label: "北京" },
      ],
      options2: [
        { value: "1", label: "选择" },
        { value: "2", label: "hours" },
        { value: "3", label: "mins" },
      ],
      options3: [
        { value: "1", label: "小时" },
        { value: "2", label: "分钟" },
        { value: "3", label: "秒数" },
      ],
      options4: [
        { value: "1", label: ".com" },
        { value: "2", label: ".edg" },
        { value: "3", label: ".org" },
      ],
      options5: [
        { value: "1", label: "https://" },
        { value: "2", label: "http://" },
        { value: "3", label: "localhost:" },
      ],
      options6: [
        { value: "1", label: ".com" },
        { value: "2", label: ".edg" },
        { value: "3", label: ".org" },
      ],
    };
  },
};
</script>
```
