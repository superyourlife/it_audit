---
name: koca-api-setting
description: KOCA TEMPLATE 项目中系统请求地址配置（apiSetting）的修改方法和配置项说明。
---

## 编写指南

KOCA TEMPLATE 框架内置了系统请求地址配置，默认配置项包括菜单查询、用户信息查询等接口地址。开发者可以通过自定义 `apiSetting` 来修改这些默认的请求地址。

### 1. 默认配置项

系统内置的请求地址配置（`FrameUrlList` 类型）包括：

```ts
{
  login: "login", // 登录接口
  findPassword: "findPassword", // 找回密码
  smsCodeUrl: "SMScode", // 发送短信接口
  emailCodeUrl: "emailCode", // 发送邮箱验证码
  loginByAuthCode: "phone/authcode", // 手机号+随机码登录
  loginByPhonePwd: "phone/password", // 手机号+密码登录
  randomCode: "randomCode", // 随机码接口
  logout: "logout", // 登出接口
  queryDict: "dict/item/query", // 字典查询接口
  queryMenu: "menu-exec/query", // 菜单查询接口
  queryFavorMenus: "favorite/query", // 收藏菜单查询接口
  setMenuFavor: "favorite/save", // 设置菜单收藏状态
  queryUserInfo: "userInfo", // SSO登录查询用户信息
  wechatLogin: "wechat/login", // 企业微信登录
  wechatApp: "wechat/app", // 企业微信app信息获取
  updateBacklogStatus: "api/update-backlog-status", // 更新消息状态
  backlogList: "api/backlog-list", // 消息列表
  queryHomePage: "homepage/query", // 查询首页接口
  setHomePage: "homepage/save", // 设置首页接口
  clearHomePage: "homepage/clear", // 取消设置首页接口
  waterMark: "watermark", // 获取水印文本
  downloadAvatar: "user/icon/download", // 头像下载
  queryTenantList: "tenant/user_tenant", // 查询租户列表接口
  queryProfiles: "front/profiles", // 获取系统的一些配置信息
  queryPanelConfig: "front/user/parameter", // 获取系统右侧项目配置
  updatePanelConfig: "front/user/parameter/maintain", // 更新系统右侧项目配置
}
```

### 2. 如何修改系统请求地址

假设需修改菜单请求地址为：`menu-exec/query/ext`

**版本 < 4.3.0：**
`@szkingdom.koca/template` 版本号小于 4.3.0 直接修改 `src/settings/apiSetting.ts` 文件对应配置项。

**版本 >= 4.3.0：**
`@szkingdom.koca/template` 版本号大于等于 4.3.0 时：

① 新建文件 `apiSetting.ts`，文件内写入要修改的地址项：

```ts
import type { FrameUrlList } from "@szkingdom.koca/template/types/config";

export default <FrameUrlList>{
  queryMenu: "menu-exec/query/ext", // 菜单查询接口
}
```

② 初始化函数 `bootstrap` 传入参数自定义修改 `apiSetting`：

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customApiSetting from "/@/settings/apiSetting";

let settings: AppSettings = {} as AppSettings;
async function start() {
  // ...

  settings = merge(settings, {
    apiSetting: customApiSetting,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
  // ...
}

start();
```

### 3. 不发送默认配置请求

如不希望发送 `queryProfiles` 请求，则将其值设为空字符串：

```ts
export default <FrameUrlList>{
  queryProfiles: "", // 获取系统的一些配置信息
}
```

### 4. 类型定义

```ts
import type { FrameUrlList } from "@szkingdom.koca/template/types/config";
```

### 5. 使用场景

- **自定义菜单接口**: 修改菜单查询接口地址
- **自定义用户信息接口**: 修改用户信息查询接口地址
- **禁用默认请求**: 将不需要的接口地址设置为空字符串
- **多环境配置**: 在不同环境中使用不同的接口地址

### 6. 注意事项

- 版本 >= 4.3.0 时，需要通过 `bootstrap` 函数传入自定义配置
- 使用 `merge` 函数合并配置，可以只覆盖需要修改的配置项
- 将接口地址设置为空字符串可以禁用该接口的默认请求
