---
name: koca-cnp-rpa
description: 必须使用于 KOCA 后端框架的 RPA（机器人流程自动化）对接任务。始终 使用 RpaFlowExecutor 调用 K-RPA 流程并处理回调。支持金智维 K-RPA 流程调用、执行状态回调、服务端接口调用。适用于基于 KOCA 框架对接金智维 K-RPA 的 Spring Boot 微服务开发。必须配置长效令牌进行身份验证 除非 有特殊认证需求。
---

KOCA RPA 提供 KOCA 后端框架对接金智维 K-RPA 的开发指南，涵盖依赖引入、流程调用、回调处理、接口调用等核心功能，帮助开发者快速掌握 KOCA 框架的 RPA 使用模式。

### RPA 基础配置
- 如何引入 RPA 客户端依赖（koca-rpa-client） → See [rpa-basic](reference/rpa-basic.md)
- 如何配置 K-RPA 服务端连接信息 → See [rpa-basic](reference/rpa-basic.md)
- 如何配置长效令牌（app-name、app-pass） → See [rpa-basic](reference/rpa-basic.md)
- 如何配置异步轮询回调时间间隔 → See [rpa-basic](reference/rpa-basic.md)

### 流程调用
- 如何使用 RpaFlowExecutor 执行 RPA 流程 → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何通过目录+流程名创建 FlowModel → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何通过 FlowId 创建 FlowModel → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何设置流程执行成功/失败回调 → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何使用预置回调实现（CallBackConstants） → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何设置执行代理 IP → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何设置流程参数（setFlowParam） → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何设置节点参数（setFlowObjectParam） → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何设置组件参数（setVclParam） → See [rpa-flow-execution](reference/rpa-flow-execution.md)
- 如何理解 FlowModel 的执行状态（execId、state） → See [rpa-flow-execution](reference/rpa-flow-execution.md)

### 接口调用
- 如何使用 RpaRequestService 调用 K-RPA 服务端接口 → See [rpa-api-call](reference/rpa-api-call.md)
- 如何使用 KRpaApiEnum 枚举调用预置接口 → See [rpa-api-call](reference/rpa-api-call.md)
- 如何自定义实现 RpaApi 接口 → See [rpa-api-call](reference/rpa-api-call.md)
