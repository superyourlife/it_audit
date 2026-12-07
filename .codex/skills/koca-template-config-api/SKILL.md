---
name: koca-template-config-api
description: MUST be used for KOCA TEMPLATE Vue3 configuration and API tasks. Covers environment variables, production config, API settings, project settings, bootstrap initialization, hooks, and internationalization. ALWAYS use bootstrap function to customize configurations for version >= 4.3.0.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 配置项和 API 最佳实践、环境变量配置、系统功能配置、初始化函数和 Hooks 使用方法。

### 环境变量配置
- 如何配置环境变量？.env、.env.development、.env.production 的区别是什么？ → See [koca-env-config](references/koca-env-config.md)
- 如何访问环境变量？哪些变量会被嵌入到客户端包中？ → See [koca-env-config](references/koca-env-config.md)
- 如何配置开发环境的代理和 Mock？如何配置生产环境的压缩和兼容性？ → See [koca-env-config](references/koca-env-config.md)

### 生产环境动态配置
- 如何配置生产环境的动态配置？config/config.json 的作用是什么？ → See [koca-config-json](references/koca-config-json.md)
- 如何获取 _app.config.js 中的全局变量？useGlobSetting 返回什么？ → See [koca-config-json](references/koca-config-json.md)
- 打包后如何动态修改配置？如何在不重新打包的情况下修改接口地址？ → See [koca-config-json](references/koca-config-json.md)

### 系统请求地址配置
- 如何修改系统内置的请求地址？apiSetting 的配置方法是什么？ → See [koca-api-setting](references/koca-api-setting.md)
- 不同版本如何配置 apiSetting？版本 >= 4.3.0 如何自定义请求地址？ → See [koca-api-setting](references/koca-api-setting.md)
- 如何禁用默认的请求？如何将接口地址设置为空字符串？ → See [koca-api-setting](references/koca-api-setting.md)

### 系统功能配置
- projectSetting 包含哪些配置项？如何配置菜单、顶栏、多页签等？ → See [koca-project-setting](references/koca-project-setting.md)
- 如何配置用户头像下拉列表项？如何隐藏或重载默认列项？ → See [koca-project-setting](references/koca-project-setting.md)
- 如何通过 layoutSlots 重载框架组件？如何自定义顶栏、多页签、登录页等？ → See [koca-project-setting](references/koca-project-setting.md)
- 如何配置菜单路由渲染模式？BACK、FRONT、ALL 的区别是什么？ → See [koca-project-setting](references/koca-project-setting.md)
- 如何配置权限缓存类型？SESSION 和 LOCAL 的区别是什么？ → See [koca-project-setting](references/koca-project-setting.md)

### Bootstrap 初始化函数
- bootstrap 函数的作用是什么？如何使用 bootstrap 初始化框架？ → See [koca-bootstrap](references/koca-bootstrap.md)
- bootstrap 函数接收哪些参数？AppSettings 接口包含哪些配置项？ → See [koca-bootstrap](references/koca-bootstrap.md)
- 如何通过 bootstrap 函数自定义配置？如何合并多个配置项？ → See [koca-bootstrap](references/koca-bootstrap.md)

### 修改系统功能配置
- 如何通过 bootstrap 函数修改 projectSetting？不同版本的修改方法有什么区别？ → See [koca-project-setting-update](references/koca-project-setting-update.md)
- customProjectSetting 的配置示例是什么？如何配置主题色、layoutSlots、menuSetting？ → See [koca-project-setting-update](references/koca-project-setting-update.md)
- 修改配置后为什么需要清空 sessionStorage？如何清空缓存？ → See [koca-project-setting-update](references/koca-project-setting-update.md)

### 数据类型适配
- 如何通过 bootstrap 函数修改 requestFormatter？数据类型适配的作用是什么？ → See [koca-internal-config-update](references/koca-internal-config-update.md)
- 什么情况下需要使用 requestFormatter？如何适配不同后端系统的数据格式？ → See [koca-internal-config-update](references/koca-internal-config-update.md)

### 国际化
- 如何配置国际化？如何配置默认语言和语言列表？ → See [koca-i18n](references/koca-i18n.md)
- 如何使用 useI18n 获取翻译文本？如何切换语言？ → See [koca-i18n](references/koca-i18n.md)
- 如何新增语言支持？如何覆盖框架和组件库的语言物料？ → See [koca-i18n](references/koca-i18n.md)
- 如何从远程读取语言数据？如何修改 setupI18n 和 changeLocale 函数？ → See [koca-i18n](references/koca-i18n.md)

### Hooks 函数
- KOCA TEMPLATE 提供了哪些 Hooks？如何按功能分类使用？ → See [koca-hooks](references/koca-hooks.md)
- 如何使用 usePageContext 获取页面尺寸信息？如何使用 useAttrs 获取组件属性？ → See [koca-hooks](references/koca-hooks.md)
- 如何使用 useEventListener 监听事件？如何使用 useScrollTo 滚动页面？ → See [koca-hooks](references/koca-hooks.md)
- 如何使用 useGlobSetting 获取全局配置？如何使用 useMenuSetting 获取菜单配置？ → See [koca-hooks](references/koca-hooks.md)
- 如何使用 useTabs 操作多页签？如何使用 useGo、useRedo 进行路由操作？ → See [koca-hooks](references/koca-hooks.md)
- 如何使用 useXss 防御 XSS 攻击？如何使用 useGlobal 获取全局方法或数据？ → See [koca-hooks](references/koca-hooks.md)
