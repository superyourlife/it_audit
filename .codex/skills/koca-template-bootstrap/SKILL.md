---
name: koca-template-bootstrap
description: MUST be used for KOCA TEMPLATE Vue3 bootstrap initialization tasks. Covers bootstrap function usage, AppSettings configuration, projectSetting customization, apiSetting customization, requestFormatter customization, and internationalization setup. ALWAYS use bootstrap function to initialize the framework and customize configurations for version >= 4.3.0.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE bootstrap 初始化函数最佳实践、配置方法和使用模式。

### Bootstrap 函数基础
- bootstrap 函数的作用是什么？如何使用 bootstrap 初始化框架？ → See [koca-bootstrap-basic](references/koca-bootstrap-basic.md)
- bootstrap 函数接收哪些参数？messages、app、menus、settings 的作用是什么？ → See [koca-bootstrap-basic](references/koca-bootstrap-basic.md)
- bootstrap 函数的回调函数何时执行？如何在回调中配置国际化、组件库和挂载应用？ → See [koca-bootstrap-basic](references/koca-bootstrap-basic.md)

### AppSettings 配置
- AppSettings 接口包含哪些配置项？projectSetting、apiSetting、componentSetting、requestFormatter 的作用是什么？ → See [koca-bootstrap-settings](references/koca-bootstrap-settings.md)
- 如何通过 bootstrap 函数传入 settings 参数？如何合并多个配置项？ → See [koca-bootstrap-settings](references/koca-bootstrap-settings.md)
- settings 参数从哪个版本开始支持？如何在不同版本中使用？ → See [koca-bootstrap-settings](references/koca-bootstrap-settings.md)

### 自定义系统功能配置
- 如何通过 bootstrap 函数修改 projectSetting？不同版本的修改方法有什么区别？ → See [koca-bootstrap-project-setting](references/koca-bootstrap-project-setting.md)
- customProjectSetting 的配置示例是什么？如何配置主题色、layoutSlots、menuSetting？ → See [koca-bootstrap-project-setting](references/koca-bootstrap-project-setting.md)
- 修改配置后为什么需要清空 sessionStorage？如何清空缓存？ → See [koca-bootstrap-project-setting](references/koca-bootstrap-project-setting.md)

### 自定义请求地址配置
- 如何通过 bootstrap 函数修改 apiSetting？不同版本的修改方法有什么区别？ → See [koca-bootstrap-api-setting](references/koca-bootstrap-api-setting.md)
- 如何新建 apiSetting.ts 文件并传入 bootstrap？如何合并默认配置和自定义配置？ → See [koca-bootstrap-api-setting](references/koca-bootstrap-api-setting.md)
- 如何禁用默认的请求？如何将接口地址设置为空字符串？ → See [koca-bootstrap-api-setting](references/koca-bootstrap-api-setting.md)

### 数据类型适配
- 如何通过 bootstrap 函数修改 requestFormatter？数据类型适配的作用是什么？ → See [koca-bootstrap-request-formatter](references/koca-bootstrap-request-formatter.md)
- 什么情况下需要使用 requestFormatter？如何适配不同后端系统的数据格式？ → See [koca-bootstrap-request-formatter](references/koca-bootstrap-request-formatter.md)

### 适配器配置
- 如何通过 bootstrap 函数传入 requestAdaptorOptions？适配器的作用是什么？ → See [koca-bootstrap-adaptor](references/koca-bootstrap-adaptor.md)
- 版本 >= 4.7.0 如何配置适配器？如何自定义数据通讯格式？ → See [koca-bootstrap-adaptor](references/koca-bootstrap-adaptor.md)

### 国际化配置
- 如何在 bootstrap 回调中配置国际化？setupI18n 函数的使用方法是什么？ → See [koca-bootstrap-i18n](references/koca-bootstrap-i18n.md)
- 如何配置 KOCA UI 组件库的语言？如何将 locale 传递给组件库？ → See [koca-bootstrap-i18n](references/koca-bootstrap-i18n.md)
