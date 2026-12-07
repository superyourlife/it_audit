---
name: sql-transformer
description: 生成SQL条件的接口实现。此接口为可选实现，对应拦截器工作流程步骤③，用于将权限数据转换为SQL条件字符串。
---

## 接口说明

**包名：** `com.szkingdom.koca.base.data.permission.transform`

**接口：** `SqlTransformer`

**此接口为可选实现**，拦截器模块中有默认实现。

## 接口方法

### 策略方法

```java
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;

ResourceCode getResourceCode();
```

- **返回值：** 资源标识，拦截器根据此标识将对应的授权数据传递给本接口进行转换

### 转换方法

```java
import com.szkingdom.koca.base.data.permission.interceptor.ProcessContext;
import java.util.Set;

String transform(ProcessContext context, Set<String> resourceCodeNote);
```

**参数：**
- `context`：上下文信息，包含被拦截接口的相关配置信息以及用户的权限数据
- `resourceCodeNote`：用于记录已处理的资源标识，避免被通用/默认转换器重复处理

**返回值：**
- `String`：SQL条件字符串，会被拦截器拼接到where条件中

## 默认实现

拦截器提供默认实现，将权限值作为字符串加单引号拼接：

```sql
-- 默认实现拼接的SQL
select * from user_info where org_id in ('999', '1000', '1001')
```

## 自定义实现示例

以下实现将权限值作为数字拼接（不加单引号）：

```java
import com.szkingdom.koca.base.data.permission.transform.SqlTransformer;
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;
import com.szkingdom.koca.base.data.permission.interceptor.ProcessContext;
import com.szkingdom.koca.base.data.permission.dto.ApiConfigInfo;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class OrgIdTransformer implements SqlTransformer {

    @Override
    public String transform(ProcessContext context, Set<String> resourceCodeNote) {
        Map<String, List<Object>> resourceGroup = context.getDataResourceMap();

        for (String resourceCode : resourceGroup.keySet()) {
            if (MyResourceCode.ORG.getResourceCode().equals(resourceCode)) {
                List<Object> resourceValueList = resourceGroup.get(resourceCode);

                // 构建IN条件：org_id in (999,1000,1001)
                StringBuilder sb = new StringBuilder();
                sb.append("(");
                for (Object orgId : resourceValueList) {
                    sb.append(orgId).append(",");
                }
                sb.delete(sb.length() - 1, sb.length()); // 删除多余逗号
                sb.append(")");

                // 获取配置的列名
                String columnName = getColumnName(context.getApiConfigList());

                return columnName + " IN " + sb;
            }
        }
        return "";
    }

    private String getColumnName(List<ApiConfigInfo> apiConfigList) {
        for (ApiConfigInfo apiConfigInfo : apiConfigList) {
            if (MyResourceCode.ORG.getResourceCode().equals(apiConfigInfo.getResourceCode())) {
                return apiConfigInfo.getResourceColumn();
            }
        }
        return "";
    }

    @Override
    public ResourceCode getResourceCode() {
        return MyResourceCode.ORG;
    }
}
```

## 工作原理

假设权限数据为机构ID列表 `[999, 1000, 1001]`：

```sql
-- 原SQL
select * from user_info

-- 经过拦截器拼接后
select * from user_info where org_id in (999, 1000, 1001)
```

## ProcessContext关键属性

| 属性 | 说明 |
|------|------|
| `dataResourceMap` | Map<String, List<Object>>，包含所有资源标识的权限数据 |
| `apiConfigList` | 当前接口的配置信息列表 |
