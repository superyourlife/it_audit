---
name: koca-project-setting-user-dropdown
description: KOCA TEMPLATE 用户头像下拉列表项配置
---

## 用户头像下拉列表项配置

用于配置顶栏用户头像下拉列表，默认包含：
- 【人员信息】
- 【系统设置】
- 【锁定屏幕】（V4.7.0）
- 【密码修改】

等列项，可通过配置对应的 `key`，且设置 `visible` 为 `false`，可隐藏默认列项。

### 类型定义

```typescript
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

### 使用说明

```typescript
// ownItems 在 projectSettings 中默认未声明，用户下拉列表显示【默认列项】
// 默认列项有对应的 key，通过设置对应的列项的 key，可以重载列项
ownItems: [
  { key: 'OwnPwdChangePage', visible: false }, // 隐藏修改密码列项
  { key: 'OwnPwdChangePage', path: '', click: handleClick }, // 重载点击修改密码列项操作
  {
    key: 'UserQuery', 
    label: '用户查询', 
    path: '/demo/userquery' // 新增【用户查询】列项
  }
]
```

### 默认列项

```typescript
ownItems: [
  {
    key: "UserInfo",
    label: t("layout.header.dropdownItemUserInfo"),
    icon: User,
    path: usePagePath().USER_INFO_PAGE,
    divided: false,
    visible: true,
  },
  {
    key: "Setting",
    label: t("layout.header.sysSettings"),
    icon: markRaw(Setting),
    click: openDrawer,
    divided: false,
    visible: true,
  },
  {
    key: "LockPage",
    label: t("layout.header.lockScreen"),
    icon: markRaw(Lock),
    click: handleLock,
    divided: false,
    visible: true,
  },
  {
    key: 'OwnPwdChangePage',
    label: t('layout.header.dropdownItemPwdUpdate'),
    icon: Lock,
    path: usePagePath().UPDATE_PWD_PAGE,
    visible: true,
    divided: false,
  },
];
```

### 使用场景

- **隐藏默认列项**: 设置 `visible: false` 隐藏不需要的默认列项
- **重载列项行为**: 通过设置相同的 `key` 和新的 `path` 或 `click` 重载列项的行为
- **新增自定义列项**: 添加新的 `key` 和对应的配置来新增列项
