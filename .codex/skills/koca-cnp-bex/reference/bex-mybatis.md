---
name: bex-mybatis
description: MyBatis Bex 开发指南。直接调用 MyBatis Mapper 接口作为业务实现。
---

## MyBatis Bex 开发

MyBatis Bex 直接调用 MyBatis Mapper 接口，无需编写 Service 层代码。

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-bex</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-mybatis</artifactId>
</dependency>
```

### 基本用法

**定义 Dao 接口：**

```java
package com.szkingdom.sample.dao;

import org.apache.ibatis.annotations.Repository;
import com.szkingdom.sample.entity.User;

@Repository
public interface UserDao {

    User selectById(String userId);

    int deleteByPrimaryKey(String menuId);

    List<User> selectList(User query);
}
```

**定义 MyBatis Mapper XML：**

```xml
<mapper namespace="com.szkingdom.sample.dao.UserDao">
    <select id="selectById" parameterType="string" resultType="com.szkingdom.sample.entity.User">
        SELECT user_id, user_name, user_code
        FROM sys_user
        WHERE user_id = #{userId,jdbcType=VARCHAR}
    </select>

    <delete id="deleteByPrimaryKey" parameterType="java.lang.String">
        DELETE FROM sys_menu
        WHERE menu_id = #{menuId,jdbcType=VARCHAR}
    </delete>
</mapper>
```

**配置 Bex 接口：**

```xml
<bexs>
    <!-- 单个查询 -->
    <mybatis-bex api="user_get" id="user_get" name="获取用户"
                 namespace="com.szkingdom.sample.dao.UserDao"
                 mapper="selectById">
        <request>
            <param code="userId" name="用户ID" required="true" type="string"/>
        </request>
    </mybatis-bex>

    <!-- 删除操作 -->
    <mybatis-bex api="menu_delete" id="menu_delete" name="删除菜单"
                 namespace="com.szkingdom.sample.dao.SysMenuDao"
                 mapper="deleteByPrimaryKey">
        <request>
            <param code="menuId" name="菜单编号" type="string" required="true"/>
        </request>
    </mybatis-bex>
</bexs>
```

**配置说明：**

#### MyBatis Bex 专用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| namespace | Y | MyBatis Dao 接口全路径，默认 `com.szkingdom.koca.bex.bean.CommonBexMapper` |
| mapper | Y | Mapper 方法 ID |
| dataSource | N | 数据源 ID（多数据源场景） |
| pageable | N | 是否分页，默认 false |

#### Bex 通用属性（所有类型共用）

| 配置项 | 必填 | 说明 |
|--------|------|------|
| api | Y | 接口 URL 路径（如 /api/user_get） |
| id | N | Bex 标识，默认与 api 相同 |
| name | Y | 接口中文名称 |
| version | N | 版本号，默认 1.0 |
| apiType | N | API 类型，默认 "00"（api/fsapi/00） |
| returnType | N | 响应数据体 body 类型 |
| allowEmptyString | N | 是否允许空字符串，默认 true |
| enableStoreLog | N | 是否支持调用日志存储，默认 true |

### 分页查询

启用分页后，需要额外添加 `pageNum` 和 `pageSize` 两个入参。

**配置示例：**

```xml
<mybatis-bex api="user_page" id="user_page" name="用户分页查询"
             namespace="com.szkingdom.sample.dao.UserDao"
             mapper="selectPage"
             pageable="true">
    <request>
        <param code="userName" name="用户名" type="string"/>
        <param code="pageNum" name="页码" type="int" required="true"/>
        <param code="pageSize" name="每页条数" type="int" required="true"/>
    </request>
</mybatis-bex>
```

**请求示例：**

```json
{
    "userName": "admin",
    "pageNum": 1,
    "pageSize": 10
}
```

**响应示例：**

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "total": 100,
        "list": [
            {"userId": "001", "userName": "admin"},
            {"userId": "002", "userName": "user1"}
        ]
    }
}
```

### 默认 Mapper 配置

可通过配置修改默认的 namespace：

```yaml
koca:
  bex:
    mybatis:
      common-mapper: com.szkingdom.koca.bex.bean.CommonBexMapper
```
