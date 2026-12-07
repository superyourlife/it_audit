---
name: data-resource-query
description: 查询用户权限数据的接口实现。此接口必须实现，对应拦截器工作流程步骤①。
---

## 接口说明

**包名：** `com.szkingdom.koca.base.data.permission.service`

**接口：** `DataResourceQueryService`

**此接口必须实现。**

## 接口方法

```java
import com.szkingdom.koca.base.data.permission.service.DataResourceQueryService;
import com.szkingdom.koca.base.data.permission.dto.ApiConfigInfo;
import com.szkingdom.koca.base.data.permission.dto.ObjDataResourceInfo;
import java.util.List;

List<ObjDataResourceInfo> queryUserResource(List<ApiConfigInfo> apiConfigList);
```

**参数：**
- `apiConfigList`：当前接口所配置的所有资源标识信息

**返回值：**
- `List<ObjDataResourceInfo>`：当前用户所拥有的授权数据列表
  - `resourceCode`：资源标识
  - `resourceValue`：授权数据值

## 实现示例

```java
import com.szkingdom.koca.base.data.permission.service.DataResourceQueryService;
import com.szkingdom.koca.base.data.permission.dto.ApiConfigInfo;
import com.szkingdom.koca.base.data.permission.dto.ObjDataResourceInfo;
import com.szkingdom.koca.core.context.AppContext;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserOrgServiceImpl implements DataResourceQueryService {

    @Override
    public List<ObjDataResourceInfo> queryUserResource(List<ApiConfigInfo> list) {
        // 因为该查询会被MyBatis拦截器依赖调用，需要避免循环依赖
        // 必须使用sqlSessionTemplate去查询，不能直接注入Dao
        SqlSessionTemplate sqlSessionTemplate = AppContext.getBean(SqlSessionTemplate.class);

        // 根据当前用户查询其所属机构
        UserInfo currentUserInfo = sqlSessionTemplate.selectOne(
            "com.szkingdom.koca.example.dao.UserInfoDao.selectUserInfo",
            getCurrentUserId()
        );

        // 构建授权数据对象
        ObjDataResourceInfo rightInfo = new ObjDataResourceInfo();
        rightInfo.setResourceCode(MyResourceCode.ORG.getResourceCode());
        rightInfo.setResourceValue(currentUserInfo.getOrgId().toString());

        List<ObjDataResourceInfo> result = new ArrayList<>();
        result.add(rightInfo);
        return result;
    }

    private String getCurrentUserId() {
        // 获取当前用户ID的逻辑
        return "8888";
    }
}
```

## 重要注意事项

**避免循环依赖：** 由于扩展实现接口会被MyBatis拦截器调用，如果需要调用MyBatis Dao查询，不能直接依赖注入Dao对象，必须使用`SqlSessionTemplate`。

**错误示例：**
```java
@Component
public class UserOrgService implements DataResourceQueryService {
    // 错误！会导致循环依赖
    @Autowired
    private UserInfoDao userInfoDao;
}
```

**正确示例：**
```java
@Component
public class UserOrgService implements DataResourceQueryService {
    @Override
    public List<ObjDataResourceInfo> queryUserResource(Set<String> resourceCodeSet) {
        SqlSessionTemplate sqlSessionTemplate = AppContext.getBean(SqlSessionTemplate.class);
        UserInfo currentUserInfo = sqlSessionTemplate.selectList(
            "com.xxx.dao.UserInfoDao.selectUserInfo", currentUserId);
        // ...
    }
}
```
