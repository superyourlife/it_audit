---
name: koca-menu-api
description: KOCA TEMPLATE 菜单相关的 API 方法
---

## 获取子级菜单数据

根据 `menuId` 获取子级菜单数据：

```typescript
import { getChildrenMenus } from "@szkingdom.koca/template/router/menus";

const childrenMenus = await getChildrenMenus(menuId);
```

## API 说明

### getChildrenMenus

**功能**：根据菜单ID获取该菜单的所有子级菜单数据

**参数**：
- `menuId: string` - 菜单ID

**返回**：`Promise<Menu[]>` - 子级菜单数组

**使用示例**：

```typescript
import { getChildrenMenus } from "@szkingdom.koca/template/router/menus";

// 获取指定菜单的子菜单
const handleGetChildren = async (parentMenuId: string) => {
  const childrenMenus = await getChildrenMenus(parentMenuId);
  console.log('子菜单:', childrenMenus);
};
```
