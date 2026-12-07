---
name: thinjar-startup
description: KOCA ThinJar 启动方式和包结构，涵盖启动命令、目录结构和增量升级。
---

## ThinJar 启动与包结构

### 包结构

```shell
.
├── bin                          # 脚本目录
│   ├── shutdown.bat             # windows停止脚本
│   ├── shutdown.sh              # unix停止脚本
│   ├── startup_thin.bat         # thin包windows启动脚本
│   ├── startup_thin.sh          # thin包unix启动脚本
│   └── upgrade_thin.sh          # thin包升级脚本
├── conf                         # 配置目录
│   ├── application.yml
│   ├── banner.txt
│   └── logback-spring.xml
└── lib                          # 依赖包目录
    ├── bootapp                  # 应用依赖包分类
    ├── koca                     # KOCA框架依赖
    ├── others                   # 其他依赖
    └── spring                   # Spring相关依赖
```

### 启动方式

通过 `-Dthin.lib.path` 参数指定外部依赖包路径：

```bash
# Unix
java -Dthin.lib.path=/path/to/lib -jar your-app-bootapp.jar

# Windows
java -Dthin.lib.path=D:\path\to\lib -jar your-app-bootapp.jar
```

**启动脚本示例**（startup_thin.sh）：
```bash
#!/bin/bash
APP_HOME=$(cd "$(dirname "$0")/.."; pwd)
java -Dthin.lib.path=$APP_HOME/lib -jar $APP_HOME/lib/bootapp/your-app-bootapp.jar
```

### 启动流程

1. KocaThinJarLauncher 读取 `-Dthin.lib.path` 参数
2. 扫描指定目录下的所有 jar/zip 文件
3. 读取 MANIFEST.MF 中 `Koca-Thin-Classpath` 获取加载顺序
4. 按索引顺序加载依赖包，与 bootapp 使用同一个 ClassLoader
5. 若找不到索引，则使用文件系统默认顺序

### 增量升级

基于 ThinJar 方式可实现文件级别的增量升级：

**升级原理**：
- 每次升级通过脚本比对文件是否更改（包括删除和新增）
- 只对有变更的文件做升级操作
- 其他文件不变，减少变更范围

**升级方式**：
- 直接使用增量包升级
- 通过 `upgrade_thin.sh` 脚本执行

### 停止应用

```bash
# Unix
./shutdown.sh

# Windows
shutdown.bat
```

### 注意事项

- 确保 `thin.lib.path` 指向正确的 lib 目录
- lib 目录必须存在且为目录
- 若 classpath 索引中某些 jar 在 lib 目录中不存在会有警告
