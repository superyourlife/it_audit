---
name: koca-project-setting-header
description: KOCA TEMPLATE 框架顶栏相关配置（headerSetting）
---

## 框架顶栏相关配置

通过 `headerSetting` 配置顶栏的显示、主题、功能开关等。

### 配置项

```typescript
headerSetting: {
  // 顶栏背景色，主题会根据背景色计算为LIGHT, 还是DARK
  bgColor: '#fff',
  // Fixed at the top
  fixed: true,
  // Whether to show top
  show: true,
  // 自定义白天和夜晚主题模式
  theme: ThemeEnum.LIGHT,
  // Whether to enable the lock screen function
  useLockPage: true,
  // Whether to show the full screen button
  showFullScreen: true,
  // Whether to show the notification button
  showNotice: true,
  // Whether to display the menu search
  showSearch: true,
  // topbar customSpace placement
  customSpacePlacement: "right",
  // Whether to show the custom tools
  showCustomTools: false,
  showCustomIdentifyText: false,
  // 中英文切换下拉显示项
  localeOptions: [LOCALE.ZH_CN, LOCALE.EN_US],
},
```

### 登录页相关配置

```typescript
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  // 是否显示忘记密码
  showForgetPwd: true,
  // 是否显示手机号登陆
  showPhoneLogin: true,
  // 是否显示企业微信登陆
  showPassPortLogin: true,
},
```

### 关于视图相关配置

系统提供自定义"关于"组件，在已有"关于"的视图上替换组件的图片：

```typescript
aboutUsSettings: {
  img: new URL('../assets/svg/about-us.svg', import.meta.url).href,
},
```

关闭关于功能：

```typescript
import { HeaderToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH,
      HeaderToolEnum.FULLSCREEN,
      HeaderToolEnum.LOCALE,
      // 移除 HeaderToolEnum.ABOUT 即可关闭关于功能
    ],
  },
}
```

### 使用场景

- **配置顶栏主题**: 通过 `theme` 配置顶栏主题（浅色、深色）
- **控制功能开关**: 通过 `showFullScreen`、`showNotice`、`showSearch` 等控制功能按钮显示
- **自定义登录页**: 通过 `login` 配置登录页的 Logo 和功能开关
- **配置国际化**: 通过 `localeOptions` 配置支持的语言列表
