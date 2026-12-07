---
name: id-generator-extend
description: KOCA 主键生成器自定义策略扩展，实现 IdGeneratorStrategy 接口
---

## 概述

当现有的主键生成方式不满足需求时，可实现 `IdGeneratorStrategy` 接口自定义主键生成方式。

## IdGeneratorStrategy 接口

```java
package com.szkingdom.koca.idgenerator;

public interface IdGeneratorStrategy {

    /**
     * 获取主键生成策略类型
     * @return 策略类型
     */
    String getType();

    /**
     * 根据名称生成主键
     * @param idName id 名称
     * @return 主键
     */
    String makeId(String idName);

    /**
     * 批量获取主键
     * @param idName id 名称
     * @param count 个数
     * @return 主键列表
     */
    List<String> makeIdList(String idName, int count);
}
```

## 自定义实现示例

```java
import com.szkingdom.koca.idgenerator.IdGeneratorStrategy;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class TimeIdGeneratorStrategy implements IdGeneratorStrategy {

    @Override
    public String getType() {
        return "timestamp";  // 策略类型标识
    }

    @Override
    public String makeId(String idName) {
        // 使用当前时间 + 随机数作为主键
        // 注意：实际实现中应保证主键唯一性
        return new Date().getTime() + (int)(10000 * Math.random()) + "";
    }

    @Override
    public List<String> makeIdList(String idName, int count) {
        List<String> idList = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            idList.add(this.makeId(idName));
        }
        return idList;
    }
}
```

## 配置默认生成方式

```yaml
koca:
  idgenerator:
    defaultStrategy: timestamp  # 对应 getType() 返回的值
```

## 注意事项

- 当前 id 生成器仅支持全局存在一种生成策略
- 自定义实现时应确保生成的主键唯一性
- 实现类需添加 `@Component` 注解交由 Spring 管理

## 相关参考

- [id-generator](id-generator.md) - 主键生成器使用
