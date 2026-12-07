---
name: resource-convertor
description: 加工授权数据的接口实现。此接口为可选实现，对应拦截器工作流程步骤②，用于对查询到的权限数据进行二次加工。
---

## 接口说明

**包名：** `com.szkingdom.koca.base.data.permission.convert`

**接口：** `ResourceConvertor`

**此接口为可选实现**，拦截器模块中有默认实现。

## 接口方法

### 策略方法

```java
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;

ResourceCode getResourceCode();
```

- **返回值：** 资源标识，拦截器根据此标识将对应的授权数据传递给本接口进行加工

### 加工方法

```java
import com.szkingdom.koca.base.data.permission.dto.ObjDataResourceInfo;
import com.szkingdom.koca.base.data.permission.dto.DataResourceValueDto;
import java.util.List;

DataResourceValueDto processDtaResource(List<ObjDataResourceInfo> dataResourceRightList);
```

**参数：**
- `dataResourceRightList`：资源标识对应的授权数据

**返回值：**
- `DataResourceValueDto`：经过加工的、包含资源标识和相应授权数据的对象

## 典型使用场景

1. **层级权限扩展**：用户拥有某机构权限时，自动包含其下属机构权限
2. **群组权限转换**：将"机构群组"资源转换为"机构资源"
3. **数据格式转换**：对原始权限数据进行格式转换或补充

## 实现示例

以下示例实现"拥有某机构权限则同时拥有其下属机构权限"的逻辑：

```java
import com.szkingdom.koca.base.data.permission.convert.ResourceConvertor;
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;
import com.szkingdom.koca.base.data.permission.dto.ObjDataResourceInfo;
import com.szkingdom.koca.base.data.permission.dto.DataResourceValueDto;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class SubOrgConvertor implements ResourceConvertor {

    @Override
    public DataResourceValueDto processDtaResource(List<ObjDataResourceInfo> dataResourceRightList) {
        List<Object> rightValues = new ArrayList<>();

        for (ObjDataResourceInfo org : dataResourceRightList) {
            // 查询该机构及其下属机构
            List<OrgInfo> subOrgList = querySubOrg(Integer.parseInt(org.getResourceValue()));
            // 记录所有机构ID作为权限数据
            subOrgList.forEach(subOrg -> rightValues.add(subOrg.getOrgId().toString()));
        }

        // 构建返回对象
        DataResourceValueDto result = new DataResourceValueDto();
        result.setResourceCode(MyResourceCode.ORG);
        result.setResourceValueList(rightValues);
        return result;
    }

    @Override
    public ResourceCode getResourceCode() {
        return MyResourceCode.ORG;
    }

    private List<OrgInfo> querySubOrg(Integer orgId) {
        // 查询子机构的实现
        List<OrgInfo> subOrgList = new ArrayList<>();
        subOrgList.add(new OrgInfo(orgId, "父机构"));
        subOrgList.add(new OrgInfo(11, "子机构11"));
        subOrgList.add(new OrgInfo(12, "子机构12"));
        return subOrgList;
    }
}
```

## 注意事项

- 此步骤的逻辑也可以在`DataResourceQueryService`中一起完成
- 如果需要查询数据库，同样需要注意避免循环依赖问题
