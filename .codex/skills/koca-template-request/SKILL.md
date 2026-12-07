---
name: koca-template-request
description: MUST be used for KOCA TEMPLATE Vue3 data request tasks. Covers $http, httpClient, and global configurations. ALWAYS follow the interface definitions in IKocaOptions for custom behaviors.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE request best practices, common configurations, and customization patterns.

### 基础请求
- 如何在 Vue 组件中发送数据请求？ → See [koca-http-request](references/koca-http-request.md)
- 如何在普通的 JS/TS 文件中使用 httpClient？ → See [koca-http-request](references/koca-http-request.md)
- KOCA 支持哪些 HTTP 请求方法？ → See [koca-http-request](references/koca-http-request.md)

### 请求配置与选项
- 如何配置请求的 Loading 提示样式？ → See [koca-http-options](references/koca-http-options.md)
- 如何设置接口请求的超时时间？ → See [koca-http-options](references/koca-http-options.md)
- 如何在请求成功后显示提示消息？ → See [koca-http-options](references/koca-http-options.md)
- 如何使用 $http 进行文件下载？ → See [koca-http-options](references/koca-http-options.md)

### 全局配置与 API 管理
- 如何在 config.json 中配置全局请求前缀和超时？ → See [koca-http-config](references/koca-http-config.md)
- 如何修改系统内置接口（如菜单查询）的请求地址？ → See [koca-http-config](references/koca-http-config.md)
- 如何在项目启动时通过 bootstrap 注入自定义 API 配置？ → See [koca-http-config](references/koca-http-config.md)

### 深度定制
- 如何使用请求适配器 (Adaptor) 自定义通讯行为？ → See [koca-http-adaptor](references/koca-http-adaptor.md)
- 在什么情况下需要使用 requestAdaptorOptions？ → See [koca-http-adaptor](references/koca-http-adaptor.md)
