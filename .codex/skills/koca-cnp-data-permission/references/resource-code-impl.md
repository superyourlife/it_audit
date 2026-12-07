---
name: resource-code-impl
description: 定义资源标识的接口实现。此接口必须实现，用于标识不同的数据权限资源类型。
---

## 接口说明

**包名：** `com.szkingdom.koca.base.data.permission.constant`

**接口：** `ResourceCode`

**此接口必须实现。**

## 接口方法

```java
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;

String getResourceCode();
```

- **返回值：** `String` 资源标识字符串

## 实现示例

推荐使用枚举实现：

```java
import com.szkingdom.koca.base.data.permission.constant.ResourceCode;

public enum MyResourceCode implements ResourceCode {

    /**
     * 机构标识
     */
    ORG("ORG", "机构资源"),

    /**
     * 部门标识
     */
    DEPT("DEPT", "部门资源");

    private final String code;

    private final String desc;

    MyResourceCode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public String getResourceCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
```

## 使用场景

资源标识用于：
- 在Bex标签或配置文件中标识权限资源
- 在扩展实现中作为策略匹配的依据
- 将权限数据与SQL条件转换关联
