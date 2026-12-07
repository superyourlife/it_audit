---
name: koca-bootstrap-api-setting
description: KOCA TEMPLATE bootstrap 自定义请求地址配置
---

## 自定义请求地址配置

通过 bootstrap 函数传入 `apiSetting` 可以自定义系统内置的请求地址。

### 使用方法

假设需修改菜单请求地址为：`menu-exec/query/ext`

#### 步骤 1: 新建 apiSetting.ts 文件

新建文件 `src/settings/apiSetting.ts`，写入要修改的地址项：

```typescript
import type { FrameUrlList } from "@szkingdom.koca/template/types/config";

export default <FrameUrlList>{
  queryMenu: "menu-exec/query/ext", // 菜单查询接口
}
```

#### 步骤 2: 在 bootstrap 中传入配置

```typescript
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customApiSetting from "/@/settings/apiSetting";

let settings: AppSettings = {} as AppSettings;
async function start() {
  const app = createApp(App);

  settings = merge(settings, {
    apiSetting: customApiSetting,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

### 版本差异

- **版本 < 4.3.0**: 直接修改 `src/settings/apiSetting.ts` 文件对应配置项
- **版本 >= 4.3.0**: 需要通过 bootstrap 函数传入自定义配置

### 禁用默认请求

如不希望发送某个默认配置请求，则将其值设为空字符串：

```typescript
export default <FrameUrlList>{
  queryProfiles: "", // 获取系统的一些配置信息，设为空字符串则不发送请求
}
```

### 配置合并

使用 `merge` 函数可以只覆盖需要修改的接口地址，保留其他默认配置。
