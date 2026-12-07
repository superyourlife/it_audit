<h1>KOCA TEMPLATE</h1>
</div>

**中文** | [English](./README.md)

## 简介

KOCA TEMPALTE 是一个金证云原生开发平台的中后台模版。使用了最新的`vue3`,`vite2`,`TypeScript`等主流技术开发，开箱即用的中后台前端解决方案，也可用于学习参考。

## 特性

- **最新技术栈**：使用 Vue3/vite2 等前端前沿技术开发
- **TypeScript**: 应用程序级 JavaScript 的语言
- **主题**：可配置的主题
- **国际化**：内置完善的国际化方案
- **Mock 数据** 内置 Mock 数据方案
- **权限** 内置完善的动态路由权限生成方案
- **组件** 二次封装了多个常用的组件

## 预览

测试账号: admin/123456

<p align="center">
    <img alt="VbenAdmin Logo" width="100%" src="https://anncwb.github.io/anncwb/images/preview1.png">
    <img alt="VbenAdmin Logo" width="100%" src="https://anncwb.github.io/anncwb/images/preview2.png">
    <img alt="VbenAdmin Logo" width="100%" src="https://anncwb.github.io/anncwb/images/preview3.png">
</p>

### 使用 Gitpod

在 Gitpod（适用于 GitHub 的免费在线开发环境）中打开项目，并立即开始编码.

[![Open in Gitpod](https://gitpod.io/button/open-in-gitpod.svg)](https://gitpod.io/#https://github.com/anncwb/vue-vben-admin)

## 文档

[文档地址](https://vvbin.cn/doc-next/)

## 准备

- [node](http://nodejs.org/) 和 [git](https://git-scm.com/) -项目开发环境
- [Vite](https://vitejs.dev/) - 熟悉 vite 特性
- [Vue3](https://v3.vuejs.org/) - 熟悉 Vue 基础语法
- [TypeScript](https://www.typescriptlang.org/) - 熟悉`TypeScript`基本语法
- [Es6+](http://es6.ruanyifeng.com/) - 熟悉 es6 基本语法
- [Vue-Router-Next](https://next.router.vuejs.org/) - 熟悉 vue-router 基本使用
- [Ant-Design-Vue](https://2x.antdv.com/docs/vue/introduce-cn/) - ui 基本使用
- [Mock.js](https://github.com/nuysoft/Mock) - mockjs 基本语法

## 安装使用

- 获取项目代码

```bash
git clone https://github.com/anncwb/vue-vben-admin.git
```

- 安装依赖

```bash
cd

yarn install

```

- 运行

```bash
yarn serve
```

- 打包

```bash
yarn build
```

## 开发注意事项

### 企业微信（证联讯）静默登录

按照[证联讯 OAuth2.0 网页授权文档](https://zx.csits.org.cn/api/doc#10028)，在 `.env.production.local` 中填写企业应用的公开授权参数，再运行 `pnpm run build:zzjs_we_chat:sso`。CorpId 和 AgentId 均为必填，缺少任一项时页面会提示配置错误：

```dotenv
VITE_ZZJS_WE_CHAT_CORP_ID=企业ID
VITE_ZZJS_WE_CHAT_AGENT_ID=应用AgentId
# 默认使用证联讯网页授权地址；对接方提供其他网关时可覆盖。
VITE_ZZJS_WE_CHAT_AUTHORIZE_URL=https://zx.csits.org.cn/connect/oauth2/authorize
```

本地开发可在 `.env.development.local` 配置以上参数，并增加 `VITE_APP_SYSTEM=zzjs_we_chat`、`VITE_ZZJS_WE_CHAT_SSO_ENABLE=true`。修改后重启 `pnpm run dev`。

企微内未登录访问业务页时，前端保存原路由，向证联讯授权地址传入 `appid=<CorpId>`、`agentid=<AgentId>`、`response_type=code`、`scope=snsapi_base`、随机 state 和经 URL 编码的 `redirect_uri`，并以 `#wechat_redirect` 结尾。回调到不带 hash 的入口 `${origin}${pathname}` 后，由守卫转入 `/sso-login`，调用 `AUTHCENTER_URL_PREFIX + api/custom/sso_login`，传入 `credential=<code>` 和 `loginType=zzjs_we_chat`。成功后保存 Token，通过框架的 `loginType=sso&token=...` 完成用户、权限初始化，返回原业务页。code 仅可使用一次，5 分钟未使用会过期；code 和 state 在换票前从 URL 清除，前端发起的授权会校验 state，外部入口直接携带 code 时保留兼容。失败后停止自动授权，可点击“重新授权”或“进入普通登录”。

证联讯管理后台需将部署域名配置为对应 AgentId 应用的网页授权可信域名，必须完整匹配；部署地址含端口号时，可信域名也必须包含端口号，配置值不带协议头。后端获取 access_token 的应用须与网页授权使用的应用一致。运行时须保持 `JWT_TOKEN_ENABLE=true`，认证中心换票接口须允许匿名访问。CorpSecret、access_token 和用户查询地址由后端管理，不配置到任何 `VITE_` 变量。后端交接文档中的 `corpid: AgentId1000161` 已标记为待确认，请由对接方提供网页授权使用的企业 ID，不能直接当成 CorpId 使用。

`pnpm run build:zzjs_http:sso` 继续在普通浏览器使用 CAS，在微信/企业微信中使用上述静默登录，需要同样配置企微授权参数。企微专用命令仅启用企微登录；普通 `pnpm run build` 保持关闭自动 SSO。

### 1. keepAlive

在使用 keepAlive 的时候，需要将需要缓存的组件的`name`属性与路由的`name`属性保持一致。对于单文件组件`<script setup>`声明`name`属性可以通过一下两种方案：

1. 通过[vite-plugin-vue-setup-extend](https://github.com/vbenjs/vite-plugin-vue-setup-extend)插件来实现；

```html
<script lang="ts" setup name="xxx">
  // some code
</script>
```

2. [与普通的`<script>`一起使用](https://github.com/vuejs/rfcs/blob/master/active-rfcs/0040-script-setup.md#declaring-additional-options)

```html
<script>
  export default {
    name: 'CustomName',
    inheritAttrs: false,
    customOptions: {},
  };
</script>
<script lang="ts" setup>
  // some code
</script>
```

```js
## 更新日志

[CHANGELOG](./CHANGELOG.zh_CN.md)

## 如何贡献

非常欢迎你的加入！[提一个 Issue](https://github.com/anncwb/vue-vben-admin/issues/new/choose) 或者提交一个 Pull Request。

**Pull Request:**

1. Fork 代码!
2. 创建自己的分支: `git checkout -b feat/xxxx`
3. 提交你的修改: `git commit -am 'feat(function): add xxxxx'`
4. 推送您的分支: `git push origin feat/xxxx`
5. 提交`pull request`

## Git 贡献提交规范

- 参考 [vue](https://github.com/vuejs/vue/blob/dev/.github/COMMIT_CONVENTION.md) 规范 ([Angular](https://github.com/conventional-changelog/conventional-changelog/tree/master/packages/conventional-changelog-angular))

  - `feat` 增加新功能
  - `fix` 修复问题/BUG
  - `style` 代码风格相关无影响运行结果的
  - `perf` 优化/性能提升
  - `refactor` 重构
  - `revert` 撤销修改
  - `test` 测试相关
  - `docs` 文档/注释
  - `chore` 依赖更新/脚手架配置修改等
  - `workflow` 工作流改进
  - `ci` 持续集成
  - `types` 类型定义文件更改
  - `wip` 开发中

## 浏览器支持

本地开发推荐使用`Chrome 80+` 浏览器

支持现代浏览器, 不支持 IE

| [<img src="https://raw.githubusercontent.com/alrra/browser-logos/master/src/edge/edge_48x48.png" alt=" Edge" width="24px" height="24px" />](http://godban.github.io/browsers-support-badges/)</br>IE | [<img src="https://raw.githubusercontent.com/alrra/browser-logos/master/src/edge/edge_48x48.png" alt=" Edge" width="24px" height="24px" />](http://godban.github.io/browsers-support-badges/)</br>Edge | [<img src="https://raw.githubusercontent.com/alrra/browser-logos/master/src/firefox/firefox_48x48.png" alt="Firefox" width="24px" height="24px" />](http://godban.github.io/browsers-support-badges/)</br>Firefox | [<img src="https://raw.githubusercontent.com/alrra/browser-logos/master/src/chrome/chrome_48x48.png" alt="Chrome" width="24px" height="24px" />](http://godban.github.io/browsers-support-badges/)</br>Chrome | [<img src="https://raw.githubusercontent.com/alrra/browser-logos/master/src/safari/safari_48x48.png" alt="Safari" width="24px" height="24px" />](http://godban.github.io/browsers-support-badges/)</br>Safari |
| :-: | :-: | :-: | :-: | :-: |
| not support | last 2 versions | last 2 versions | last 2 versions | last 2 versions |

## 相关仓库

如果这些插件对你有帮助，可以给一个 star 支持下

- [vite-plugin-mock](https://github.com/anncwb/vite-plugin-mock) - 用于本地及开发环境数据 mock
- [vite-plugin-html](https://github.com/anncwb/vite-plugin-html) - 用于 html 模版转换及压缩
- [vite-plugin-style-import](https://github.com/anncwb/vite-plugin-style-import) - 用于组件库样式按需引入
- [vite-plugin-theme](https://github.com/anncwb/vite-plugin-theme) - 用于在线切换主题色等颜色相关配置
- [vite-plugin-imagemin](https://github.com/anncwb/vite-plugin-imagemin) - 用于打包压缩图片资源
- [vite-plugin-compression](https://github.com/anncwb/vite-plugin-compression) - 用于打包输出.gz|.brotil 文件
- [vite-plugin-svg-icons](https://github.com/anncwb/vite-plugin-svg-icons) - 用于快速生成 svg 雪碧图



## 交流


## License


## 构建上传

npm login

npm config set registry http://10.200.0.5:8081/repository/npm-hosted/

npm config set @szkingdom.koca:registry http://10.200.0.5:8081/repository/npm-hosted

修改`package.json`版本号, 或者: npm version 1.0.0 --allow-same-version

npm publish

npm config set registry http://10.200.0.5:8081/repository/npm-group

npm config set @szkingdom.koca:registry http://10.200.0.5:8081/repository/npm-group

```
