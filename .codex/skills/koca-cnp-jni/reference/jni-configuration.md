---
name: jni-configuration
description: JNI 配置。引入依赖、定义 yml 配置文件配置本地库加载。
---

## JNI 配置

koca-jni 组件提供统一的 JNI 本地库加载方式，解决不同场景 JNI 加载方式不统一、配置中使用绝对路径导致的维护困难问题。

### Maven 依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-jni</artifactId>
</dependency>
```

### 配置文件

在 `src/main/resources/` 任意目录下添加 yml 配置文件，**文件名必须以 `-lib.yml` 结尾**。

例如：`jni-lib.yml`

```yaml
# 注意：加载文件的顺序需按照原来依赖的各项文件的顺序来填写
windows64:
  - "jemalloc.dll"
  - "jsoncpp.dll"
windows32:
  - "jemalloc.dll"
  - "jsoncpp.dll"
linux:
  - "libjsoncpp.so"
  - "libkcps_lbmapi.so"
linuxRuntime:  # linux下需要在运行时加载的文件
  - "libhare_socket.so"
arm:
  - "libjsoncpp.so"
  - "libkcps_lbmapi.so"
armRuntime:    # arm下需要在运行时加载的文件
  - "libhare_socket.so"
```

### 配置项说明

| 配置项 | 说明 |
|--------|------|
| windows64 | Windows 64位系统加载的 dll 文件列表 |
| windows32 | Windows 32位系统加载的 dll 文件列表 |
| linux | Linux x86 系统加载的 so 文件列表 |
| linuxRuntime | Linux 系统运行时加载的 so 文件 |
| arm | ARM 架构 Linux 加载的 so 文件列表 |
| armRuntime | ARM 架构运行时加载的 so 文件 |

### 加载顺序

文件会按照配置列表的**顺序**进行加载，确保有依赖关系的本地库按正确顺序加载。

### 运行时加载

带有 `Runtime` 后缀的配置项（如 `linuxRuntime`、`armRuntime`）用于标记需要在运行时加载的文件，与启动时加载的文件区分。

### 工作目录配置

可配置指定的工作目录：

```yaml
koca:
  native:
    work-dir: /path/to/native/libs
```

需要提前将文件拷贝到对应目录，并配置 `LD_LIBRARY_PATH` 环境变量。

### Native 方法定义示例

```java
public class KcpsFrame {

    public static native int KcpsFrameInit(byte[] szConfig);

    public static native void KcpsFrameExecute(int nThreadIdx, byte[] jsonParam, KcpsFrameValue Result);

    public static native void KcpsFrameWriteLog(int nFuncId, int nLogLevel, byte[] szLogMsg);

    public static native void KcpsFrameExit();

}
```
