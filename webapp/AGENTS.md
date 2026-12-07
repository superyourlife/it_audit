# Webapp Agent Guide

始终使用中文回答。用户的最新指令优先于本文件；本文件只约束当前 `webapp/` 前端项目。

## 工作顺序

1. 先用 `git status --short`、`rg` 和 `rg --files` 了解现状、调用链、类型、路由和文案。
2. 区分用户已有改动与本次任务，只修改任务范围内的文件；保持变更小而聚焦。
3. 修改后按“验证”章节选择最小充分检查，并在交付时说明结果。
4. 用户未要求时不提交、不回滚、不清理文件。

## 项目地图

- 技术栈：Vue 3、Vite 5、TypeScript、Pinia、Vue Router、Element Plus、Ant Design Vue、Jest。
- 入口与构建：`src/main.ts`、`vite.config.ts`、`config/`、`public/_app.config.js`。
- 业务模块：`src/projects/<module>/`。模块私有的组件、hooks、services、types、utils 优先放在模块内。
- 公共配置：`src/settings/`；路由：`src/router/`；国际化：`src/locale/`；静态资源：`src/assets/`、`public/`。这些目录的改动影响面较大，编辑前先搜索引用。
- `lowcode/`、`src/lowcode/`、`public/lowcode/` 涉及低代码、工作流和报表设计器。修改前先确认调用链及运行时加载方式。
- 当前项目使用 `pnpm`，以 `package.json` 的 scripts 和 `pnpm-lock.yaml` 为准，不要无故改用 npm/yarn 或重写锁文件。

## 修改规则

### 调查与边界

- 新增或修改接口时，先查相邻 `url.config.ts`、service/api 封装和 `src/settings/apiSetting.ts`，复用已有配置，避免重复硬编码。
- 新增页面时，同步检查 `src/router/routes/`、`src/router/projects.ts`、路由 name、权限/菜单约定和 keepAlive；需要 keepAlive 时，组件 `name` 与路由 `name` 保持一致。
- 新增用户可见文案时，检查 `src/locale/lang/zh-CN` 和 `src/locale/lang/en` 是否需要同步。
- 新增面向用户的功能时，检查 README、配置示例、国际化文案和测试；重要行为变化要记录影响和原因。
- 涉及金额、精度、表格、Excel、报表或审批流程时，先复用现有工具函数和边界处理。
- 涉及 `src/assets/icons/` 时，遵循 SVG 雪碧图约定；Vite 会生成 `icon-[dir]-[name]` symbolId。
- 接口联调改动要区分 `mock/` 与真实接口行为。

### 保持项目约定

- 遵循现有 Vue 单文件组件、TSX、SCSS 和 `.module.scss` 写法；使用路径别名 `@/*`、`/@/*`（`src/*`）和 `/#/*`（`types/*`）。
- TypeScript 开启 `strict`、`noUnusedLocals`、`noUnusedParameters`；新增代码写清类型，避免扩大 `any`。项目虽允许 `noImplicitAny: false`，也不要以此代替类型设计。
- 遵循 Prettier：双引号、分号、尾随逗号、`printWidth: 100`；不要通过大范围禁用 ESLint 规则绕过问题。
- 不要随意升级或替换 `@szkingdom.koca/*`、`@szkingdom.koca.pro/*`、`@szkingdom.koca.assets/*`、`@szkingdom.koca.plugin/*` 依赖。
- 不要手工改生成文件；只有确认文件不是工具产物时才修改 `types/` 或 `components.d.ts` 等声明文件。
- 保护脚手架注入标记及其配对的 END 标记，例如 `__KFRAME_INJECT_MODULE_HELPER_START__`、`__INJECT_EXTRA_VITE_CONFIG_HELPER_START__`。
- `public/` 下的第三方库、地图、TinyMCE、工作流编辑器等静态产物按 vendored/build artifact 处理，修改前先确认来源和影响。

## 验证

当前 `vue-tsc` 与 TypeScript 存在版本兼容问题，不运行 `pnpm run type:check`，也不直接调用 `vue-tsc` 重试。优先使用 `package.json` 中其他已有脚本，并根据改动范围选择最小充分验证：

- 文档、注释或纯文案：检查内容一致性，并运行 `git diff --check`。
- 纯类型、工具函数或局部逻辑：针对改动文件运行 `pnpm exec eslint <文件路径...>`（不带 `--fix`），必要时运行相关 Jest 测试。
- Vue 页面、路由、插件注册或跨模块行为：针对改动文件进行 ESLint 检查；涉及 Vue 组件时使用 `@vue/compiler-sfc` 检查 SFC 解析、模板及样式编译，SCSS 使用项目内 Sass；按需运行相关 Jest 测试，并在本地页面检查显示与交互。影响构建入口时再运行 `pnpm run build`。
- 构建配置、依赖、入口 HTML、Vite 插件或全局 SCSS：运行 `pnpm run build`。
- 单元测试：`pnpm run test:unit`；覆盖率：`pnpm run test:unit-coverage`。
- `tests/server/` 被 Jest 配置排除，不要把其中测试当作 `pnpm run test:unit` 的覆盖范围。
- ESLint、SFC/SCSS 编译、测试和构建只代表各自的检查范围，不能据此声明完整类型检查通过。
- 验证因环境、依赖、网络或权限失败时，交付时写明失败命令、原因和未覆盖的风险。

## 常用入口

- 开发：`pnpm run dev`
- 微前端主应用：`pnpm run serve.main`
- 生产构建：`pnpm run build`
- 微前端构建：`pnpm run build.main`
- 依赖安装：`pnpm install` 或 `pnpm run bootstrap`

## 交付

- 汇报实际修改的文件、行为变化和验证结果；不要把未执行的检查写成已通过。
- 用户未明确要求时不自动提交。提交信息遵循项目现有 Conventional Commits 类型，如 `feat`、`fix`、`refactor`、`test`、`docs`、`chore`。
