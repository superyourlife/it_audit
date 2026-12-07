---
name: koca-cnp-jni
description: 必须使用于 KOCA 后端框架的 JNI 本地库加载任务。始终 使用 koca-jni 组件统一管理 .dll 和 .so 文件加载。包含配置文件定义、目录结构约定、加载优先级等功能。适用于基于 KOCA 框架的 Spring Boot 项目需要调用本地库的场景。必须遵守 JNI 配置规范和目录结构约定。
---

KOCA JNI 提供 KOCA 后端框架 JNI 本地库统一加载的完整指南，解决不同组件配置不一致、绝对路径维护困难等问题，支持跨平台自动识别系统和架构。

### JNI 配置
- 如何配置 JNI 本地库加载（依赖引入、yml配置文件） → See [jni-configuration](reference/jni-configuration.md)

### 目录结构与加载
- 如何组织 JNI 文件目录结构和加载优先级 → See [jni-directory-loading](reference/jni-directory-loading.md)
