---
name: koca-router-filter
description: KOCA TEMPLATE 路由表生成过滤配置，用于过滤生成路由表的有效菜单数据
---

## 路由过滤配置

在项目配置中配置 `validToRoutesFilter` 来过滤生成路由表的有效菜单数据：

```typescript
// 生成路由表的有效menu过滤数据
validToRoutesFilter: {
  menuStatus: ["0", ""]  // 默认值，将菜单数据为`menuStatus` 值为 "0", "" 的数据加至路由表中
}
```

## 配置说明

- `validToRoutesFilter` 可配置多个 key 值
- 默认值：`menuStatus` 为 `"0"` 或 `""` 的菜单会被加入路由表
- 可以根据需要添加其他过滤条件

## 使用场景

用于控制哪些菜单项会被转换为路由，例如：
- 根据菜单状态过滤（只添加激活状态的菜单）
- 根据菜单类型过滤
- 根据其他自定义字段过滤

## 与菜单过滤的区别

- `validMenuFilter`：控制哪些菜单在菜单栏中显示
- `validToRoutesFilter`：控制哪些菜单被转换为路由

两者可以独立配置，互不影响。
