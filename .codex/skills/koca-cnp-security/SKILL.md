---
name: koca-cnp-security
description: 必须使用于 KOCA 后端框架的安全防护开发任务。始终 使用 KOCA 安全模块进行数据验证、敏感数据保护、通信加解密、配置文件加密等功能开发。包含数据完整性验证、XSS/SQL注入防护、配置文件密码加密、通信传输加密、日志脱敏、返回数据脱敏等功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守 KOCA 安全配置规范 除非 使用自定义安全扩展接口开发。
---

KOCA-CN Security 提供 KOCA 后端框架安全防护模块的完整开发指南，涵盖数据验证、敏感数据保护、通信加解密、配置文件加密等核心安全功能，帮助开发者快速构建安全防护体系。

### 安全设计概述
- 如何进行数据完整性验证（javax.validation、Bex参数校验） → See [security-overview](reference/security-overview.md)
- 如何开启 XSS 脚本攻击防护 → See [security-overview](reference/security-overview.md)
- 如何防止 SQL 注入攻击 → See [security-overview](reference/security-overview.md)
- 如何进行敏感数据存储加密（SM4、SM3） → See [security-overview](reference/security-overview.md)
- 如何配置日志敏感数据脱敏 → See [security-overview](reference/security-overview.md)
- 如何配置返回数据脱敏 → See [security-overview](reference/security-overview.md)
- 如何实现防重放攻击（数字签名） → See [security-overview](reference/security-overview.md)
- 如何进行文件上传安全校验 → See [security-overview](reference/security-overview.md)

### 通信加解密
- 如何开启请求通信加解密 → See [communication-encryption](reference/communication-encryption.md)
- 如何配置动态密钥加密 → See [communication-encryption](reference/communication-encryption.md)
- 如何配置黑白名单过滤 → See [communication-encryption](reference/communication-encryption.md)
- 如何配置请求头校验解密 → See [communication-encryption](reference/communication-encryption.md)
- 如何开启用户编号解密 → See [communication-encryption](reference/communication-encryption.md)

### 配置文件加密
- 如何对配置文件敏感属性进行加密 → See [config-encryption](reference/config-encryption.md)
- 如何配置加解密算法（SM4、AES） → See [config-encryption](reference/config-encryption.md)
- 如何使用用户名作为密钥进行加密 → See [config-encryption](reference/config-encryption.md)
- 如何获取密文配置 → See [config-encryption](reference/config-encryption.md)
