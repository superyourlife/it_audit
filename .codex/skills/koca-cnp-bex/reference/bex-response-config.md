---
name: bex-response-config
description: Bex 响应参数配置说明。包含字段翻译、数据脱敏、格式化等配置项。
---

## Bex 响应参数配置

### 基本配置

**响应参数配置示例：**

```xml
<java-bex method="test" bean="testService" name="测试" api="test">
    <response strict="true">
        <param code="userId" name="用户ID" alias="userId"/>
        <param code="userName" name="用户名" alias="userName"/>
    </response>
</java-bex>
```

**配置项说明：**

| 配置项 | 说明 |
|--------|------|
| strict | 是否严格按配置输出（未配置的不输出），默认 false |
| code | 内部字段名称 |
| name | 字段中文名 |
| alias | 外部字段名称 |
| type | 字段类型 |
| dict | 字典名称（需实现 DictTranslateProvider） |
| cache | 缓存翻译（需实现 CacheTranslateProvider） |
| from | 取值来源（session/request） |
| source | 取值键 |
| format | 格式化（字符串、日期、数字） |
| handler | 响应处理器（BexResultHandler 实现） |
| mask-rule | 脱敏规则 |
| default-val | 默认值 |
| scale | 参数缩放比例 |
| transfer-target | 字段翻译新增的字段名称 |

### 数据脱敏

Bex 内置多种脱敏规则，可通过 `mask-rule` 配置使用。

**内置脱敏规则：**

| 规则名 | 说明 | 示例 |
|--------|------|------|
| bank-card | 银行卡号 | 6222600**********1234 |
| bank-link-account | 银行联行号 | 12******** |
| chinese-name | 中文名 | 李** |
| email | 电子邮箱 | g**@163.com |
| id-card | 身份证 | 461002********1648 |
| mobile | 手机号 | 138******1234 |
| telephone | 固定电话 | ****1234 |

**配置示例：**

```xml
<java-bex method="maskMethod" bean="testService" name="脱敏测试" api="mask">
    <response strict="true">
        <param code="bankCard" name="银行卡号" alias="bankCard" mask-rule="bank-card"/>
        <param code="idCard" name="身份证" alias="idCard" mask-rule="id-card"/>
        <param code="mobile" name="手机号" alias="mobile" mask-rule="mobile"/>
        <param code="chineseName" name="姓名" alias="chineseName" mask-rule="chinese-name"/>
        <param code="email" name="邮箱" alias="email" mask-rule="email"/>
    </response>
</java-bex>
```

**自定义脱敏规则：**

实现 `MaskHandler` 接口：

```java
package com.szkingdom.sample.handler;

import com.szkingdom.koca.bex.support.MaskHandler;

public class CustomMaskHandler implements MaskHandler {

    @Override
    public Object mask(Object value) {
        if (value == null) {
            return null;
        }
        String str = value.toString();
        // 自定义脱敏逻辑
        return str.substring(0, 1) + "****";
    }

    @Override
    public String getName() {
        return "custom-mask";
    }
}
```

**配置使用：**

```xml
<param code="custom" name="自定义" alias="custom" mask-rule="custom-mask"/>
```

### 响应处理器

实现 `BexResultHandler` 接口自定义响应处理：

```java
package com.szkingdom.sample.handler;

import com.szkingdom.koca.bex.config.entity.Bex;
import com.szkingdom.koca.bex.config.entity.ResponseParam;
import com.szkingdom.koca.bex.support.BexResultHandler;
import java.util.Map;

public class ResultAliasHandler implements BexResultHandler {

    @Override
    public void handle(Bex bex, ResponseParam config, String resultKey,
                       Object fieldVal, Map originRowData, Map enhancedRowData) {
        // 自定义处理逻辑
        if (fieldVal != null) {
            enhancedRowData.put(resultKey + "_suffix", fieldVal);
        }
    }

    @Override
    public String getName() {
        return "ResultAliasHandler";
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
```

**配置使用：**

```xml
<java-bex method="handlerTest" bean="testService" name="测试" api="handler">
    <response>
        <param code="data" name="数据" alias="data" handler="ResultAliasHandler"/>
    </response>
</java-bex>
```

### 字段翻译

实现 `DictTranslateProvider` 和 `CacheTranslateProvider` 接口：

```java
package com.szkingdom.sample.provider;

import com.szkingdom.koca.bex.support.CacheTranslateProvider;
import com.szkingdom.koca.bex.support.DictTranslateProvider;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class UserDictProvider implements DictTranslateProvider, CacheTranslateProvider {

    @Override
    public Map<String, String> translate(String dictName, Object... keys) {
        Map<String, String> result = new HashMap<>();
        for (Object key : keys) {
            String keyStr = key.toString();
            if ("userType".equals(dictName)) {
                if ("1".equals(keyStr)) {
                    result.put(keyStr, "管理员");
                } else if ("2".equals(keyStr)) {
                    result.put(keyStr, "普通用户");
                }
            }
        }
        return result;
    }

    @Override
    public String getName() {
        return "UserDictProvider";
    }
}
```

**配置使用：**

```xml
<java-bex method="dictTest" bean="testService" name="测试" api="dict">
    <response>
        <param code="userType" name="用户类型" alias="userType" dict="userType"/>
    </response>
</java-bex>
```

### 格式化配置

**日期格式化：**

```xml
<param code="createTime" name="创建时间" alias="createTime" format="yyyy-MM-dd HH:mm:ss"/>
```

**数字格式化：**

```xml
<param code="amount" name="金额" alias="amount" format="#,##0.00"/>
```

**字符串格式化：**

```xml
<param code="code" name="编码" alias="code" format="%06d"/>
```

### 简化配置

当 Java 方法返回类型明确时，可省略 response 配置：

```xml
<!-- 无 response 配置，自动根据方法返回类型处理 -->
<java-bex method="simple" bean="testService" name="简化测试" api="simple">
</java-bex>
```

```java
// 返回单个对象
public User simple() {
    return new User("001", "admin");
}

// 返回列表
public List<User> getList() {
    return Arrays.asList(new User("001", "admin"));
}
```
