---
name: koca-bootstrap-project-setting
description: KOCA TEMPLATE bootstrap 自定义系统功能配置
---

## 自定义系统功能配置

通过 bootstrap 函数传入 `projectSetting` 可以自定义系统功能配置。

### 使用方法

```typescript
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customProjectSetting from "/@/settings/projectSetting";

let settings: AppSettings = {} as AppSettings;
async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    projectSetting: customProjectSetting,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

### 配置示例

`customProjectSetting` 可参考以下配置：

```typescript
import { HeaderToolEnum, LayoutEnum } from "@szkingdom.koca/template/enums";
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  // 主题色
  themeColor: "#4A83dc",
  // 自定义布局插槽
  layoutSlots: {
    topbar: {
      tools: [
        HeaderToolEnum.FULLSCREEN,
        HeaderToolEnum.LOCALE,
      ],
    },
    logo: () => import("/@/kace-layout/customLogo.vue"),
  },
  // 菜单配置
  menuSetting: {
    type: LayoutEnum.MIX_SIDEBAR_SUB,
  },
  // 是否显示 Logo
  // showLogo: false,
  // 是否启用自适应
  flexible: true,
};

export default setting;
```

### 版本差异

- **版本 < 4.3.0**: 直接修改 `src/settings/projectSetting.ts` 文件对应配置项
- **版本 >= 4.3.0**: 文件已内置，需要通过 bootstrap 函数传入自定义配置

### 注意事项

系统功能配置存于 `sessionStorage` 中。如果更改了项目配置，需要手动**清空** `sessionStorage` 缓存，刷新重新登录后方可生效。
