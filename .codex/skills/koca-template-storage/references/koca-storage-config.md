---
name: koca-storage-config
description: KOCA TEMPLATE 项目中自定义前端缓存 key 后缀的配置方法。
---

## 编写指南

KOCA TEMPLATE 支持为前端缓存（localStorage、sessionStorage）的 key 添加项目标志后缀，用于解决缓存版本控制和 iframe 嵌套场景下的缓存隔离问题。

### 1. 配置 storageSuffix

**配置文件路径：** `${projectRoot}/src/settings/projectSettings`

```ts
/**
 * 前端缓存key的后缀
 * string|boolean
 * false: 不使用后缀，true: 使用后缀
 * string: 后缀的值
 */
storageSuffix: false,
```

### 2. 配置选项说明

**选项类型：**
- `false`：不使用后缀，使用默认的缓存 key
- `true`：使用默认后缀（通常为项目版本号）
- `string`：自定义后缀值，如 `"__DEMO__"`

**示例配置：**

```ts
// 不使用后缀（默认）
storageSuffix: false,

// 使用自定义后缀
storageSuffix: "__DEMO__",
```

### 3. 使用场景

**场景一：版本控制**

当服务器上的前端文件更新后，客户端的缓存仍然存在，可能导致前端应用异常显示。配置版本号相关的后缀后，服务器更新时客户端会生成新的缓存，不再使用旧的缓存。

**场景二：iframe 嵌套**

在 iframe 嵌套的项目中，内外需要统一的鉴权 `jwt_token` 信息。配置 `storageSuffix` 可以确保 iframe 获取 `jwt_token` 时字段不会写死，实现缓存隔离。

### 4. 缓存 key 变化示例

**默认情况（storageSuffix: false）：**
- `jwt_token` → `jwt_token`
- `user_info` → `user_info`

**设置 storageSuffix 为 `__DEMO__`：**
- `jwt_token` → `jwt_token__DEMO__`
- `user_info` → `user_info__DEMO__`

### 5. 注意事项

- **iframe 场景**：在 iframe 嵌套项目中，获取 `jwt_token` 时不能写死字段名，需要动态获取
- **缓存清理**：更新 `storageSuffix` 后，旧的缓存不会自动清理，需要手动清除或等待过期
- **统一配置**：确保同一项目中的所有页面使用相同的 `storageSuffix` 配置
