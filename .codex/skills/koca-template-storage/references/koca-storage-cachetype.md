---
name: koca-storage-cachetype
description: KOCA TEMPLATE 项目中配置用户数据存储位置（LocalStorage 或 SessionStorage）的方法。
---

## 编写指南

KOCA TEMPLATE 支持通过 `permissionCacheType` 配置项控制用户登录数据保存在 `LocalStorage` 或 `SessionStorage` 中，用于控制多标签页的登录状态共享。

### 1. 配置 permissionCacheType

**配置文件路径：** `${projectRoot}/src/settings/projectSettings`

```ts
/**
 * @type {enum} SESSION | LOCAL
 * @description Cache type
 * SESSION SessionStorage
 * LOCAL LocalStorage
 */
permissionCacheType: CacheTypeEnum.SESSION,
```

### 2. 配置选项说明

**选项类型：**
- `CacheTypeEnum.SESSION`：使用 SessionStorage 存储
- `CacheTypeEnum.LOCAL`：使用 LocalStorage 存储

**引入枚举：**

```ts
import { CacheTypeEnum } from '@szkingdom.koca/template/types';
```

### 3. 使用场景

**场景一：多标签页共享登录状态**

当用户登录系统后，新开浏览器页签希望继续保持登录状态，可设置 `permissionCacheType` 为 `CacheTypeEnum.LOCAL`，数据保存在 LocalStorage 中。

**场景二：单标签页登录**

新开页签希望重新登录，则设置 `permissionCacheType` 为 `CacheTypeEnum.SESSION`，数据保存在 SessionStorage 中。

### 4. 存储位置对比

**SessionStorage：**
- 数据仅在当前标签页有效
- 关闭标签页后数据自动清除
- 适合单标签页登录场景

**LocalStorage：**
- 数据在所有标签页共享
- 关闭浏览器后数据仍然保留
- 适合多标签页共享登录状态场景

### 5. 影响范围

`permissionCacheType` 配置会影响以下数据的存储位置：
- 用户登录信息
- JWT token（如果启用）
- 权限信息
- 其他用户相关的缓存数据

### 6. 注意事项

- **重载配置**：修改 `permissionCacheType` 后需要重载 `projectSetting` 配置
- **数据迁移**：切换存储类型时，旧数据不会自动迁移，需要用户重新登录
- **安全性**：SessionStorage 相对更安全，关闭标签页后自动清除敏感信息
- **兼容性**：确保所有相关功能都支持动态切换存储类型
