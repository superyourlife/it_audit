---
name: thinjar-basic
description: KOCA ThinJar 基础概念，涵盖 ThinJar 与 FatJar 的区别和 KOCA 加载策略。
---

## ThinJar 基础

### ThinJar 与 FatJar

- **FatJar**：所有依赖包打包到一个 jar 包中，体积大，每次更新需重新发布整个包
- **ThinJar**：依赖包外置，主程序体积小，支持增量升级

### KOCA ThinJar 方案

KOCA ThinJar 对标 `spring-boot-loader`，扩展 `spring-boot-maven-plugin` 打包和启动策略。

**核心特性**：
- 依赖包全部放在 jar 包外部
- 保证 IDE、FatJar、ThinJar 启动策略和 Runtime 环境一致
- 支持文件级别的增量升级

### 加载策略

**关键点**：
1. 自定义 Launcher 继承 JarLauncher，加载位置从 jar 包内部替换为外部
2. jar 包加载顺序依赖索引文件，而非文件系统默认顺序
3. 使用 `spring-boot-maven-plugin` 打包时，用自定义 Launcher 替换默认 Launcher

### Koca-Thin-Classpath

在 MANIFEST.MF 文件中生成的依赖索引：

```text
Koca-Thin-Classpath: /Users/admin/.m2/repository/.../koca-core-2.5.0-RELEASE.jar:.../spring-context-5.2.9.RELEASE.jar:...
```

- 每个jar包路径用 `:` 分隔（Windows 用 `;`）
- 启动时按此顺序加载外部依赖包
- 若找不到该索引，则使用文件系统默认顺序加载

### 与其他方案对比

| 方案 | 问题 |
|------|------|
| maven-assembly + java -cp | jar包加载顺序与文件系统相关，与fatjar不一致 |
| PropertiesLauncher | 同上，root classpath不一致 |
| spring-boot-thin-launcher | 实验性质，root classpath不一致 |
| KOCA ThinJar | 保证与fatjar启动策略一致，仅lib包在外部 |
