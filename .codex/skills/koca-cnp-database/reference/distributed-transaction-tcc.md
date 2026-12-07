---
name: distributed-transaction-tcc
description: KOCA 分布式事务 TCC 模式，高灵活性的分布式事务解决方案，需实现 confirm 和 cancel 方法
---

## 概述

TCC（Try-Confirm-Cancel）模式对代码影响较高，需要额外开发事务确认执行方法（confirm）和取消事务执行方法（cancel），但应用范围更广，数据一致性完全由开发者控制。

## 特点

**优点：**
- 对有无本地事务控制都支持
- 应用范围广
- 数据一致性完全由开发者控制

**缺点：**
- 开发复杂，难度高
- 每块业务代码需额外开发 confirm、cancel 代码

## 使用方式

在业务方法上添加 `@TccTransaction` 注解，并开发对应的 confirm、cancel 方法。

### 方式一：指定方法名

```java
import com.szkingdom.koca.dtc.client.annotation.TccTransaction;

@Service
public class OrderService {

    @TccTransaction(confirmMethod = "confirm", cancelMethod = "cancel")
    public void createOrder(Order order) {
        // Try 阶段：预留资源
        orderDao.insert(order);
        inventoryService.freezeStock(order.getProductId(), order.getQuantity());
    }

    // Confirm 方法：提交事务
    public void confirm(Order order) {
        inventoryService.reduceStock(order.getProductId(), order.getQuantity());
    }

    // Cancel 方法：回滚事务
    public void cancel(Order order) {
        orderDao.delete(order.getId());
        inventoryService.unfreezeStock(order.getProductId(), order.getQuantity());
    }
}
```

### 方式二：默认方法名

默认确认提交方法名为 `confirmXxx`，取消回滚方法名为 `cancelXxx`（Xxx 为业务方法名，首字母大写）：

```java
import com.szkingdom.koca.dtc.client.annotation.TccTransaction;

@Service
public class OrderService {

    @TccTransaction
    public void createOrder(Order order) {
        // 业务逻辑
    }

    // 默认方法名：confirm + 业务方法名（首字母大写）
    public void confirmCreateOrder(Order order) {
        // 提交逻辑
    }

    // 默认方法名：cancel + 业务方法名（首字母大写）
    public void cancelCreateOrder(Order order) {
        // 回滚逻辑
    }
}
```

### 方式三：调用 Bex 接口

通过 Bex 接口完成确认提交和取消回滚：

```java
@Service
public class DemoServiceImpl implements DemoService {

    @Override
    @TccTransaction(confirmApi = "1001", cancelApi = "1002")
    public String testTccUseApi(String value, String exFlag) {
        // 业务逻辑
        return "success";
    }

    @Override
    public void bexConfirm(String value, String exFlag) {
        // 确认提交逻辑
    }

    @Override
    public void bexCancel(String value, String exFlag) {
        // 取消回滚逻辑
    }
}
```

**Bex 接口配置：**

```xml
<java-bex method="bexConfirm" bean="demoServiceImpl" name="确认" id="1001" api="1001">
    <request>
        <param code="value" type="string"/>
        <param code="exFlag" type="string"/>
    </request>
</java-bex>

<java-bex method="bexCancel" bean="demoServiceImpl" name="取消" id="1002" api="1002">
    <request>
        <param code="value" type="string"/>
        <param code="exFlag" type="string"/>
    </request>
</java-bex>
```

## @TccTransaction 注解属性

| 属性 | 说明 |
|------|------|
| executeClass | TCC 事务回调执行类，需交由 Spring 管理 |
| confirmMethod | 确认事务执行方法名，参数需与事务单元参数一致 |
| cancelMethod | 取消事务执行方法名，参数需与事务单元参数一致 |
| confirmApi | Bex 确认事务执行接口 ID |
| cancelApi | Bex 取消事务执行接口 ID |
| propagation | 分布式事务传播行为，默认 REQUIRED |

## 方法要求

- confirm 和 cancel 方法必须与业务方法在同一个类中定义
- 方法入参需与业务方法入参相同
- 方法返回类型为 void
- 访问修饰符为 public

## 相关参考

- [distributed-transaction-tsc](distributed-transaction-tsc.md) - TSC 模式分布式事务
