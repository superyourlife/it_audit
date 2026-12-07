---
name: koca-login-config
description: KOCA TEMPLATE 项目中登录页的配置方法和组件重载方式。
---

## 编写指南

KOCA TEMPLATE 支持通过 `projectSetting` 配置登录页的显示选项，也支持通过 `layoutSlots` 重载登录页组件。

### 1. 登录页配置

在 `projectSetting` 中配置登录页的显示选项：

```ts
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  login: {
    logo: new URL("../assets/images/logo-light.png", import.meta.url).href,
    // 是否显示忘记密码
    showForgetPwd: true,
    // 是否显示手机号登录
    showPhoneLogin: true,
    // 是否显示企业微信登录
    showPassPortLogin: true,
  },
};

export default setting;
```

**配置项说明：**

- `logo`: 登录页 Logo 图片路径
- `showForgetPwd`: 是否显示忘记密码功能
- `showPhoneLogin`: 是否显示手机号登录选项
- `showPassPortLogin`: 是否显示企业微信登录选项

### 2. 重载登录页组件

通过 `layoutSlots` 可以完全自定义登录页组件：

```ts
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  layoutSlots: {
    login: () => import("/@/layouts/login.vue"),
  },
};

export default setting;
```

### 3. 自定义登录页组件示例

**自定义登录页组件：**

```vue
<template>
  <div class="custom-login">
    <div class="login-header">
      <img :src="logoUrl" alt="Logo" />
      <h1>{{ title }}</h1>
    </div>

    <div class="login-form">
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading"> 登录 </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive } from "vue";
  import { useRouter } from "vue-router";
  import { useUserStore } from "@szkingdom.koca/template/store";

  const router = useRouter();
  const userStore = useUserStore();

  const logoUrl = "/src/assets/images/logo.png";
  const title = "系统登录";
  const loading = ref(false);

  const loginForm = reactive({
    username: "",
    password: "",
  });

  const rules = {
    username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
    password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  };

  const loginFormRef = ref();

  const handleLogin = async () => {
    if (!loginFormRef.value) return;

    await loginFormRef.value.validate(async (valid: boolean) => {
      if (valid) {
        loading.value = true;
        try {
          await userStore.login({
            username: loginForm.username,
            password: loginForm.password,
          });
          router.push("/");
        } catch (error) {
          console.error("登录失败", error);
        } finally {
          loading.value = false;
        }
      }
    });
  };
</script>

<style scoped>
  .custom-login {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 100vh;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  .login-header {
    text-align: center;
    margin-bottom: 40px;
  }

  .login-header img {
    width: 120px;
    height: 120px;
  }

  .login-header h1 {
    color: white;
    margin-top: 20px;
  }

  .login-form {
    width: 400px;
    padding: 40px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
</style>
```

### 4. 配置方式对比

**使用 `login` 配置：**

- ✅ 简单快速，只需配置显示选项
- ✅ 适合只需要控制登录页显示功能的场景
- ❌ 无法自定义登录页的布局和样式
- ❌ 无法添加额外的功能

**使用 `layoutSlots.login` 重载：**

- ✅ 完全自定义登录页的外观和行为
- ✅ 可以添加额外的功能和交互
- ✅ 可以自定义登录逻辑
- ❌ 需要编写自定义组件代码

### 5. 使用场景

- **配置方式**：只需要控制登录页的显示选项（如显示/隐藏忘记密码、手机号登录等）时，使用 `login` 配置
- **组件重载**：需要完全自定义登录页的外观、布局或添加额外功能时，使用 `layoutSlots.login` 重载

### 6. 注意事项

- **Logo 路径**：Logo 路径可以使用相对路径或绝对路径
- **组件导入**：使用动态导入 `() => import("...")` 的方式导入自定义登录页组件
- **登录逻辑**：重载登录页组件时，需要自行实现登录逻辑，可以使用 `useUserStore` 的 `login` 方法
- **路由跳转**：登录成功后，需要手动跳转到首页或其他页面
