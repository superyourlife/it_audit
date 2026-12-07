---
name: koca-template-auth
description: MUST be used for KOCA TEMPLATE Vue3 authentication tasks. Covers JWT token authentication, login-free configuration, SSO single sign-on, and login page customization. ALWAYS use JWT_TOKEN_ENABLE for JWT authentication, LOGIN_CHECK for login-free systems, and SSO_ENABLE for SSO-only systems.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE 身份认证最佳实践、JWT 认证配置、免登设置、SSO 单点登录和登录页自定义方法。

### JWT Token 认证
- 如何启用 JWT 认证？JWT token 的自动处理机制是什么？ → See [koca-jwt-token](references/koca-jwt-token.md)
- 如何自定义 JWT token 的处理逻辑？如何通过适配器定制化开发？ → See [koca-jwt-token](references/koca-jwt-token.md)
- JWT 工具函数有哪些？如何使用 getJWT、setJWT、removeJWT？ → See [koca-jwt-token](references/koca-jwt-token.md)

### 免登配置
- 如何配置系统免登？如何取消需要认证的 API 请求？ → See [koca-login-check](references/koca-login-check.md)
- 如何配置单个路由页面免登？如何使用 ignoreAuth 参数？ → See [koca-login-check](references/koca-login-check.md)
- 系统免登时如何配置静态路由？如何生成菜单和路由？ → See [koca-login-check](references/koca-login-check.md)

### SSO 单点登录
- 如何通过路由参数实现 SSO 单点登录？如何实现 sso-login 页面逻辑？ → See [koca-sso](references/koca-sso.md)
- 如何通过系统配置实现 SSO 单点登录？如何设置 SSO_ENABLE？ → See [koca-sso](references/koca-sso.md)
- 如何自定义 SSO 路由？如何修改 sso-login 和 sso-logout 的路由路径？ → See [koca-sso](references/koca-sso.md)
- SSO 单点登录的前置条件是什么？为什么必须先启用 JWT_TOKEN_ENABLE？ → See [koca-sso](references/koca-sso.md)

### 登录页配置
- 如何配置登录页的显示选项？如何显示或隐藏忘记密码、手机号登录等功能？ → See [koca-login-config](references/koca-login-config.md)
- 如何重载登录页组件？如何完全自定义登录页的外观和行为？ → See [koca-login-config](references/koca-login-config.md)
- 登录页配置和组件重载有什么区别？如何选择使用哪种方式？ → See [koca-login-config](references/koca-login-config.md)
