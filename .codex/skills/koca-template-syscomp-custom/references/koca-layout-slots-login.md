---
name: koca-layout-slots-login
description: KOCA TEMPLATE 项目中登录页组件自定义配置方法，包括整体重载和登录页选项配置。
---

## 编写指南

KOCA TEMPLATE 支持通过 `layoutSlots.login` 配置自定义登录页组件，也可以通过 `login` 配置项控制登录页的显示选项。

### 1. 重载登录页组件

**重载整个登录页：**
```ts
layoutSlots: {
  login: () => import("/@/layouts/custom-login.vue")
}
```

### 2. 登录页选项配置

**login 配置项类型：**
```ts
login: {
  logo: string;              // Logo 图片路径
  showForgetPwd: boolean;     // 是否显示忘记密码
  showPhoneLogin: boolean;    // 是否显示手机号登录
  showPassPortLogin: boolean; // 是否显示企业微信登录
}
```

**配置示例：**
```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  // 是否显示忘记密码
  showForgetPwd: true,
  // 是否显示手机号登录
  showPhoneLogin: true,
  // 是否显示企业微信登录
  showPassPortLogin: true,
}
```

**隐藏忘记密码功能：**
```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  showForgetPwd: false,      // 隐藏忘记密码
  showPhoneLogin: true,
  showPassPortLogin: true,
}
```

**隐藏手机号登录：**
```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  showForgetPwd: true,
  showPhoneLogin: false,     // 隐藏手机号登录
  showPassPortLogin: true,
}
```

**隐藏企业微信登录：**
```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  showForgetPwd: true,
  showPhoneLogin: true,
  showPassPortLogin: false,  // 隐藏企业微信登录
}
```

### 3. 组合使用

**同时重载组件和配置选项：**
```ts
layoutSlots: {
  login: () => import("/@/layouts/custom-login.vue")
},
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  showForgetPwd: true,
  showPhoneLogin: true,
  showPassPortLogin: true,
}
```

**注意**: 如果重载了登录页组件，`login` 配置项中的选项可能需要在自定义组件中自行实现。

### 4. Logo 路径配置

**使用 URL 对象：**
```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
}
```

**使用字符串路径：**
```ts
login: {
  logo: '/src/assets/images/logo-light.png',
}
```

### 5. 使用场景

- **完全自定义**: 需要完全自定义登录页外观和行为时，使用 `layoutSlots.login` 重载组件
- **选项控制**: 只需要控制登录页的显示选项时，使用 `login` 配置项
- **Logo 替换**: 需要替换登录页 Logo 时，使用 `login.logo` 配置

### 6. 注意事项

- **组件导入**: 使用动态导入 `() => import("...")` 的方式导入自定义组件
- **配置优先级**: 如果同时配置了 `layoutSlots.login` 和 `login`，自定义组件需要自行处理 `login` 配置项
- **Logo 路径**: Logo 路径可以使用 `new URL()` 或字符串路径，推荐使用 `new URL()` 以确保路径正确
