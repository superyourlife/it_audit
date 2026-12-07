---
name: koca-project-setting-update
description: KOCA TEMPLATE 项目中如何通过 bootstrap 函数修改系统功能配置（projectSetting）的方法。
---

## 编写指南

在 KOCA TEMPLATE 版本 >= 4.3.0 时，系统功能配置文件已内置，需要通过 `bootstrap` 函数传入参数自定义修改 `projectSetting`。

### 1. 修改方法

初始化函数 `bootstrap` 传入参数自定义修改 `projectSetting`：

```ts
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
  // ...
}

start();
```

### 2. customProjectSetting 示例

`customProjectSetting` 可参考以下示例：

```ts
import { HeaderToolEnum, LayoutEnum } from "@szkingdom.koca/template/enums";
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

// ! You need to clear the browser cache after the change
const setting: ProjectConfig = {
  // color
  themeColor: "#4A83dc",
  layoutSlots: {
    topbar: {
      tools: [
        HeaderToolEnum.FULLSCREEN,
        HeaderToolEnum.LOCALE,
      ],
    },
    logo: () => import("/@/kace-layout/customLogo.vue"),
  },
  // Menu configuration
  menuSetting: {
    type: LayoutEnum.MIX_SIDEBAR_SUB,
  },
  // showLogo: false,
  flexible: true,
};

export default setting;
```

### 3. 版本差异

**版本 < 4.3.0：**
`@szkingdom.koca/template` 版本号小于 4.3.0 直接修改 `src/settings/projectSetting.ts` 文件对应配置项。

**版本 >= 4.3.0：**
文件已内置，需要通过 `bootstrap` 函数传入参数自定义修改。

### 4. 配置项说明

`projectSetting` 可以配置的内容包括：

- `themeColor`: 系统主题色
- `layoutSlots`: 组件重载配置
- `menuSetting`: 菜单相关配置
- `headerSetting`: 顶栏相关配置
- `multiTabsSetting`: 多页签相关配置
- 等其他系统功能配置项

### 5. 使用场景

- **自定义主题色**: 修改 `themeColor` 配置系统主题色
- **重载框架组件**: 通过 `layoutSlots` 重载登录页、顶栏等组件
- **自定义菜单**: 通过 `menuSetting` 配置菜单的显示、折叠等行为
- **自定义顶栏**: 通过 `headerSetting` 配置顶栏的显示、主题等

### 6. 注意事项

- 修改了项目配置后，需要手动清空 `sessionStorage` 缓存，刷新重新登录后方可生效
- 使用 `merge` 函数可以合并配置，只覆盖需要修改的配置项
- 版本 >= 4.3.0 时，必须通过 `bootstrap` 函数传入配置，不能直接修改内置文件
