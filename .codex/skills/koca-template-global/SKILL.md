---
name: koca-template-global
description: MUST be used for KOCA TEMPLATE Vue3 global methods and data access tasks. Covers useGlobal hook in components, direct imports in TypeScript files, and Options API compatibility. ALWAYS use useGlobal() in Composition API components, direct imports in TypeScript files, and this.$xxx in Options API components.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 获取全局方法和数据的最佳实践，包括在组件中使用 useGlobal hook、在 TypeScript 文件中直接导入，以及 Options API 兼容方式。

### 组件中获取全局方法或数据
- 如何在 Vue 3 Composition API 组件中使用 useGlobal 获取全局方法和数据？ → See [koca-global-access](references/koca-global-access.md)
- useGlobal hook 的实现原理是什么？它如何获取全局属性？ → See [koca-global-access](references/koca-global-access.md)
- 框架提供了哪些全局方法和数据？包括哪些 HTTP 客户端、消息提示、Store 等？ → See [koca-global-access](references/koca-global-access.md)

### TypeScript 文件中获取全局方法或数据
- 如何在非组件的 TypeScript 文件中获取全局 HTTP 客户端？如何导入 httpClient？ → See [koca-global-access](references/koca-global-access.md)
- 如何在 TypeScript 文件中获取 Store 实例？如何使用 useXXXStoreWithOut() 方法？ → See [koca-global-access](references/koca-global-access.md)
- 为什么在 TypeScript 文件中不能使用 useGlobal？useGlobal 的使用限制是什么？ → See [koca-global-access](references/koca-global-access.md)

### Options API 兼容
- 在 Options API 组件中如何获取全局方法和数据？是否仍可使用 this.$xxx 方式？ → See [koca-global-access](references/koca-global-access.md)
- Options API 和 Composition API 在获取全局方法时有什么区别？如何选择使用方式？ → See [koca-global-access](references/koca-global-access.md)
