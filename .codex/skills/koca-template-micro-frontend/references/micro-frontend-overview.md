---
name: micro-frontend-overview
description: KOCA TEMPLATE 微前端解决方案概述，包括技术背景、主应用改造和配置方法
---

## 技术背景

KOCA 微前端解决方案基于 iframe 实现，封装了适配 KOCA 前端框架的工具方法，解决多个独立开发应用分布式部署、统一访问的问题。

**技术栈**：
- 底层使用 iframe
- 主应用：普通 KOCA 前端应用，启动时加载子应用配置，动态创建 iframe 容器，监听子应用消息通讯
- 子应用：普通 KOCA 前端应用，启动时注册路由信息，监听主应用消息通讯

**版本要求**：`@szkingdom.koca/template` 版本不低于 6.0.0

## 主应用改造

### 方式一：现有项目改造成主应用（推荐）

1. **检查依赖版本**

确保 `@szkingdom.koca/template` 版本不低于 6.0.0

2. **添加子应用配置信息**

在 `config/micro.wujie.json` 文件中配置：

```typescript
// 路径：{$workspaceFolder}/config/micro.wujie.json
{
  "USE_MICRO_FRAME": "koca", // 使用koca微前端方案，便于后续切换
  "MICRO_APPS": [
    {
      "name": "admin-basic", // 子应用名称
      "entries": {
        "dev": "//localhost:7001/", // 子应用在开发状态下的入口地址
        "prod": "http://localhost:7001/admin-basic/" // 子应用在生产状态下的入口地址
      },
      "prefixPath": "#/admin-basic",
      "alive": true // 子应用是否使用保活
    }
  ]
}
```

3. **添加编译命令**

在 `package.json` 中添加：

```json
{
  "scripts": {
    "serve.main": "cross-env MICRO=wujie npm run dev",
    "build.main": "cross-env MICRO=wujie npm run build"
  }
}
```

### 方式二：使用脚手架创建新的主应用

使用脚手架创建项目作为主应用，创建步骤参考脚手架创建工程章节。

## 启动主应用

```bash
// 开发调试
pnpm serve.main

// 编译部署
pnpm build.main
```

## 部署配置

在生产环境部署时，修改 `config/micro.wujie.json` 中的生产配置：

```json
{
  "USE_MICRO_FRAME": "koca",
  "MICRO_APPS": [
    {
      "name": "admin-basic",
      "entries": {
        "dev": "//localhost:7001/apps/admin-basic",
        "prod": "/admin-basic/" // 子应用在生产状态下的入口地址
      },
      "prefixPath": "#/admin-basic",
      "alive": true
    }
  ]
}
```

**注意**：修改 `micro.wujie.json` 文件后，需要重新启动 `pnpm serve.main` 命令。
