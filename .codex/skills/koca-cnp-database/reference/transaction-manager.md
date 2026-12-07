---
name: transaction-manager
description: KOCA TransManager 手动事务管理，支持多数据源下的事务控制
---

## 概述

事务管理基于单个数据源事务，结合多数据源使用。目前支持的持久层框架有 MyBatis、MyBatis Plus（2.4.0 及以上支持），暂不支持 JdbcTemplate、Spring JPA 在多数据源下的事务管理。

## 事务管理方式

### @Transactional 注解（推荐）

使用 Spring 原生 `@Transactional` 注解，支持类和方法级别：

```java
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class RoleInfoServiceImpl implements RoleInfoService {

    @Resource
    private RoleInfoDao roleInfoDao;

    public List<RoleInfoResultVo> findListPage(RoleParamPageVo roleParamPageVo) {
        return roleInfoDao.findListPage(roleParamPageVo);
    }
}
```

### TransManager 手动事务

```java
import com.szkingdom.koca.support.datasource.transmanage.TransManager;

public void saveUser(User user) {
    try {
        TransManager.startTrans();
        userDao.saveUser(user);
        TransManager.commitTrans();
    } catch (Exception e) {
        TransManager.rollbackTrans();
    }
}
```

### TransManager + DataSourceUtils

在代码块中切换数据源，并分别管理事务：

```java
import com.szkingdom.koca.support.datasource.transmanage.TransManager;
import com.szkingdom.koca.support.datasource.DataSourceUtils;

public void saveUser() {
    try {
        // 当前数据源（默认）开启事务
        TransManager.startTrans();
        insert();

        // 切换到 default1 数据源
        DataSourceUtils.set("default1");
        try {
            TransManager.startTrans();
            insert();
            TransManager.commitTrans();
        } catch (Exception e) {
            TransManager.rollbackTrans();
        } finally {
            DataSourceUtils.reset();
        }

        TransManager.commitTrans();
    } catch (Exception e) {
        TransManager.rollbackTrans();
    }
}
```

## 事务嵌套说明

**不支持** method1 中调用手动控制事务的 method2，**支持** method1 中调用 `@Transactional` 管理事务的 method2：

```java
// 正确示例：method1 手动控制事务，method2 使用 @Transactional
public void method1(User user) {
    try {
        TransManager.startTrans();
        method2(user);
        TransManager.commitTrans();
    } catch (Exception e) {
        TransManager.rollbackTrans();
    }
}

@Transactional
public void method2(User user) {
    userDao.saveUser(user);
}
```

## 事务自动回滚

V3.3.0 版本支持配置 TransManager 自动回滚，省去 catch 逻辑：

```yaml
koca:
  jdbc:
    trans-rollback-advisor: execution(* com.szkingdom.koca.test.server..*(..))
```

配置后，执行过程中发生异常时自动回滚：

```java
@Service
public class TransService {

    @Autowired(required = false)
    UserMapper userMapper;

    public void insertEx() {
        TransManager.startTrans();
        daoInsertEx();
        TransManager.commitTrans();
    }

    private void daoInsertEx() {
        User user = new User();
        user.setId(2L);
        userMapper.insert(user);
        int c = 2 / 0; // 异常时自动回滚
    }
}
```

## 相关参考

- [multi-datasource](multi-datasource.md) - 多数据源管理
- [distributed-transaction-tsc](distributed-transaction-tsc.md) - TSC 分布式事务
