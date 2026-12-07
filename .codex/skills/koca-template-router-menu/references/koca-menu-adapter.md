---
name: koca-menu-adapter
description: KOCA TEMPLATE 菜单数据格式适配器，用于自定义菜单接口请求和数据格式化
---

## 菜单数据格式适配器

当项目的菜单数据接口需要变更，或后端返回的菜单数据不满足框架要求时，可以通过配置菜单数据格式适配器来处理。

配置文件路径：`${workspaceFolder}/src/settings/internalConfig.ts`

## 配置项结构

```typescript
export interface InternalConfig {
  menuDataHttpRequest?: () => Promise<any>; // 配置菜单接口请求
  transMenuData?: (menuData: any[]) => any[] | Promise<any[]>; // 格式化菜单数据
}
```

## 默认菜单数据结构

```typescript
export interface Menu {
  children: Menu[]; // 子菜单
  favoriteFlag: string; // 菜单是否被收藏的标识
  loadType: string; // 加载类型
  menuIcon: string; // 菜单图标
  path: string;
  fullPath?: string;
  menuId: string; // 菜单id
  menuName: string; // 菜单名称
  menuStatus: string; // 菜单状态
  menuType: string; // 菜单类型：0--系统菜单；1--页签；3--按钮
  menuUrl: string; // 对应路由地址
  parentMenu: string; // 父级菜单id
  meta?: Partial<RouteMeta>;
  permissionAlias: string; // 权限别名
  prevMenu: string; // 前置菜单的菜单id
  remark: string; // 菜单备注信息
  rightFlag: string;
  // 菜单拓展属性
  [key: string]: unknown;
}
```

## 自定义菜单接口请求

配置 `menuDataHttpRequest` 来自定义菜单数据请求：

```typescript
import { getMenu } from "your/path";

const config: InternalConfig = {
  async menuDataHttpRequest() {
    // 也可以将getMenu中获取的菜单数据进行格式化，就不用去transMenuData中进行数据格式化。
    return await getMenu();
  },
};

export default config;
```

## 数据格式化

配置 `transMenuData` 来格式化菜单数据：

```typescript
const config: InternalConfig = {
  transMenuData(menuData) {
    // 做一些菜单格式调整的一系列操作
    // 例如：转换字段名、添加默认值、过滤数据等
    return menuData;
  }
};

export default config;
```

## 使用场景

- 后端接口返回的数据结构与框架要求不一致
- 需要自定义菜单数据获取逻辑
- 需要对菜单数据进行预处理或转换
