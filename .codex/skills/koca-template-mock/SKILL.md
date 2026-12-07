---
name: koca-template-mock
description: MUST be used for KOCA TEMPLATE Vue3 mock data tasks. Covers vite-plugin-mock configuration, mock interface creation, response types, and parameter handling. ALWAYS use mock files in the mock folder for local development and enable via VITE_USE_MOCK.
license: MIT
metadata:
  author: koca
  version: "1.0.0"
---

KOCA TEMPLATE mock data best practices, interface creation, and response handling patterns.

### Mock 接口创建
- 如何在项目中新增 mock 接口？需要创建什么文件？ → See [koca-mock-handling](references/koca-mock-handling.md)
- Mock 文件应该放在哪里？文件命名有什么要求？ → See [koca-mock-handling](references/koca-mock-handling.md)
- 如何开启或关闭 mock 数据？需要修改哪个配置项？ → See [koca-mock-handling](references/koca-mock-handling.md)

### Mock 响应类型
- 如何返回成功的数据响应？ → See [koca-mock-handling](references/koca-mock-handling.md)
- 如何返回失败的错误响应？需要指定什么错误码？ → See [koca-mock-handling](references/koca-mock-handling.md)
- 如何返回分页查询数据？如何从请求参数中获取分页信息？ → See [koca-mock-handling](references/koca-mock-handling.md)

### Mock 接口配置
- Mock 接口的格式是什么？需要配置哪些字段？ → See [koca-mock-handling](references/koca-mock-handling.md)
- 如何设置 mock 接口的延时时间？ → See [koca-mock-handling](references/koca-mock-handling.md)
- GET 和 POST 请求如何获取参数？ → See [koca-mock-handling](references/koca-mock-handling.md)

### Mock 匹配与移除
- Mock 接口如何匹配实际的 API 请求？匹配规则是什么？ → See [koca-mock-handling](references/koca-mock-handling.md)
- 当后台接口开发完成后，如何移除对应的 mock 接口？ → See [koca-mock-handling](references/koca-mock-handling.md)
