---
name: koca-project-setting-other
description: KOCA TEMPLATE 系统功能配置其他配置项
---

## 其他配置项

### 系统主题色

`themeColor`: `#3261FF`

默认值为 `#3261FF`，用户可自定义系统环境主色。

### 是否内容全屏

`fullContent`: `false`

便于页面嵌入其他系统，可配置 `fullContent` 为 `true`，取消菜单、顶部、多页签等内容显示。

### 内容区域高度模式

```typescript
/**
 * @type {enum} FULL | FIXED
 * @description 内容区域高度
 * FULL 流式
 * FIXED 定高
 */
contentMode: ContentEnum.FULL,
```

### 是否展示 logo

`showLogo`: `true`

### 水印的相关样式设置

```typescript
watermarkSetting: {
  // font的值须符合特定语法
  // 具体见：https://developer.mozilla.org/zh-CN/docs/Web/CSS/font
  font: 'lighter 14px Microsoft YaHei',
  // 具体配置参见：https://developer.mozilla.org/zh-CN/docs/Web/API/CanvasRenderingContext2D/fillStyle
  fillStyle: 'rgba(0, 0, 0, 0.2)',
},
```

### 过渡效果相关配置

可配置页面切换的动画效果：

```typescript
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

### 是否可以嵌入 iframe 页面

`canEmbedIFramePage`: `true`

### 消息提示设置

通过修改对应的配置项来自定义提示消息的展示：

```typescript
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

### xss 配置

`xssOptions`: {}

具体配置参见：<https://github.com/leizongmin/js-xss/blob/master/README.zh.md>

### 前端缓存 key 的后缀

```typescript
/**
 * @type {string|boolean}
 * @description 前端缓存key的后缀
 * false: 不使用后缀 true: 使用后缀
 * string: 后缀的值
 */
storageSuffix: false,
```

### 默认是否请求租户列表

`defaultQueryTenant`: `false`

### 认证过期重新登录是否重定向到退出的页面（V5.0.1）

`expireRedirect`: `false`

### 页面静态路由

```typescript
pagePath: {
  BASE_HOME: PageEnum.BASE_HOME, // 项目首页
  BASE_TENANT_HOME: PageEnum.BASE_TENANT_HOME, // 租户首页配置
  BASE_LOGIN: PageEnum.BASE_LOGIN, // 登录页
  ERROR_PAGE: PageEnum.ERROR_PAGE, // 错误页面
  ABOUTUS_PAGE: PageEnum.ABOUTUS_PAGE,
  // 不推荐使用，需要修改参看【用户头像下拉列表项】配置实现
  USER_INFO_PAGE: PageEnum.USER_INFO_PAGE, // 人员信息页面
  // 不推荐使用，需要修改参看【用户头像下拉列表项】配置实现
  UPDATE_PWD_PAGE: PageEnum.UPDATE_PWD_PAGE, // 修改密码页面
},
```

### 权限缓存类型

```typescript
/**
 * @type {enum} SESSION | LOCAL
 * @description Cache type
 * SESSION SessionStorage
 * LOCAL LocalStorage
 */
permissionCacheType: CacheTypeEnum.SESSION,
```

### 是否开启按钮权限控制

```typescript
/**
 * @type {boolean} true | false
 * @description 是否开启按钮权限控制,true为开启,false为关闭
 */
isAuth: true,
```
