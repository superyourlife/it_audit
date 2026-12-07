---
name: jni-directory-loading
description: JNI 目录结构与加载优先级。约定本地库文件目录组织方式和加载顺序。
---

## JNI 目录结构与加载

### 目录结构约定

在 yml 配置文件同级目录下，按系统和架构创建子目录存放对应的本地库文件：

```
|-lib
  |-windows64       # Windows 64位 dll 文件
  |-windows32       # Windows 32位 dll 文件
  |-linux           # Linux x86 so 文件
  |-arm             # ARM 架构 so 文件
```

### 文件放置示例

```
src/main/resources/library/
  |-jni-lib.yml
  |-windows64/
  |  |-jemalloc.dll
  |  |-jsoncpp.dll
  |-linux/
  |  |-libjsoncpp.so
  |  |-libkcps_lbmapi.so
  |-arm/
     |-libjsoncpp.so
     |-libkcps_lbmapi.so
```

### 加载优先级

JNI 文件按以下优先级顺序加载：

| 优先级 | 加载路径 | 说明 |
|--------|----------|------|
| 1 | 指定工作目录 | 配置 `koca.native.work-dir`，需提前配置 `LD_LIBRARY_PATH` 环境变量 |
| 2 | `${user.dir}` | 用户工作空间，即启动 Java 进程时的工作目录 |
| 3 | 从 classpath 复制到 `${user.dir}` | 从 yml 配置文件同级目录复制对应系统的本地库文件到用户工作空间 |

### user.dir 说明

`user.dir` 是 Java 系统属性，表示当前工作目录的路径：
- 命令行启动时：启动命令所在的目录
- IDEA 中启动时：项目根目录，与 `.idea` 文件夹同级

### 加载流程

1. **启动时**：框架搜索所有 `xxx-lib.yml` 命名的配置文件并加载
2. **拷贝**：从配置文件同级目录的子目录中读取文件，拷贝到目标目录
3. **加载**：按配置顺序加载本地库文件
4. **清理**：注册 JVM 退出钩子，程序退出时删除拷贝的文件

### 拷贝机制

- 如果目标目录已存在同名文件，跳过拷贝，直接加载
- JVM 退出时只删除框架拷贝的文件，原本存在的文件不会被删除

**示例**：A 文件原本存在，B 文件是框架拷贝的 → 退出时只删除 B

### Linux 编译注意事项

在 Linux 下使用 gcc 编译 so 文件时，需增加编译选项 `-Wl,--rpath=.`：

```shell
gcc -Wl,--rpath=. -o libxxx_jni.so xxx_jni.c
```

使用 cmake 时：

```cmake
set_target_properties(xxx_jni PROPERTIES LINK_FLAGS "-Wl,--rpath=.")
```

### 系统类型获取工具

使用框架提供的工具类获取当前系统类型和架构类型：

```java
// 获取系统类型和架构类型，用于文件夹命名
// 可用于自定义目录结构时的判断
```
