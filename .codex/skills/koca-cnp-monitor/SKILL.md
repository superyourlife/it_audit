---
name: koca-cnp-monitor
description: 必须使用于KOCA微服务应用的服务监控和链路追踪任务. 强烈建议在需要性能监控、故障排查、调用链分析时加载. 包含服务指标采集(Metrics)和分布式链路追踪(Tracing)两大功能. 适用于基于Spring Cloud的微服务架构,不支持单体应用. 必须配置prometheus端点以暴露监控指标.
---

KOCA服务监控组件提供完整的可观测性解决方案,包含服务指标采集(koca-metrics)和分布式链路追踪(koca-cloud-tracing)两大核心功能。koca-metrics基于spring-boot-actuator和micrometer-registry-prometheus扩展,提供HTTP流量监控和数据库连接池监控;koca-cloud-tracing基于spring-cloud-sleuth和zipkin扩展,支持Web、消息队列、Redis、数据库、ES等多种组件的链路追踪。

### 服务指标采集(Metrics)
- [如何引入koca-metrics依赖并配置prometheus端点] → See [metrics-basic](reference/metrics-basic.md)
- [如何自定义Counter/Gauge/Histogram/Summary指标] → See [metrics-custom](reference/metrics-custom.md)
- [如何监控数据库连接池状态] → See [metrics-datasource](reference/metrics-datasource.md)

### 链路追踪(Tracing)
- [如何配置Web服务链路追踪和结果解析策略] → See [tracing-web](reference/tracing-web.md)
- [如何配置消息队列/Redis/数据库/ES链路追踪] → See [tracing-components](reference/tracing-components.md)
- [如何实现业务层方法链路埋点] → See [tracing-biz](reference/tracing-biz.md)
- [如何使用@NewSpan/Tracer进行手动埋点] → See [tracing-manual](reference/tracing-manual.md)
- [如何配置链路日志采集和轻量化HTTP上报] → See [tracing-collection](reference/tracing-collection.md)
