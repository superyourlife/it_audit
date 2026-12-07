---
name: koca-project-setting-menu
description: KOCA TEMPLATE 菜单相关配置（menuSetting）
---

## 框架菜单相关配置

通过 `menuSetting` 配置菜单的显示、折叠、主题等行为。

### 配置项

```typescript
menuSetting: {
  // sidebar menu bg color
  // bgColor: SIDE_BAR_BG_COLOR_LIST[3],
  // Whether to fix the left menu
  fixed: true,
  // Menu collapse
  collapsed: false,
  // Whether to display the menu name when folding the menu
  collapsedShowTitle: false,
  // Whether it can be dragged
  // Only limited to the opening of the left menu, the mouse has a drag bar on the right side of the menu
  canDrag: false,
  // Whether to show no dom
  show: true,
  // Whether to show dom
  hidden: false,
  // Menu width
  menuWidth: 220,
  // Menu mode
  mode: MenuModeEnum.INLINE,
  // Menu type
  type: LayoutEnum.SIDEBAR,
  // Menu theme
  theme: ThemeEnum.LIGHT,
  // Split menu
  split: false,
  // Top menu layout
  topMenuAlign: 'center',
  // Fold trigger position
  trigger: TriggerEnum.FOOTER,
  // Turn on accordion mode, only show a menu
  accordion: true,
  // Switch page to close menu
  closeMixSidebarOnChange: false,
  // Module opening method 'click' |'hover'
  mixSideTrigger: MixSidebarTriggerEnum.CLICK,
  // Fixed expanded menu
  mixSideFixed: false,
},
```

### 菜单路由渲染模式

```typescript
/**
 * @type {enum} BACK | FRONT ｜ ALL
 * @description Permission mode
 * BACK 从后台服务获取菜单
 * FRONT 由/src/router/routes/modules/xx/x.ts 路由生成菜单
 * ALL, 前两者菜单的合集
 */
permissionMode: PermissionModeEnum.ALL,
```

- **BACK**: 菜单数据来源后端，请求 `admin/menu-exec/query` 获取
- **FRONT**: 菜单数据来源前端配置，数据来源 `/src/router/routes/modules/xx/x.ts`
- **ALL**: 前两者菜单的合集

### 使用场景

- **配置菜单布局**: 通过 `type` 配置菜单布局类型（侧边栏、顶部菜单等）
- **控制菜单折叠**: 通过 `collapsed` 和 `collapsedShowTitle` 控制菜单折叠行为
- **设置菜单主题**: 通过 `theme` 配置菜单主题（浅色、深色）
- **配置菜单模式**: 通过 `mode` 配置菜单模式（内联、垂直等）
