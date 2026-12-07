---
name: koca-project-setting
description: KOCA TEMPLATE 项目中系统功能配置（projectSetting）的配置项说明和使用方法。
---

## 编写指南

系统功能配置用于配置项目内展示的内容、布局、文本等效果，存于 `sessionStorage` 中。如果更改了项目配置，需要手动**清空** `sessionStorage` 缓存，刷新重新登录后方可生效。

### 1. 如何修改系统功能配置

**版本 < 4.3.0：**
`@szkingdom.koca/template` 版本号小于 4.3.0 修改 `src/settings/projectSetting.ts` 文件对应配置项。

**版本 >= 4.3.0：**
`@szkingdom.koca/template` 版本号大于等于 4.3.0 文件已内置，自定义修改需通过 `bootstrap` 函数传入参数。

### 2. 用户头像下拉列表项配置

用于配置顶栏用户头像下拉列表，默认包含：
- 【人员信息】
- 【系统设置】
- 【锁定屏幕】（V4.7.0）
- 【密码修改】

等列项，可通过配置对应的 `key`，且设置 `visible` 为 `false`，可隐藏默认列项。

**类型定义：**

```ts
export interface OwnItem {
  key?: String;
  label?: String;
  icon?: Component;
  path?: String;
  click?: () => void;
  divided?: Boolean;
  visible?: Boolean;
}
```

**使用说明：**

```ts
// 例子，ownItems 在projectSettings 中默认未声明，用户下拉列表显示【默认列项】，
// 默认列项有对应的key, 通过设置对应的列项的key, 可以重载列项
ownItems: [
  { key: 'OwnPwdChangePage', visible: false }, // 隐藏修改密码列项
  { key: 'OwnPwdChangePage', path: '', click: handleClick }, // 重载点击修改密码列项操作
  {
    key: 'UserQuery', label: '用户查询', path: '/demo/userquery' // 新增【用户查询】列项
  }
]
```

### 3. 重载框架组件（layoutSlots）

平台支持开发者用户重载框架内部组件，如登录页，顶栏等。

**类型定义：**

```ts
export interface ToolItem {
  component: Component;
  class: string;
  props: object;
}

layoutSlots?: {
  /**
   * @description 自定义顶栏视图
   */
  topbar?:
    | Component
    | {
        index?: Component;
        tenantSelect?: Component;
        settingDrawer?: Component;
        customSpace?: Component;
        tools: (string | ToolItem)[];
      };
  // 自定义多页签视图
  tagbar?:
    | Component
    | {
        tools: (string | ToolItem)[];
      };
  sider?: Component;
  // 自定义登录页视图
  login?: Component;
  // 关于我们视图
  aboutus?: Component;
  // 自定义框架视图
  routerLayout?: Component;
  // 首页
  homePage?: Component;
  // 菜单折叠收起触发器
  trigger?: Component;
  logo?: Component;
};
```

**使用说明：**

`layoutSlots` 默认值为空对象，即使用平台默认组件，当需要重载某个组件时，则给其赋值。

```ts
// 重载顶栏
layoutSlots: {
  topbar: () => import("/@/custom.vue");
}
```

### 4. 自定义 Logo（V4.3.0）

使用 `layoutSlots: { logo: Component }` 可自定义顶栏右侧图标：

```ts
layoutSlots: {
  logo: () => import("/@/kace-layout/logo.vue"),
}
```

### 5. 自定义顶栏右侧工具图标（V4.3.0）

使用 `layoutSlots: { topbar: {tools: (string | ToolItem)}}` 可自定义顶栏右侧图标。

**ToolItem 类型定义：**

```ts
export interface ToolItem {
  component: Component;
  class: string;
  props: object;
}
```

**默认配置：**

```ts
import { HeaderToolEnum, TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH, // 菜单搜索
      HeaderToolEnum.FULLSCREEN, // 全屏
      HeaderToolEnum.LOCALE, // 中英文切换
      HeaderToolEnum.MESSAGE, // 消息通知（默认关闭）
      HeaderToolEnum.ABOUT, // 关于
    ],
  },
}
```

可通过减少，或增加该配置实现在右侧工具栏新增内容。

**自定义菜单搜索功能：**

```ts
import { HeaderToolEnum, TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      { component: () => import("/@/kace-layout/search.vue") },
      HeaderToolEnum.FULLSCREEN,
      HeaderToolEnum.LOCALE,
    ],
  },
}
```

通过调整数据项顺序可调整展示项顺序。

### 6. 登录页相关配置

```ts
login: {
  logo: new URL('../assets/images/logo-light.png', import.meta.url).href,
  // 是否显示忘记密码
  showForgetPwd: true,
  // 是否显示手机号登陆
  showPhoneLogin: true,
  // 是否显示企业微信登陆
  showPassPortLogin: true,
},
```

### 7. 页面静态路由配置

```ts
pagePath: {
  BASE_HOME: PageEnum.BASE_HOME, // 项目首页
  BASE_TENANT_HOME: PageEnum.BASE_TENANT_HOME, // 租户首页配置
  BASE_LOGIN: PageEnum.BASE_LOGIN, // 登录页
  ERROR_PAGE: PageEnum.ERROR_PAGE, // 错误页面
  ABOUTUS_PAGE: PageEnum.ABOUTUS_PAGE,
  USER_INFO_PAGE: PageEnum.USER_INFO_PAGE, // 人员信息页面（不推荐使用）
  UPDATE_PWD_PAGE: PageEnum.UPDATE_PWD_PAGE, // 修改密码页面（不推荐使用）
},
```

### 8. 菜单路由渲染模式

```ts
/**
 * @type {enum} BACK | FRONT ｜ ALL
 * @description Permission mode
 * BACK 从后台服务获取菜单
 * FRONT 由/src/router/routes/modules/xx/x.ts 路由生成菜单
 * ALL, 前两者菜单的合集
 */
permissionMode: PermissionModeEnum.ALL,
```

### 9. 权限缓存类型

```ts
/**
 * @type {enum} SESSION | LOCAL
 * @description Cache type
 * SESSION SessionStorage
 * LOCAL LocalStorage
 */
permissionCacheType: CacheTypeEnum.SESSION,
```

### 10. 是否开启按钮权限控制

```ts
/**
 * @type {boolean} true | false
 * @description 是否开启按钮权限控制,true为开启,false为关闭
 */
isAuth: true,
```

### 11. 系统主题色

`themeColor`: `#3261FF`

默认值为 `#3261FF`，用户可自定义系统环境主色。

### 12. 是否内容全屏

`fullContent`: `false`

便于页面嵌入其他系统，可配置 `fullContent` 为 `true`，取消菜单、顶部、多页签等内容显示。

### 13. 内容区域高度模式

```ts
/**
 * @type {enum} FULL | FIXED
 * @description 内容区域高度
 * FULL 流式
 * FIXED 定高
 */
contentMode: ContentEnum.FULL,
```

### 14. 是否展示 logo

`showLogo`: `true`

### 15. 水印的相关样式设置

```ts
watermarkSetting: {
  // font的值须符合特定语法
  // 具体见：https://developer.mozilla.org/zh-CN/docs/Web/CSS/font
  font: 'lighter 14px Microsoft YaHei',
  // 具体配置参见：https://developer.mozilla.org/zh-CN/docs/Web/API/CanvasRenderingContext2D/fillStyle
  fillStyle: 'rgba(0, 0, 0, 0.2)',
},
```

### 16. 框架顶栏相关配置

```ts
headerSetting: {
  // 顶栏背景色，主题会根据背景色计算为LIGHT, 还是DARK
  bgColor: '#fff',
  // Fixed at the top
  fixed: true,
  // Whether to show top
  show: true,
  // 自定义白天和夜晚主题模式
  theme: ThemeEnum.LIGHT,
  // Whether to enable the lock screen function
  useLockPage: true,
  // Whether to show the full screen button
  showFullScreen: true,
  // Whether to show the notification button
  showNotice: true,
  // Whether to display the menu search
  showSearch: true,
  // topbar customSpace placement
  customSpacePlacement: "right",
  // Whether to show the custom tools
  showCustomTools: false,
  showCustomIdentifyText: false,
  // 中英文切换下拉显示项
  localeOptions: [LOCALE.ZH_CN, LOCALE.EN_US],
},
```

### 17. 框架菜单相关配置

```ts
menuSetting: {
  // sidebar menu bg color
  // bgColor: SIDE_BAR_BG_COLOR_LIST[3],
  //  Whether to fix the left menu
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

### 18. 多页签相关配置

```ts
multiTabsSetting: {
  cache: true,
  // Turn on
  show: true,
  // Is it possible to drag and drop sorting tabs
  canDrag: true,
  // Turn on quick actions
  showQuick: true,
  // Whether to show the refresh button
  showRedo: true,
  // Whether to show the collapse button
  showFold: true,
  // 菜单收藏功能开关
  favorMenu: false,
  // 是否取消圆角
  noBorderRadius: false, // V4.7.0
  // 页签打开过多的提示开关
  excessiveTipEnabled: false, // V5.3.0
  // 页签过多提示的页签阈值
  excessiveThreshold: 20, // V5.3.0
  // 提示中删除最早打开多少页签
  deletePreviousNum: 10, // V5.3.0
}
```

### 19. 过渡效果相关配置

可配置页面切换的动画效果：

```ts
transitionSetting: {
  // 开启页面切换动画
  enable: true,
  // 页面切换的动画效果
  basicTransition: RouterTransitionEnum.FADE_SIDE,
  // 是否显示加载动画
  openPageLoading: true,
  // Whether to open the top progress bar
  openNProgress: false,
},
```

### 20. 是否可以嵌入 iframe 页面

`canEmbedIFramePage`: `true`

### 21. 消息提示设置

通过修改对应的配置项来自定义提示消息的展示：

```ts
messageSettings: {
  // message: "", // 消息文字
  // type: "", // 主题 【success/warning/info/error】
  // iconClass: "", // 自定义图标的类名，会覆盖type
  dangerouslyUseHTMLString: false,
  // customClass: "", // 自定义类名
  duration: 3000,
  showClose: true,
  center: false,
  // onClose: fn // 关闭时的回调函数，参数为被关闭的message实例
  offset: 20,
  // appendTo: document.body,
  grouping: false, // 合并内容相同的消息，不支持 VNode 类型的消息
},
```

### 22. xss 配置

`xssOptions`: {}

具体配置参见：<https://github.com/leizongmin/js-xss/blob/master/README.zh.md>

### 23. 前端缓存 key 的后缀

```ts
/**
 * @type {string|boolean}
 * @description 前端缓存key的后缀
 * false: 不使用后缀 true: 使用后缀
 * string: 后缀的值
 */
storageSuffix: false,
```

### 24. 默认是否请求租户列表

`defaultQueryTenant`: `false`

### 25. 认证过期重新登录是否重定向到退出的页面（V5.0.1）

`expireRedirect`: `false`

### 26. 注意事项

- 修改了项目配置后，需要手动清空 `sessionStorage` 缓存，刷新重新登录后方可生效
- 版本 >= 4.3.0 时，需要通过 `bootstrap` 函数传入配置，不能直接修改内置文件
- 使用 `merge` 函数可以合并配置，只覆盖需要修改的配置项
