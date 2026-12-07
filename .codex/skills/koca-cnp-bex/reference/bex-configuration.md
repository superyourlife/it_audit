---
name: bex-configuration
description: Bex 全局配置说明。包含开关、扫描路径、URL 前缀等配置项。
---

## Bex 全局配置

### 重要注意事项

::: warning
- **所有 Bex 接口都是 POST 类型**
- **使用 spring-boot-devtools 热部署会导致 Bex 功能运行异常，开发时请避免使用**
:::

### 系统配置

```yaml
koca:
  bex:
    enabled: true                                      # Bex 开关，默认 true
    bex-path: classpath*:/bex/*-bex.xml               # XML 扫描路径，默认扫描 resources 下所有 -bex.xml
    web:
      api:
        path: /api                                    # REST 接口 URL 前缀，默认 /api
        multi-path: /multiapi                         # 聚合接口 URL 前缀，默认 /multiapi
        manage-path: /fsapi                           # 管理接口额外前缀，默认 /fsapi
```

**配置说明：**

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| enabled | Bex 功能开关 | true |
| bex-path | Bex XML 文件扫描路径，支持多路径逗号分隔 | classpath*:/bex/*-bex.xml |
| web.api.path | 单 Bex 接口 URL 前缀 | /api |
| web.api.multi-path | 聚合 Bex 接口 URL 前缀 | /multiapi |
| web.api.manage-path | 管理接口额外前缀 | /fsapi |

### 参数配置

```yaml
koca:
  bex:
    param:
      allow-empty-string: false    # 允许接收空字符串，默认 true
      chinese-length: 2            # 每个中文字符所占长度，默认 2
      auto-trim: true              # 自动去除字符串前后空格，默认 false
      key-required: true           # 必输项校验 key 是否传递（C 版本规范），默认 false
```

**配置说明：**

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| allow-empty-string | false 时空字符串等价于 null | true |
| chinese-length | 中文占用的长度计算倍数 | 2 |
| auto-trim | 自动 trim 字符串前后空格 | false |
| key-required | true 时校验参数 key 是否传递 | false |

### Swagger 配置

```yaml
koca:
  bex:
    swagger:
      enabled: true               # Swagger 文档开关，默认 true
```

### DTD 格式约束（可选）

在 XML 文件头部引入 DTD 约束，可获得标签提示和校验：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE bexs PUBLIC "-//koca-bex//DTD bexs" "koca-bex.dtd" >
<bexs>
    <!-- 配置内容 -->
</bexs>
```

**IDE 配置（IntelliJ IDEA）：**

1. 点击 XML 中的 `koca-bex.dtd`
2. 右键选择 "Show Context Actions" → "Manually setup external resource"
3. 设置 URI 为 `koca-bex.dtd`，指向 `koca-bex` 包内的同名 DTD 文件

### 多版本号配置

Bex 支持同一 API 的多版本配置，默认调用最新版本。

**访问规则：**

- `/api/{apiCode}` - 调用最新版本
- `/api/{version}/{apiCode}` - 调用指定版本

**约定：** 版本号使用数字格式，如 `1.0`、`1.1`、`2.0`

**配置示例：**

```xml
<bexs>
    <!-- 版本 1.0 -->
    <java-bex api="getUser" version="1.0" method="getUserV1" bean="userService" name="获取用户V1">
    </java-bex>

    <!-- 版本 2.0 -->
    <java-bex api="getUser" version="2.0" method="getUserV2" bean="userService" name="获取用户V2">
    </java-bex>
</bexs>
```

### API 类型前缀区分

通过 `apiType` 限制 Bex 只能通过特定前缀访问。

**注解方式：**

```java
@BexClass(apiType = "api")      // 只能通过 /api 访问
@Service
public class ApiBexService {
    @BexMethod(api = "test", name = "测试")
    public Result<String> test() {
        return new Result<>("OK");
    }
}

@BexClass(apiType = "fsapi")    // 只能通过 /fsapi 访问
@Service
public class FsapiBexService {
    @BexMethod(api = "test", name = "测试")
    public Result<String> test() {
        return new Result<>("OK");
    }
}

@BexClass(apiType = "00")       // 可通过 /api 和 /fsapi 访问
@Service
public class AllBexService {
    @BexMethod(api = "test", name = "测试")
    public Result<String> test() {
        return new Result<>("OK");
    }
}
```

**XML 方式：**

```xml
<bexs>
    <!-- 只能通过 /api 访问 -->
    <java-bex apiType="api" method="test" bean="testService" name="测试" api="test">
    </java-bex>

    <!-- 只能通过 /fsapi 访问 -->
    <java-bex apiType="fsapi" method="test" bean="testService" name="测试" api="test">
    </java-bex>

    <!-- 可通过 /api 和 /fsapi 访问 -->
    <java-bex apiType="00" method="test" bean="testService" name="测试" api="test">
    </java-bex>
</bexs>
```

### 获取 Bex 配置

使用 `BexConfigurer` 在代码中获取 Bex 配置信息：

```java
import com.szkingdom.koca.bex.config.BexConfigurer;
import com.szkingdom.koca.bex.config.entity.Bex;

// 根据 api 编号获取最新版本的 bex
Bex bex = BexConfigurer.getBexByApi("getUser");

// 根据 api 编号和版本号获取 bex
Bex bex = BexConfigurer.getBexByApi("getUser", "2.0");

// 根据 bex id 获取最新版本号的 bex
Bex bex = BexConfigurer.getBexById("getUser");

// 根据 bex id 和版本号获取 bex
Bex bex = BexConfigurer.getBexById("getUser", "2.0");

// 根据 api 获取所有版本的 bex 集合
Map<String, Bex> bexMap = BexConfigurer.getBexMapByApi("getUser");

// 根据 id 获取所有版本的 bex 集合
Map<String, Bex> bexMap = BexConfigurer.getBexMapById("getUser");

// 获取所有 bex，都取最新版本
Map<String, Bex> allBex = BexConfigurer.getAllBex();
```

**API 说明：**

| 方法 | 说明 |
|------|------|
| getBexByApi(String api) | 根据 api 编号获取最新版本的 bex |
| getBexByApi(String api, String version) | 根据 api 编号和版本号获取 bex |
| getBexById(String id) | 根据 bex id 获取最新版本号的 bex |
| getBexById(String id, String version) | 根据 bex id 和版本号获取 bex |
| getBexMapByApi(String api) | 根据 api 获取所有版本的 bex 集合 |
| getBexMapById(String id) | 根据 id 获取所有版本的 bex 集合 |
| getAllBex() | 获取所有 bex（最新版本） |

**导入包：**

```java
import com.szkingdom.koca.bex.config.BexConfigurer;
import com.szkingdom.koca.bex.config.entity.Bex;
```
