---
name: koca-proxy-config
description: 配置 KOCA 项目的开发环境代理和生产环境接口地址，解决跨域问题。
---

## 编写指南

KOCA 项目使用 Vite 的代理功能在开发环境中处理跨域请求，生产环境通过环境变量配置接口地址。

### 1. 开发环境代理配置

在项目根目录的 `.env.development` 文件中配置代理规则。

**基础配置：**
```bash
# vite 本地跨域代理
VITE_PROXY=[["/api","http://localhost:3000"]]
# 接口地址前缀
VITE_GLOB_API_URL_PREFIX=/api
```

**配置说明：**
- `VITE_PROXY`: 代理规则数组，格式为 `[["匹配路径", "目标地址"]]`
- `VITE_GLOB_API_URL_PREFIX`: 接口请求的前缀路径
- `.env` 文件中的字段如果是字符串，无需加引号，默认全部为字符串
- `VITE_PROXY` 不能换行

**工作原理：**
当请求路径匹配到 `VITE_PROXY` 中的规则时，Vite 会将请求代理到目标地址。例如：
- 请求路径：`/api/login`
- 匹配规则：`/api` → `http://localhost:3000`
- 实际请求：`http://localhost:3000/login`（`/api` 前缀被移除）

### 2. 跨域处理

开发环境中，如果前端应用和后端接口服务器不在同一主机，必须使用代理配置。

**示例代码：**
```ts
enum Api {
  Login = '/login',
}

/**
 * @description: 用户登陆
 */
export function loginApi(params: LoginParams) {
  return httpClient.post<LoginResultModel>(Api.Login, params);
}
```

**配置对应关系：**
```bash
# .env.development
VITE_PROXY=[["/api","http://localhost:3000"]]
VITE_GLOB_API_URL_PREFIX=/api
```

**实际请求流程：**
1. 代码中请求：`/api/login`
2. 浏览器 Network 显示：`http://localhost:3100/api/login`（3100 为项目端口）
3. Vite 代理匹配：`/api` → `http://localhost:3000`
4. 实际后端请求：`http://localhost:3000/login`

**注意：** 浏览器控制台显示的 URL 不会改变，但实际请求已通过代理转发。

### 3. 生产环境配置

生产环境接口地址在项目根目录的 `.env.production` 文件中配置。

**配置项：**
```bash
# 生产环境接口地址前缀
VITE_PROXY_API_URL_PREFIX=/api
```

**跨域处理：**
生产环境如果出现跨域问题，需要使用：
- Nginx 反向代理配置
- 后端开启 CORS 支持

### 4. MOCK 数据配置

开发环境可以使用内置的 MOCK 数据，修改 `.env.development`：

```bash
# 是否开启mock数据，关闭时需要自行对接后台接口
VITE_USE_MOCK = true
```

**使用场景：**
- 后端接口服务地址不可访问或不存在时
- 框架已内置从登录到退出的完整用户 Mock 数据
