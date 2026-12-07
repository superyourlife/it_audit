---
name: koca-third-party-embedding-fullscreen
description: KOCA TEMPLATE 项目在嵌入第三方平台时，配置全屏显示以隐藏系统框架元素（顶栏、菜单、多页签）的方法。
---

## 编写指南

当 KOCA TEMPLATE 开发的页面需要嵌入到第三方平台时，通常需要隐藏系统框架元素（顶栏、菜单、多页签），只显示页面内容。可以通过配置 `fullContent` 或 `headerSetting.show` 来实现。

### 1. 全局全屏配置

**配置文件路径：** `${workspaceFolder}/src/settings/projectSetting.ts`

**配置 `fullContent` 为 `true`：**

```ts
// src/settings/projectSetting.ts
export default {
  // 是否隐藏菜单，顶栏，多页签，常用作嵌入到第三方系统
  fullContent: false, // 设置为 true 时，隐藏所有系统框架元素
};
```

**效果：**
- 隐藏顶栏（header）
- 隐藏菜单（menu）
- 隐藏多页签（multipleTab）
- 只显示页面内容区域

### 2. 只隐藏顶栏配置

**如果只需要隐藏顶栏，可以使用 `headerSetting.show`：**

```ts
// src/settings/projectSetting.ts
export default {
  headerSetting: {
    show: false // 设置为 false 时，只隐藏顶栏
  }
};
```

**效果：**
- 隐藏顶栏（header）
- 保留菜单（menu）
- 保留多页签（multipleTab）

### 3. 单个页面全屏配置

**通过路由 meta 配置单个页面全屏：**

```ts
// src/router/routes/modules/*.ts
{
  path: '/admin-basic/views/user/UserInfoManager/PwdReset',
  name: 'PwdReset',
  component: () => import('/@/views/user/UserInfoManager/PwdReset.vue'),
  meta: {
    layout: 'fullcontent' // 单个页面全屏
  }
}
```

**在菜单链接中配置：**

菜单链接中可以配置 `metalayout=fullcontent` 来设置页面全屏：

```
菜单链接：/admin-basic/views/user/UserInfoManager/PwdReset?metalayout=fullcontent
```

### 4. 完整配置示例

**projectSetting.ts 完整配置：**

```ts
// src/settings/projectSetting.ts
export default {
  // 全局全屏配置（隐藏所有系统框架元素）
  fullContent: false,
  
  // 顶栏配置
  headerSetting: {
    show: true,        // 是否显示顶栏
    fixed: true,       // 是否固定在顶部
    bgColor: '#fff',   // 顶栏背景色
    theme: ThemeEnum.LIGHT // 主题模式
  },
  
  // 其他配置...
};
```

### 5. 使用场景

- **第三方平台嵌入**：将页面嵌入到其他系统时，隐藏系统框架元素
- **统一门户集成**：在统一门户中嵌入多个模块时，只显示内容区域
- **独立页面展示**：某些页面需要独立展示，不需要系统框架
- **移动端适配**：移动端页面通常不需要顶栏和菜单

### 6. 配置优先级

配置优先级从高到低：
1. **路由 meta 配置**：`meta.layout: 'fullcontent'`（单个页面）
2. **全局配置**：`fullContent: true`（所有页面）
3. **顶栏配置**：`headerSetting.show: false`（只隐藏顶栏）

### 7. 注意事项

- **全局影响**：`fullContent: true` 会影响所有页面，谨慎使用
- **路由配置**：单个页面全屏可以通过路由 meta 配置，不影响其他页面
- **菜单配置**：菜单链接中配置 `metalayout=fullcontent` 也可以实现单个页面全屏
- **嵌入场景**：嵌入第三方平台时，通常使用全局全屏配置
- **开发调试**：开发时可以先使用路由配置测试，确认后再改为全局配置

### 8. 相关配置

**其他相关配置项：**

```ts
// src/settings/projectSetting.ts
export default {
  // 是否显示 Logo
  showLogo: true,
  
  // 菜单配置
  menuSetting: {
    type: MenuTypeEnum.SIDEBAR // 菜单类型
  },
  
  // 多页签配置
  multipleTabSetting: {
    show: true // 是否显示多页签
  }
};
```

### 9. 版本要求

- `fullContent` 配置：V4.0.0+
- `headerSetting.show` 配置：V4.0.0+
- 路由 `meta.layout` 配置：V4.0.0+
