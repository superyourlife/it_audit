---
name: koca-template-storage
description: MUST be used for KOCA TEMPLATE Vue3 data storage tasks. Covers IndexedDB for large structured data storage, cache key suffix configuration, and user data storage location settings. ALWAYS use Dexie.js for IndexedDB operations, configure storageSuffix for cache version control, and set permissionCacheType for multi-tab login state management.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 数据存储最佳实践、IndexedDB 使用、缓存 key 配置和用户数据存储位置设置方法。

### IndexedDB 数据存储
- 如何在客户端存储大量结构化数据？如何使用 Dexie.js 封装 IndexedDB？ → See [koca-indexdb](references/koca-indexdb.md)
- 如何在 Vue 组件中使用 IndexedDB？如何实现响应式数据绑定？ → See [koca-indexdb](references/koca-indexdb.md)
- IndexedDB 适用于哪些场景？如何创建数据库和表结构？ → See [koca-indexdb](references/koca-indexdb.md)

### 缓存 Key 配置
- 如何为前端缓存 key 添加项目标志后缀？如何配置 storageSuffix？ → See [koca-storage-config](references/koca-storage-config.md)
- 如何解决前端文件更新后的缓存问题？如何实现缓存版本控制？ → See [koca-storage-config](references/koca-storage-config.md)
- 在 iframe 嵌套项目中如何统一鉴权信息？如何实现缓存隔离？ → See [koca-storage-config](references/koca-storage-config.md)

### 用户数据存储位置
- 如何配置用户登录数据的存储位置？如何设置 permissionCacheType？ → See [koca-storage-cachetype](references/koca-storage-cachetype.md)
- 如何实现多标签页共享登录状态？如何控制新标签页的登录行为？ → See [koca-storage-cachetype](references/koca-storage-cachetype.md)
- SessionStorage 和 LocalStorage 有什么区别？如何选择合适的存储类型？ → See [koca-storage-cachetype](references/koca-storage-cachetype.md)
