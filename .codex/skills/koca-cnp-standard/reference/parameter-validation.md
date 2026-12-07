---
name: parameter-validation
description: KOCA 参数校验功能的使用方法，涵盖注解式校验、复杂对象校验、自定义校验注解和分组校验等场景。
---

## 参数校验

### 概述

KOCA 参数校验在 spring、hibernate-validator 基础上进行扩展，提供注解式参数校验，解决以下问题：
- 验证代码繁琐
- 方法内代码冗长，充满 if-else 校验代码
- 修改相同逻辑验证代码时需要修改多处

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-standalone-starter</artifactId>
</dependency>
```

### 配置

```properties
koca.param.validate.enabled=true
```

默认为 true。

### 校验基础变量

限制字符串最大长度为 16：

```java
package com.szkingdom.sample.controller;

import javax.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class ValicationController {

    @PostMapping("testParam")
    public void paramTest(@RequestParam @Size(max = 16) String name) {
    }

}
```

### 校验复杂对象

对 Employee 对象各个字段进行校验：

```java
package com.szkingdom.sample.controller;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class EmployeeController {

    @GetMapping("/employee")
    public Employee employee(@RequestBody @Valid Employee employee) {
        return employee;
    }

}
```

```java
package com.szkingdom.sample.model;

import java.io.Serializable;

import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class Employee implements Serializable {

    // 不能为空白字符串
    @NotBlank(message = "名称不能为空")
    private String name;

    // 最小限定数值
    @Min(value = 18, message = "未成年不能工作")
    private Integer age;

    // 最大限定数值
    @Max(value = 100, message = "太重了，该减肥了")
    private Integer weight;

    // 字符串必须为email格式
    @Email(message = "这不是合法的email地址")
    private String email;

    // 不能为空字符串
    @NotNull(message = "地址不能为空")
    private String addr;

    // 指定字符串长度区间
    @Size(min = 3, max = 7, message = "nickname长度错误")
    private String nickname;

    // 符合指定的正则表达式，示例手机号正则
    @Pattern(regexp = "^((13[0-9])|(14[0,1,4-9])|(15[0-3,5-9])|(16[2,5,6,7])|(17[0-8])|(18[0-9])|(19[0-3,5-9]))\\d{8}$",
        message = "非法手机号")
    private String tele;
}
```

### 自定义校验注解

#### 定义注解

自定义性别校验注解，增加注解 @Sex：

```java
package com.szkingdom.sample.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

/**
 * 性别校验注解，字段值只能为："男"、"女"
 */
@Documented
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SexValidator.class)
public @interface Sex {

    String message() default "性别错误";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
```

#### 实现校验类

```java
package com.szkingdom.sample.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class SexValidator implements ConstraintValidator<Sex, String> {

    @Override
    public void initialize(Sex sex) {
        // 数据初始化
    }

    // 校验是否合法
    @Override
    public boolean isValid(String sex, ConstraintValidatorContext context) {
        if (sex != null && (sex.equals("男") || sex.equals("女"))) {
            return true;
        }
        return false;
    }
}
```

#### 使用注解

```java
package com.szkingdom.sample.model;

import java.io.Serializable;

import com.szkingdom.sample.validation.Sex;

public class Person implements Serializable {

    @Sex
    private String sex;
}
```

### 分组校验

@Validated 可用于方法、参数、接口。要进行参数校验在 controller 层加上 @Validated。

@Validated 提供了分组功能，可以根据不同的分组采用不同的验证机制。

#### 定义分组接口

```java
package com.szkingdom.sample.validation.group;

public interface InsertGroup {
}

public interface UpdateGroup {
}
```

#### 在约束注解上声明分组

```java
package com.szkingdom.sample.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class User {

    @NotNull(groups = InsertGroup.class)
    private String id;

    @NotBlank(groups = {InsertGroup.class, UpdateGroup.class})
    private String name;
}
```

#### 在 @Validated 注解上指定校验分组

```java
package com.szkingdom.sample.controller;

import javax.validation.Valid;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.szkingdom.sample.model.User;
import com.szkingdom.sample.validation.group.InsertGroup;
import com.szkingdom.sample.validation.group.UpdateGroup;

@RestController
@Validated
public class UserInfoController {

    // InsertGroup 校验生效
    @GetMapping("/user/insert")
    public User insert(@RequestBody @Validated(InsertGroup.class) User user) {
        return user;
    }

    // UpdateGroup 校验生效
    @GetMapping("/user/update")
    public User update(@RequestBody @Validated(UpdateGroup.class) User user) {
        return user;
    }
}
```

### 常用校验注解

| 注解             | 说明                          |
| ---------------- | ----------------------------- |
| @NotNull         | 不能为 null                   |
| @NotBlank        | 不能为空白字符串              |
| @NotEmpty        | 不能为空（字符串、集合、Map） |
| @Size            | 字符串/集合/数组长度区间       |
| @Min             | 最小数值                      |
| @Max             | 最大数值                      |
| @Email           | 邮箱格式                      |
| @Pattern         | 正则表达式匹配                |
| @Past            | 日期必须是过去                |
| @Future          | 日期必须是未来                |
| @Positive        | 正数                          |
| @Negative        | 负数                          |
| @Digits          | 数字位数限制                  |
| @AssertTrue      | 必须为 true                   |
| @AssertFalse     | 必须为 false                  |
