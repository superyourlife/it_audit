---
name: koca-template-hooks
description: MUST be used for KOCA TEMPLATE Vue3 hooks usage tasks. Covers component hooks, core hooks, event hooks, setting hooks, and web hooks. ALWAYS import hooks from '@szkingdom.koca/template/hooks'. Covers all hook types including component data access, lifecycle management, event handling, system configuration, and web utilities.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE Hooks 最佳实践、使用模式和常见场景。

### Component Hooks
- 如何获取页面尺寸信息？如何使用 usePageContext 获取页面高度、宽度、内容区域尺寸？ → See [koca-hooks-component](references/koca-hooks-component.md)
- 如何单独获取内容区域高度？useContentHeight 的使用场景是什么？ → See [koca-hooks-component](references/koca-hooks-component.md)

### Core Hooks
- 如何获取组件标签上的属性？useAttrs 的参数配置和使用方法是什么？ → See [koca-hooks-core](references/koca-hooks-core.md)
- 如何在组件挂载或激活时执行操作？onMountedOrActivated 的使用场景是什么？ → See [koca-hooks-core](references/koca-hooks-core.md)
- 如何动态管理列表项的 ref？useRefs 的使用方法和返回值是什么？ → See [koca-hooks-core](references/koca-hooks-core.md)
- 如何使用定时器？useTimeoutFn 相比原生 setTimeout 有什么优势？ → See [koca-hooks-core](references/koca-hooks-core.md)

### Event Hooks
- 如何监听窗口尺寸变化？createBreakpointListen 和 useBreakpoint 的区别是什么？ → See [koca-hooks-event](references/koca-hooks-event.md)
- 如何监听 DOM 事件？useEventListener 的参数配置和自动清理机制是什么？ → See [koca-hooks-event](references/koca-hooks-event.md)
- 如何实现页面平滑滚动？useScrollTo 的参数和返回值是什么？ → See [koca-hooks-event](references/koca-hooks-event.md)
- 如何监听窗口大小改变？useWindowSizeFn 的防抖机制和使用方法是什么？ → See [koca-hooks-event](references/koca-hooks-event.md)

### Setting Hooks
- 如何获取全局配置？useGlobSetting 返回哪些配置项？ → See [koca-hooks-setting](references/koca-hooks-setting.md)
- 如何获取菜单配置？useMenuSetting 提供了哪些菜单相关的方法和属性？ → See [koca-hooks-setting](references/koca-hooks-setting.md)
- 如何获取页面路径常量？usePagePath 返回哪些系统内置页面路径？ → See [koca-hooks-setting](references/koca-hooks-setting.md)
- 如何获取 API 前缀配置？useRootSetting 的使用方法是什么？ → See [koca-hooks-setting](references/koca-hooks-setting.md)

### Web Hooks
- 如何生成带前缀的 CSS 类名？useDesign 的使用方法和返回值是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何判断当前是否为全屏模式？useFullContent 的使用场景是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何实现国际化？useI18n 的使用方法和翻译函数是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何显示消息提示？useMessage 提供了哪些消息类型？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何进行路由跳转和页面刷新？useGo 和 useRedo 的使用方法是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何操作多页签？useTabs 提供了哪些页签操作方法？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何防御 XSS 攻击？useXss 的使用方法和安全机制是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
- 如何获取全局方法或数据？useGlobal 的使用场景和注意事项是什么？ → See [koca-hooks-web](references/koca-hooks-web.md)
