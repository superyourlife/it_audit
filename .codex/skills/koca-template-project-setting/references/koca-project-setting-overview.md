---
name: koca-project-setting-overview
description: KOCA TEMPLATE 系统功能配置（projectSetting）概述和基本配置方法
---

## 系统功能配置概述

系统功能配置用于配置项目内展示的内容、布局、文本等效果，存于 `sessionStorage` 中。如果更改了项目配置，需要手动**清空** `sessionStorage` 缓存，刷新重新登录后方可生效。

### 如何修改系统功能配置

**版本 < 4.3.0：**
`@szkingdom.koca/template` 版本号小于 4.3.0 修改 `src/settings/projectSetting.ts` 文件对应配置项。

**版本 >= 4.3.0：**
`@szkingdom.koca/template` 版本号大于等于 4.3.0 文件已内置，自定义修改需通过 `bootstrap` 函数传入参数。

### 通过 bootstrap 修改配置

```typescript
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customProjectSetting from "/@/settings/projectSetting";

let settings: AppSettings = {} as AppSettings;
async function start() {
  // ...
  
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

### 注意事项

- 修改了项目配置后，需要手动清空 `sessionStorage` 缓存，刷新重新登录后方可生效
- 版本 >= 4.3.0 时，必须通过 `bootstrap` 函数传入配置，不能直接修改内置文件
- 使用 `merge` 函数可以合并配置，只覆盖需要修改的配置项
