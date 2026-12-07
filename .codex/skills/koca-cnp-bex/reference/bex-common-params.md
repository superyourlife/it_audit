---
name: bex-common-params
description: Bex 公共参数配置。实现公共参数自动注入和动态转换。
---

## Bex 公共参数

Bex 提供公共参数机制，自动将公共参数（如用户信息）注入到请求中。

### 实现公共参数提供者

实现 `CommonParamProvider` 接口：

```java
package com.szkingdom.sample.provider;

import com.szkingdom.koca.bex.param.provider.CommonParamProvider;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class AdminCommonParamProvider implements CommonParamProvider {

    @Override
    public Map<String, Object> getCommonParam() {
        Map<String, Object> map = new HashMap<>();
        // 获取当前用户信息
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal();
        map.put("userNo", currentUser.getUserNo());
        map.put("userName", currentUser.getUserName());
        map.put("userCode", currentUser.getUserCode());
        return map;
    }
}
```

### 配置方式

公共参数可通过配置实现动态加载或 key 转换：

```yaml
koca:
  bex:
    common-params:
      # 适用于所有 Bex 类型的公共参数
      all-bex-type:
        - key: userCode           # 公共参数 key
          userKey: F_OP_CODE      # 转换后的 key
          defaultVal: admin       # 默认值

      # 针对特定 Bex 类型的公共参数
      bex-types:
        # KJDP Bex
        - bex-type: KjdpBex
          common-data:
            - key: F_OP_CODE
              userKey: F_OP_CODE
              defaultVal: "8888"
            - key: F_OP_ROLE
              userKey: F_OP_ROLE
              defaultVal: "2"
            - key: F_OP_BRANCH
              userKey: F_OP_BRANCH
              defaultVal: "999"

        # Java Bex
        - bex-type: JavaBex
          common-data:
            - key: userName
              userKey: studentName
              defaultVal: "学生"
            - key: userCode
              userKey: studentClass
              defaultVal: "5班"
            - key: userNo
              userKey: studentNo
              defaultVal: "2024001"
```

**配置说明：**

| 配置项 | 说明 |
|--------|------|
| key | 公共参数的 key |
| userKey | 转换后的 key（用于不同系统对接） |
| defaultVal | 默认值（当 map 中无该 key 时使用） |

### 参数获取

**通过 BEX 上下文获取：**

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.bex.support.BexHelper;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class BizService {

    public void doSomething() {
        // 获取公共参数
        Map<String, String> commonParam = BexHelper.getBexContext().getCommonParam();
        String userCode = commonParam.get("userCode");
        String userName = commonParam.get("userName");
        // 业务逻辑...
    }
}
```

**导入包：**

```java
import com.szkingdom.koca.bex.support.BexHelper;
```

### 参数合并规则

1. **Java Bex**：需手动获取公共参数进行处理
2. **其他 Bex 类型**：自动将公共参数与业务参数合并后调用底层实现

**Java Bex 手动获取示例：**

```java
@Service("java-bex-service")
public class JavaBex {

    public String sayHello() {
        // 获取公共参数
        Map<String, String> commonParam = BexHelper.getBexContext().getCommonParam();
        String userName = commonParam.get("userName");

        return "Hello " + userName;
    }
}
```

**MyBatis Bex 自动合并：**

```xml
<mybatis-bex api="user-list" id="user_list" name="用户列表"
             namespace="com.szkingdom.sample.dao.UserDao"
             mapper="selectList">
    <!-- 公共参数自动合并到业务参数中 -->
    <request>
        <param code="userName" name="用户名" type="string"/>
    </request>
</mybatis-bex>
```

如果配置了公共参数 `F_OP_CODE`，实际调用 Mapper 时会自动包含：
```json
{
    "userName": "admin",
    "F_OP_CODE": "8888"
}
```
