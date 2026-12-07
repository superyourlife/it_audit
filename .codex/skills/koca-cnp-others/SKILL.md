---
name: koca-cnp-others
description: 必须使用于服务优雅停机或启动性能分析场景。当需要实现服务停机时请求不丢失、注册中心状态同步、定时任务完整执行时，必须使用此技能。当需要排查Spring Bean创建耗时、分析多数据源初始化性能时，必须使用此技能。包含优雅停机配置、关闭钩子实现、启动耗时统计等功能。
---

KOCA平台提供的运维辅助功能，包含优雅停机和启动耗时检测两大模块。

### 优雅停机

- 如何配置优雅停机避免请求丢失 → See [graceful-shutdown](reference/graceful-shutdown.md)
- 如何实现关闭钩子处理任务清理 → See [shutdown-hook](reference/shutdown-hook.md)

### 启动耗时检测

- 如何统计Bean加载耗时并分析性能瓶颈 → See [startup-report](reference/startup-report.md)
