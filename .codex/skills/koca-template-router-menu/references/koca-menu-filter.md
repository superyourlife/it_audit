---
name: koca-menu-filter
description: KOCA TEMPLATE 菜单过滤配置，用于过滤生成展示菜单的有效菜单数据
---

## 菜单过滤配置

在项目配置中配置 `validMenuFilter` 来过滤生成展示菜单的有效菜单数据：

```typescript
import { MenuTypeDataEnum } from "@szkingdom.koca/template/enums";

// 生成展示菜单的有效menu过滤数据
validMenuFilter: {
  menuType: [MenuTypeDataEnum.MENU], // 默认值。展示菜单数据`menuStatus` 值为 "0", "" 且menuType 为 [MenuTypeDataEnum.MENU] 的值
  menuStatus: ["0", ""]
}
```

## 配置说明

- `validMenuFilter` 可配置多个 key 值
- 默认值：`menuStatus` 为 `"0"` 或 `""` 且 `menuType` 为 `MenuTypeDataEnum.MENU` 的菜单会被展示
- 可以根据需要添加其他过滤条件

## 使用场景

用于控制哪些菜单项会被显示在菜单栏中，例如：
- 根据菜单状态过滤
- 根据菜单类型过滤
- 根据其他自定义字段过滤
