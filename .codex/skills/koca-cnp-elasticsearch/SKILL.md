---
name: koca-cnp-elasticsearch
description: 必须使用于 KOCA 后端框架的 Elasticsearch 查询开发任务。始终 使用 koca-elasticsearch 组件进行 ES 操作，基于 Mybatis 思想简化 ES 查询开发。包含 Mapper 接口定义、XML 映射文件配置、客户端连接配置等功能。适用于基于 KOCA 框架的 Spring Boot 微服务与 Elasticsearch 7.x 交互场景。必须遵守 ES Mapper 配置规范 除非 使用原生 REST Client。
---

KOCA Elasticsearch Mapper 提供 KOCA 后端框架与 Elasticsearch 交互的完整开发指南，借鉴 Mybatis 思想降低学习成本，增强可读性，简化参数序列化和结果反序列化过程。

### ES 客户端配置
- 如何配置 ES 客户端连接参数（节点、认证、超时） → See [es-client-config](reference/es-client-config.md)

### Mapper 接口开发
- 如何定义 ES Mapper 接口（@EsMapper、@EsParam） → See [es-mapper-interface](reference/es-mapper-interface.md)

### XML 映射文件
- 如何编写 ES Mapper XML 映射文件（url、params、query） → See [es-mapper-xml](reference/es-mapper-xml.md)
