---
name: koca-config-json
description: KOCA TEMPLATE 项目中生产环境动态配置文件（config/config.json）的使用方法和获取全局变量的方式。
---

## 编写指南

当执行 `pnpm serve/build` 构建项目之后，会根据 `config/config.json` 内容，会自动生成 `_app.config.js` 文件并插入 `index.html`。`_app.config.js` 用于项目在打包后，需要动态修改配置的需求，如接口地址。不用重新进行打包，可在打包后修改 `/dist/_app.config.js` 内的变量，刷新即可更新代码内的局部变量。

### 1. 配置文件位置

路径：`config/config.json`

### 2. 配置项说明

`config/config.json` 文件包含以下配置项：

```json
{
  "#spa-logo": "",
  "APP_LOGO": "",
  "APP_COLLAPSED_LOGO": "",
  "# spa-title": "",
  "APP_TITLE": "金证云原生平台",
  "# spa shortname": "",
  "APP_SHORT_NAME": "KOCA",
  "# Interface prefix": "",
  "API_URL_PREFIX": "",
  "# app custom config": "",
  "MODULE_API_PREFIX": {
    "AUTH_URL_PREFIX": "auth/",
    "PARAM_URL_PREFIX": "admin/",
    "USER_URL_PREFIX": "admin/",
    "FILE_URL_PREFIX": "admin/"
  },
  "APP_CONFIG": {
    "ENABLE_BASE_URL": true,
    "BASE_URL": "",
    "TIMEOUT": 5000,
    "ENABLE_API_ENCRYPT": false,
    "ROUTER_H5_HISTORY": false,
    "APP_SETTINGS": {
      "LOGIN_CHECK": true,
      "JWT_TOKEN_ENABLE": true,
      "CONTENT_MARK": true
    }
  }
}
```

**配置项说明：**
- `APP_LOGO`: 应用 Logo 地址
- `APP_COLLAPSED_LOGO`: 应用折叠状态下的 Logo 地址
- `APP_TITLE`: 应用标题
- `APP_SHORT_NAME`: 应用简称
- `API_URL_PREFIX`: 接口地址前缀
- `MODULE_API_PREFIX`: 模块化接口前缀配置
  - `AUTH_URL_PREFIX`: 认证模块接口前缀
  - `PARAM_URL_PREFIX`: 参数模块接口前缀
  - `USER_URL_PREFIX`: 用户模块接口前缀
  - `FILE_URL_PREFIX`: 文件模块接口前缀
- `APP_CONFIG`: 应用配置
  - `ENABLE_BASE_URL`: 是否启用基础 URL
  - `BASE_URL`: 基础 URL
  - `TIMEOUT`: 请求超时时间（毫秒）
  - `ENABLE_API_ENCRYPT`: 是否启用 API 加密
  - `ROUTER_H5_HISTORY`: 是否使用 H5 History 模式
  - `APP_SETTINGS`: 应用设置
    - `LOGIN_CHECK`: 是否启用登录检查
    - `JWT_TOKEN_ENABLE`: 是否启用 JWT Token
    - `CONTENT_MARK`: 是否启用内容水印

### 3. 作用

`_app.config.js` 用于项目在打包后，需要动态修改配置的需求，如接口地址。不用重新进行打包，可在打包后修改 `/dist/_app.config.js` 内的变量，刷新即可更新代码内的局部变量。

### 4. 如何获取全局变量

想要获取 `_app.config.js` 内的变量，可以使用 hooks 提供的函数来进行获取：

```ts
import { useGlobSetting } from '@szkingdom.koca/template/hooks'
const { title } = useGlobSetting()
```

### 5. useGlobSetting 返回的接口定义

```ts
export interface GlobConfig {
  // Site title
  title: string; // 站点名
  //  Service interface url prefix
  urlPrefix?: string;
  // Project abbreviation
  shortName: string;
  logo?: string;
  collapsedLogo?: string;
  customConfig?: Recordable;
  moduleUrlPrefix?: Recordable;
}
```

### 6. 使用示例

```ts
import { useGlobSetting } from '@szkingdom.koca/template/hooks';

const { title, logo, collapsedLogo, urlPrefix } = useGlobSetting();
```

### 7. 使用场景

- **动态配置接口地址**: 打包后可以修改接口地址，无需重新打包
- **动态修改站点标题**: 可以在不同环境中使用不同的标题
- **动态配置 Logo**: 可以在不同环境中使用不同的 Logo
- **模块化 URL 前缀**: 可以为不同模块配置不同的 URL 前缀

### 8. 注意事项

- 配置文件会在构建时自动生成 `_app.config.js` 文件
- 修改 `_app.config.js` 文件后刷新页面即可生效，无需重新打包
- 使用 `useGlobSetting` hook 可以获取配置中的所有变量
