---
trigger: always_on
---
# koca前端开发全局规则

## 规则适用场景

本规则适用于所有前端开发场景，包括但不限于：

- UI 层面（KOCA-UI）
   - ✅ 页面、模块、视图的实现
   - ✅ 表单、表格、对话框等组件的使用
   - ✅ 交互逻辑和用户体验优化
   - ✅ 报表、图表、数据展示
   - ✅ 组件用法咨询和文档查询

- 框架层面（KOCA-template）
   - ✅ 路由配置和菜单管理
   - ✅ 状态管理和数据存储
   - ✅ 接口请求和数据处理
   - ✅ 页面布局和响应式适配
   - ✅ 认证授权和权限控制
   - ✅ 国际化和多语言支持
   - ✅ 项目配置和框架初始化
   - ✅ Hooks 和工具函数的使用
   - ✅ 全局方法和数据访问

- 通用场景

   - ✅ 自动化代码生成与页面修改
   - ✅ 功能实现和问题排查
   - ✅ 所有前端设计与功能开发场景

## 建议业务模块组织规范

`src/projects/` 下业务模块推荐遵循以下标准目录结构（不确定是否遵循时，可询问用户）：

每个业务模块（如 `admin-basic`、`admin-file-manage`、`demo` 等）建议包含以下标准目录结构：

```
src/projects/[模块名]/
├── api/                    # API 接口目录
│   ├── index.ts           # API 服务统一导出文件
│   └── url.config.ts     # 接口配置文件（必须，用于集中管理该模块的后端接口地址）
├── assets/                # 模块静态资源目录
│   └── ...                # 模块特有的样式、图标、图片等资源
├── components/            # 模块组件目录
│   └── ...                # 模块内部可复用的 Vue 组件（业务模块特有，不适合放在全局）
├── constants/            # 模块常量目录
│   └── ...                # 模块中使用的常量定义（枚举值、配置项等）
├── hooks/                # 模块 Hooks 目录
│   └── ...                # 模块自定义的 Composition API hooks（封装可复用逻辑）
├── store/                # 模块状态管理目录
│   └── ...                # 模块的 Pinia 状态管理模块（模块级状态，与全局 store 互补）
├── types/                # 模块类型定义目录
│   └── ...                # 模块相关的 TypeScript 类型定义（接口定义、数据结构等）
├── utils/                # 模块工具函数目录
│   └── ...                # 模块的工具函数（通用且可复用，但专属于该模块的业务逻辑）
└── views/                # 模块视图目录（必须）
    └── ...                # 构成该业务模块的页面级 Vue 组件
```

### 目录说明

1. **`api/` 目录**
   - **`url.config.ts`**：每个业务模块必须包含此文件，用于集中管理该模块的后端接口地址
   - **`index.ts`**：用于统一导出该模块的所有 API 服务或作为入口文件

2. **`assets/` 目录**
   - 存放该业务模块特有的静态资源（样式、图标、图片等）
   - 与全局 `src/assets/` 区分，用于模块私有资源

3. **`components/` 目录**
   - 存放该业务模块内部可复用的 Vue 组件
   - 这些组件通常是业务模块特有的，不适合放在全局 `src/components/` 目录下

4. **`constants/` 目录**
   - 存放该业务模块中使用的常量定义
   - 例如枚举值、配置项等

5. **`hooks/` 目录**
   - 存放该业务模块中自定义的 Composition API hooks
   - 用于封装可复用的逻辑

6. **`store/` 目录**
   - 存放该业务模块的 Pinia 状态管理模块
   - 这些 store 通常是该模块特有的，用于管理模块级的状态，与全局 `src/store/` 互补

7. **`types/` 目录**
   - 存放该业务模块相关的 TypeScript 类型定义文件
   - 例如接口定义、数据结构等，以增强代码的类型安全性和可读性

8. **`utils/` 目录**
   - 存放该业务模块的工具函数
   - 这些函数通常是通用且可复用的，但又专属于该模块的业务逻辑

9. **`views/` 目录**（必须）
   - 存放构成该业务模块的页面级 Vue 组件
   - 每个业务模块必须包含独立的 `views/` 目录来组织其页面

### 模块组织原则

- **模块化**：每个业务模块应保持独立，包含完整的业务逻辑、组件、状态管理等
- **职责清晰**：各目录职责明确，避免跨目录的混乱组织
- **可维护性**：通过标准化的目录结构，提高代码的可维护性和可读性
- **可扩展性**：新增业务模块时，遵循相同的目录结构规范

## 组件库优先级规则

**MUST** 遵循以下组件选择优先级（按顺序）：

1. **KOCA-UI 组件库**（@szkingdom.koca/ui）
   - 在任何界面、组件、页面、功能或交互实现场景下，**必须优先**使用 KOCA-UI 组件
   - 即使需求未明确指定组件库，也应默认使用 KOCA-UI
   - 判断标准：检查 KOCA-UI 是否提供功能相同或相似的组件

2. **Element Plus 组件库**（备选方案）
   - 仅在 KOCA-UI 无法满足需求时使用
   - 使用前需确认 KOCA-UI 确实无对应组件或功能不足

3. **自定义实现**（最后选择）
   - 仅在 KOCA-UI 和 Element Plus 均无法满足需求时采用
   - 自定义组件应遵循项目代码规范和设计风格

## KOCA-UI 组件用法和 API 严格限制

**CRITICAL** - KOCA-UI 组件用法和 API 的严格限制规则：

1. **禁止随意撰写组件用法和 API**
   - **严禁**基于猜测、经验或类似组件库的经验来编写 KOCA-UI 组件的用法
   - **严禁**自行推断组件的属性名、事件名、插槽名或 API 接口
   - **严禁**使用其他组件库（如 Element Plus、Ant Design Vue）的 API 来替代 KOCA-UI 的用法

2. **必须查询官方文档**
   - **必须**在使用任何 KOCA-UI 组件前，先通过 KOCA-UI Skill 查询该组件的官方文档
   - **必须**从官方文档中获取准确的组件属性、事件、插槽、方法等 API 信息
   - **必须**参考官方文档中的示例代码和最佳实践

3. **查询要求**
   - 在使用组件时，**必须**查询以下信息：
     - 组件的完整 API 文档（属性、事件、插槽、方法）
     - 组件的使用示例和代码示例
     - 组件的注意事项和限制条件
     - 组件与其他组件的组合使用方式
   - 如果官方文档中没有相关信息，**必须**明确说明并询问用户，而不是自行猜测

4. **代码实现要求**
   - 所有 KOCA-UI 组件的属性名、事件名、插槽名必须与官方文档完全一致
   - 所有组件的用法必须基于官方文档中的示例和说明
   - 如果遇到官方文档未覆盖的场景，**必须**先查询文档确认，而不是自行实现

5. **错误处理**
   - 如果发现代码中使用了错误的 API 或用法，**必须**立即查询官方文档并修正
   - 如果无法从官方文档中找到相关信息，**必须**明确告知用户，而不是继续使用可能错误的用法

**原则**：KOCA-UI 组件的所有用法和 API 必须基于官方文档，严禁随意撰写或猜测。

## KOCA-template 框架使用规则

**MUST** 在以下场景优先使用 KOCA-template 提供的功能和 API：

### 基础功能使用

1. **路由与菜单**
   - 使用 KOCA-template 的路由配置和菜单管理功能
   - 遵循框架的路由规范和菜单配置方式

2. **状态管理**
   - 使用 KOCA-template 提供的 Pinia stores（user、dict、app、permission 等）
   - 使用 `useUserStoreWithOut`、`useDictStoreWithOut` 等工具函数

3. **数据请求**
   - 使用 `httpClient` 进行接口调用
   - 遵循框架的请求适配器和错误处理机制

4. **布局组件**
   - 使用 `PageWrapper` 组件包裹页面内容
   - 使用 `useTableScroll` 等布局相关的 hooks

5. **页面实现准则（必须遵循）**
   - 当实现路由级页面时，必须用 template 框架提供的 `page-wrapper` 包裹
     ```vue
     <page-wrapper class="env-manage-wrapper" fixedHeight contentFullHeight>
       ...页面内容
     </page-wrapper>
     ```
   - 路由级页面内容高度的计算方式
     ```vue
     import { usePageContext } from "@szkingdom.koca/template/hooks"; // contentHeight 为内容高度
     const { contentHeight } = usePageContext();
     ```
   - 页面或组件都使用 Vue SFC 语法实现

6. **全局方法与 Hooks**
   - 使用 `useGlobal()` hook 获取全局方法（Composition API）
   - 使用 `this.$xxx` 访问全局方法（Options API）
   - 优先使用框架提供的 hooks（`@szkingdom.koca/template/hooks`）

7. **认证与授权**
   - 使用 KOCA-template 的认证机制（JWT、SSO、免登录等）
   - 遵循框架的权限管理模式

8. **国际化**
   - 使用 KOCA-template 的国际化方案
   - 遵循框架的 locale 配置方式

9. **项目配置**
   - 使用 `bootstrap` 函数进行框架初始化
   - 通过 `projectSetting`、`apiSetting` 等配置项自定义框架行为

10. **消息提示**

- 使用 Element Plus 的 `ElMessage`（轻量提示）和 `ElMessageBox`（确认/警告/输入框）进行消息提示

**原则**：优先使用 KOCA-template 提供的功能，避免重复实现框架已有的能力。

### 常用数据访问

#### 获取字典数据

当需要获取字典时，可通过如下方式获取：

```ts
import { useDictStoreWithOut } from "@szkingdom.koca/template/store";
const dictStore = useDictStoreWithOut();

const dicts = dictStore.getOpts("字典代码");

// dicts数据结构
[
  {
    dictCode: "", // 字典代码
    dictItem: "C02001", // 字典项代码
    dictItemName: "快递发函", // 字典项名称
  },
];
```

#### 获取用户信息

当需要获取用户信息时，可通过如下方式获取：

```ts
import { useUserStoreWithOut } from "@szkingdom.koca/template/store";
const userStore = useUserStoreWithOut();

const userInfo = userStore.userInfo;
// 示例
// {
//    "expireTime": 3600,
//    "loginName": "admin",
//    "userNo": "admin",
//    "userName": "超级管理员",
//    "userCode": "admin",
//    "token": ""
// }
```

#### 获取租户信息

当需要获取租户信息时，可通过如下方式获取：

```ts
import { useUserStoreWithOut } from "@szkingdom.koca/template/store";
const userStore = useUserStoreWithOut();

// 获取当前租户 ID（推荐使用 getTenantId 方法）
const tenantId = userStore.getTenantId();

// 或者直接访问 tenantId 属性
const tenantId = userStore.tenantId;

// 获取租户列表
const tenantList = userStore.tenantList;

// 在 Options API 组件中，可通过 this.$user 访问
// const tenantId = this.$user.tenantId;
// const tenantList = this.$user.tenantList;

// tenantId 类型：number | string | null | undefined
// tenantList 类型：数组
```

## KOCA-UI 和 KOCA-template 查询规则

**MUST** 在以下场景主动查询 KOCA-UI 和 KOCA-template 相关信息：

### KOCA-UI 查询场景

- 页面生成与修改：创建新页面或修改现有页面时
- 组件用法查询：需要了解组件 API、属性、事件、插槽等用法时
- 组件文档查询：需要查看组件示例、最佳实践、注意事项时
- 功能实现：需要确认 KOCA-UI 是否支持特定功能时
- 问题排查：遇到组件相关问题需要查找解决方案时

### KOCA-template 查询场景

- 框架功能使用：需要了解路由、菜单、状态管理等框架功能时
- API 用法查询：需要了解 httpClient、hooks、stores 等 API 用法时
- 配置与初始化：需要配置项目设置、API 设置、bootstrap 等时
- 最佳实践：需要了解框架推荐的使用方式和模式时
- 问题排查：遇到框架相关问题需要查找解决方案时

**查询方式**：

- **KOCA-UI**：使用 KOCA-UI Skill
- **KOCA-template**：使用对应的 KOCA-template Skill（如 koca-template-router-menu、koca-template-request 等）
- **禁止**：使用 Context7 MCP 查询 KOCA-UI 或 KOCA-template（Context7 仅用于第三方库如 Vue、TypeScript、Vite 等）
- 无需等待用户明确要求，应主动查询

## Context7 MCP 查询场景

**MUST** 在以下场景使用 Context7 MCP：

- 获取第三方库/框架的 API 文档（如 Vue、TypeScript、Vite、Element Plus、Axios 等）
- 查询第三方库的使用示例和最佳实践
- 获取配置文件设置说明（如 vite.config.ts、tsconfig.json 等）
- 查找代码生成模板和模式
- 查询标准 Web API 文档（如 DOM API、Fetch API 等）

**禁止使用 Context7 的场景**：

- ❌ 查询 KOCA-UI 组件库的任何内容
- ❌ 查询 KOCA-template 框架的任何内容
- ❌ 查询项目内部组件、工具函数或业务逻辑
