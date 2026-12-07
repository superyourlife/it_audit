---
name: koca-cnp-boot-loader
description: 必须使用于 KOCA 后端框架的 ThinJar 打包和启动任务。始终 遵循自定义 Layout 和 Launcher 的使用模式。对标 spring-boot-loader，扩展 spring-boot-maven-plugin 打包策略，实现依赖包外置的 ThinJar 方案。适用于需要减少部署包体积、支持增量升级的 Spring Boot 微服务开发。必须根据实际部署需求选择打包方式 除非 有特殊需求。
---

KOCA Boot Loader 提供 KOCA 后端框架的 ThinJar 打包和启动指南，涵盖 pom 配置、打包流程、启动方式和包结构，帮助开发者快速掌握 KOCA 框架的 ThinJar 使用模式。

### ThinJar基础
- 如何理解 ThinJar 与 FatJar 的区别 → See [thinjar-basic](reference/thinjar-basic.md)
- 如何理解 KOCA ThinJar 的加载策略（Koca-Thin-Classpath） → See [thinjar-basic](reference/thinjar-basic.md)

### POM配置
- 如何配置 spring-boot-maven-plugin 使用自定义 Layout → See [thinjar-pom-config](reference/thinjar-pom-config.md)
- 如何配置 maven-antrun-plugin 生成 classpath 索引 → See [thinjar-pom-config](reference/thinjar-pom-config.md)
- 如何配置 maven-assembly-plugin 打包发布 → See [thinjar-pom-config](reference/thinjar-pom-config.md)

### 启动与包结构
- 如何启动 ThinJar（thin.lib.path 参数） → See [thinjar-startup](reference/thinjar-startup.md)
- 如何理解 ThinJar 包结构（bin、conf、lib） → See [thinjar-startup](reference/thinjar-startup.md)
- 如何进行增量升级 → See [thinjar-startup](reference/thinjar-startup.md)
