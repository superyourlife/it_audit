---
name: koca-cnp-standard
description: 必须使用于 KOCA 后端框架的标准化开发任务。始终 遵循统一出参格式、异常处理、错误码规范、参数校验和国际化的最佳实践。包含统一协议封装、标准异常体系、错误码枚举、校验注解、多语言支持、加密工具等核心功能。适用于基于 KOCA 框架的 Spring Boot 微服务开发。必须遵守 KOCA 代码规范 除非 有特殊业务需求。
---

KOCA-CN Standard 提供 KOCA 后端框架的标准化开发指南，涵盖统一出参格式、异常处理与错误码、参数校验、国际化和基础工具类等核心规范，帮助开发者快速掌握 KOCA 框架的标准化开发模式。

### 统一出参格式
- 如何使用统一的返回数据格式（Result）封装接口响应 → See [unified-output-format](reference/unified-output-format.md)
- 如何处理分页数据的返回格式（PageListResult） → See [unified-output-format](reference/unified-output-format.md)
- 如何适配 KCXP/KCBP 返回结果集并设置数据列头 → See [unified-output-format](reference/unified-output-format.md)
- 如何实现返回信息的动态自定义 → See [unified-output-format](reference/unified-output-format.md)

### 异常处理与错误码
- 如何定义标准异常类（BaseException、BaseRuntimeException） → See [exception-and-error-codes](reference/exception-and-error-codes.md)
- 如何定义错误码枚举（ResultMessage 接口） → See [exception-and-error-codes](reference/exception-and-error-codes.md)
- 如何在业务中抛出和处理异常 → See [exception-and-error-codes](reference/exception-and-error-codes.md)
- 如何配置自定义异常处理规则（ant 风格匹配） → See [exception-and-error-codes](reference/exception-and-error-codes.md)

### 参数校验
- 如何使用注解进行参数校验（@Validated、@NotBlank、@Size 等） → See [parameter-validation](reference/parameter-validation.md)
- 如何校验复杂对象的各个字段 → See [parameter-validation](reference/parameter-validation.md)
- 如何创建自定义校验注解（如 @Sex） → See [parameter-validation](reference/parameter-validation.md)
- 如何使用分组校验区分新增和修改场景 → See [parameter-validation](reference/parameter-validation.md)

### 国际化
- 如何在日志信息中使用国际化（I18nUtils） → See [internationalization](reference/internationalization.md)
- 如何在错误提示信息中实现多语言化 → See [internationalization](reference/internationalization.md)
- 如何实现数据库数据的多语言化（从表设计） → See [internationalization](reference/internationalization.md)
- 如何准备国际化资源文件和配置 → See [internationalization](reference/internationalization.md)

### 基础工具类
- 如何使用加解密工具（AES、DES、SM2/SM3/SM4、MD5、SHA 等） → See [utility-classes](reference/utility-classes.md)
- 如何使用日期工具（DateUtils）进行日期格式转换 → See [utility-classes](reference/utility-classes.md)
- 如何使用 JSON 工具（JsonUtils）进行对象转换 → See [utility-classes](reference/utility-classes.md)
- 如何使用日志工具（LogUtils）打印日志 → See [utility-classes](reference/utility-classes.md)
- 如何使用对象复制工具（BeanUtils）复制属性 → See [utility-classes](reference/utility-classes.md)
- 如何使用 Web 工具（WebUtils）获取请求信息 → See [utility-classes](reference/utility-classes.md)
