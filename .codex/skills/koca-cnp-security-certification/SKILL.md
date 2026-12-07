---
name: koca-cnp-security-certification
description: 必须使用于 KOCA 后端框架的安全认证开发任务。始终 使用 koca-auth 模块构建统一登录和授权功能，支持 session 和 token 两种模式。包含多种认证方式（账号密码、手机验证码、企业微信、社会化登录）、OAuth2 授权、SSO 单点登录、第三方应用接口授权、API 权限校验、在线用户管理、验证码、CSRF/XSS 防护、获取当前登录用户信息等功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守 KOCA 安全认证配置规范 除非 使用自定义扩展接口开发。
---

KOCA-CN Security Certification 提供 KOCA 后端框架安全认证模块（koca-auth）的完整开发指南，基于 Spring Security 和 Spring Security OAuth2 开发，涵盖认证配置、登录开发、权限控制、OAuth2 授权、单点登录、第三方应用对接等核心功能，帮助开发者快速构建安全认证体系。

### 部署方式与依赖
- 如何根据部署场景引入正确的安全认证依赖（单体、网关认证、认证中心） → See [auth-deployment](reference/auth-deployment.md)
- 如何配置微服务集群的 session 共享（redis/hazelcast） → See [auth-deployment](reference/auth-deployment.md)
- 如何在普通服务中获取当前登录用户信息 → See [auth-deployment](reference/auth-deployment.md)

### 认证配置
- 如何配置 session 和 token 两种认证模式 → See [auth-configuration](reference/auth-configuration.md)
- 如何配置登录策略（remote/koca/basic） → See [auth-configuration](reference/auth-configuration.md)
- 如何配置随机码和验证码功能 → See [auth-configuration](reference/auth-configuration.md)
- 如何配置 token 存储策略（memory/redis/zookeeper/hazelcast） → See [auth-configuration](reference/auth-configuration.md)
- 如何配置社会化登录（企业微信、微信、微博、QQ） → See [auth-configuration](reference/auth-configuration.md)

### 登录开发
- 如何实现用户名密码登录（默认实现和自定义扩展） → See [auth-login](reference/auth-login.md)
- 如何开发手机验证码登录和手机密码登录 → See [auth-login](reference/auth-login.md)
- 如何开发自定义登录模式（Provider、参数解析器） → See [auth-login](reference/auth-login.md)
- 如何自定义登录成功/失败处理逻辑 → See [auth-login](reference/auth-login.md)

### 鉴权与权限控制
- 如何通过配置进行简单的 URL 鉴权 → See [auth-authorization](reference/auth-authorization.md)
- 如何开发自定义 API 权限控制（ApiControlService） → See [auth-authorization](reference/auth-authorization.md)
- 如何处理垂直越权（接口权限校验） → See [auth-authorization](reference/auth-authorization.md)
- 如何处理水平越权（操作用户校验） → See [auth-authorization](reference/auth-authorization.md)

### OAuth2 授权
- 如何配置 OAuth2 授权服务端 → See [auth-oauth2](reference/auth-oauth2.md)
- 如何配置 OAuth2 资源客户端 → See [auth-oauth2](reference/auth-oauth2.md)
- 如何使用授权码模式获取 token → See [auth-oauth2](reference/auth-oauth2.md)
- 如何使用资源拥有者凭据模式和客户端凭据模式 → See [auth-oauth2](reference/auth-oauth2.md)
- 如何自定义 OAuth2 登录校验逻辑 → See [auth-oauth2](reference/auth-oauth2.md)

### 单点登录 SSO
- 如何配置 SSO 认证服务端 → See [auth-sso](reference/auth-sso.md)
- 如何配置 SSO 客户端接入认证中心 → See [auth-sso](reference/auth-sso.md)

### 第三方应用授权
- 如何实现第三方应用接口授权（签名认证） → See [auth-third-party](reference/auth-third-party.md)
- 如何使用第三方应用授权客户端访问接口 → See [auth-third-party](reference/auth-third-party.md)
- 如何对接第三方统一登录平台（CAS/AWS/URL跳转） → See [auth-third-party](reference/auth-third-party.md)

### 企业微信对接
- 如何配置企业微信对接（corpId、agentId、appSecret） → See [auth-wechat](reference/auth-wechat.md)
- 如何实现企业微信扫码登录（获取code、回调处理） → See [auth-wechat](reference/auth-wechat.md)
- 如何实现 AccessToken 持久化（AccessTokenService） → See [auth-wechat](reference/auth-wechat.md)
- 如何发送企业微信消息（文本、文本卡片） → See [auth-wechat](reference/auth-wechat.md)

### 高级功能
- 如何统计在线用户和踢人下线 → See [auth-advanced](reference/auth-advanced.md)
- 如何开发找回密码功能 → See [auth-advanced](reference/auth-advanced.md)
- 如何使用图片验证码和滑块验证码 → See [auth-advanced](reference/auth-advanced.md)
- 如何开启 CSRF 防御 → See [auth-advanced](reference/auth-advanced.md)
- 如何开启 XSS 脚本攻击防护 → See [auth-advanced](reference/auth-advanced.md)
- 如何配置 RememberMe 记住我功能 → See [auth-advanced](reference/auth-advanced.md)
- 如何配置 Session 租户管理 → See [auth-advanced](reference/auth-advanced.md)
