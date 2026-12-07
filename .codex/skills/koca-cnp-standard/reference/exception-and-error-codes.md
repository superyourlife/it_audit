---
name: exception-and-error-codes
description: KOCA 异常处理和错误码的标准化使用方法，涵盖异常类定义、错误码枚举、业务异常处理和自定义异常规则配置。
---

## 异常处理和错误码

### 概述

KOCA 提供基于错误码规范的标准化输出和统一异常处理机制。

### 错误码规范好处

- **快速定位问题**：直接搜索错误码快速定位
- **利于自动化处理**：根据错误码进行自动化处理或告警
- **降低沟通成本**：错误码在传递时无歧义
- **利于流程管理**：可生成文档，可能产生的错误一目了然
- **提高程序性能**：错误码占用空间远小于错误提示信息
- **利于版本迭代**：修改错误描述信息不会引起混乱
- **利于差异化展示**：针对不同语言用户修改提示信息
- **利于代码维护**：专人负责编码和交互，职责单一

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-web</artifactId>
</dependency>
```

### 配置

```properties
koca.exception.statusCode=200
```

异常处理返回的 HTTP 状态码配置，默认 200（包含 BaseException、BaseRuntimeException、BizException、Exception）

### 异常类定义

#### 基类继承

KOCA 提供两个异常基类：
- **BaseException**：标准异常基类
- **BaseRuntimeException**：标准运行时异常基类

#### 定义业务异常类

```java
package com.szkingdom.sample.exception;

import com.szkingdom.koca.core.exception.BaseException;
import com.szkingdom.koca.core.exception.ResultMessage;

/**
 * 人员异常类
 */
public class UserException extends BaseException {

    public UserException(ResultMessage message) {
        super(message);
    }

    public UserException(ResultMessage message, Object... args) {
        super(message, args);
    }
}

/**
 * 人员运行异常类
 */
public class UserRuntimeException extends BaseRuntimeException {

    public UserRuntimeException(ResultMessage message) {
        super(message);
    }

    public UserRuntimeException(ResultMessage message, Object... args) {
        super(message, args);
    }

}
```

### 错误码定义

错误码以枚举类方式定义，必须实现 `ResultMessage` 接口。

```java
package com.szkingdom.sample.exception;

import java.text.MessageFormat;

import com.szkingdom.koca.core.exception.ExceptionLevel;
import com.szkingdom.koca.core.exception.ResultMessage;

/**
 * 参数模块异常信息
 */
public enum UserExceptionMessage implements ResultMessage {

    /** 角色编号【{0}】已存在 */
    USER_ROLENO_EXIST("120013", "角色编号【{0}】已存在", ExceptionLevel.LEVEL_NORMAL),
    /** 该用户编号【{0}】已存在 */
    USER_USERNO_EXIST("120014", "该用户编号【{0}】已存在", ExceptionLevel.LEVEL_NORMAL),
    /** 该用户对象不存在 */
    USER_USER_NOT_EXIST("120015", "该用户对象不存在", ExceptionLevel.LEVEL_NORMAL),
    /** 获取用户信息失败 */
    USER_GET_USER_INFO_FAIL("120016", "获取用户信息失败", ExceptionLevel.LEVEL_NORMAL),
    /** 获取用户编码失败 */
    USER_GET_USERNO_FAIL("120017", "获取用户编码失败", ExceptionLevel.LEVEL_NORMAL),
    /** 用户状态不正确 */
    USER_USER_STATUS_ERROR("120018", "用户状态不正确", ExceptionLevel.LEVEL_NORMAL),
    /** 该人员【{0}】已存在于其他机构 */
    USER_USERNO_ORGNO_EXIST("120019", "该人员【{0}】已存在于其他机构", ExceptionLevel.LEVEL_NORMAL),
    /** 当前用户密码未设置 */
    USER_CURRENT_USER_NO_PASSWORD("120020", "当前用户密码未设置", ExceptionLevel.LEVEL_NORMAL),
    /** 账号或密码错误 */
    USER_USER_PWS_ERROR("120021", "账号或密码错误", ExceptionLevel.LEVEL_NORMAL),
    /** 新密码与旧密码相同 */
    USER_NEW_PASSWORD_SAME_AS_OLD_PASSWORD("120022", "新密码与旧密码相同", ExceptionLevel.LEVEL_NORMAL),
    /** 新增、修改、删除失败 */
    USER_SAVE_ERROR("120023", "操作失败", ExceptionLevel.LEVEL_NORMAL);

    private String code;

    private String message;

    private ExceptionLevel level;

    UserExceptionMessage(String code, String message, ExceptionLevel level) {
        this.code = code;
        this.message = message;
        this.level = level;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    @Override
    public String getMessage(Object... args) {
        return MessageFormat.format(this.message, args);
    }

    @Override
    public ExceptionLevel getLevel() {
        return this.level;
    }
}
```

### 异常等级

`ExceptionLevel` 定义了四个级别：

```java
package com.szkingdom.koca.core.exception;

public enum ExceptionLevel {
    /**
     * 0 自定义，调用端自行处理。
     */
    LEVEL_CUSTOM("0"),
    /**
     * 1 普通错误。
     */
    LEVEL_NORMAL("1"),
    /**
     * 2 严重错误。
     */
    LEVEL_CRITICAL("2"),
    /**
     * 3 致命错误。
     */
    LEVEL_FATAL("3");

    private String value;

    ExceptionLevel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
```

### 业务异常处理

在业务中对异常情况进行处理。

```java
package com.szkingdom.sample.service.impl;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.szkingdom.sample.dao.UserBaseInfoDao;
import com.szkingdom.sample.exception.UserExceptionMessage;
import com.szkingdom.sample.exception.UserRuntimeException;
import com.szkingdom.sample.model.UserInfoResponseVo;
import com.szkingdom.sample.service.UserInfoService;

@Service("server-userInfo-service")
public class UserInfoServiceImpl implements UserInfoService {
    @Resource
    private UserBaseInfoDao userBaseInfoDao;

    @Override
    public Map<String, Object> userDetail(String userNo) {
        UserInfoResponseVo userInfoBase = userBaseInfoDao.getInfoByUserNo(userNo);
        if (userInfoBase == null) {
            throw new UserRuntimeException(UserExceptionMessage.USER_GET_USER_INFO_FAIL);
        }

        Map<String, Object> resultMap = new HashMap<>(16);
        // 此处省略其它操作代码
        return resultMap;
    }
}
```

### 统一异常处理自定义规则

支持对 servlet 的服务进行自定义异常处理规则，通过指定异常类类型自定义包括错误码、返回消息等。

#### 配置说明

```yaml
koca:
  exception:
    customs:
      - className: java.sql.*Exception  # 对应的class名称，支持ant风格的匹配
        msgCode: 1002                   # 返回body里的错误码，默认10001
        msgText: "Custom Exception3"    # 返回的消息msg，必填
        order: -1                       # 匹配顺序，越小匹配优先级越高，默认0
        httpCode: 500                   # 返回的httpStatus，默认200
      - className: java.sql.*
        msgCode: 1001
        msgText: "Custom Exception2"
        order: 2
```

#### 配置文件存放位置

配置文件需以 yml 格式，并以 yml 为文件后缀，放在 resources 下的 exception 目录下。

exception 目录下的为单独扫描，配置多个会自动合并。

#### className 匹配规则

支持 ant 模式的匹配，比如对 `java.sql.BatchUpdateException` 的异常进行自定义处理：

| 配置                               | 匹配结果 | 说明                                               |
| ---------------------------------- | -------- | -------------------------------------------------- |
| `java.sql.BatchUpdateException`    | true     | 精准匹配                                           |
| `java.sql.*Exception`              | true     | 匹配所有 java.sql 包下并且以 Exception 结尾的异常  |
| `java.sql.*`                       | true     | 匹配所有 java.sql 包下的异常                       |
| `java.*.BatchUpdateException`      | true     | 通过 * 匹配一级目录                                |
| `java.**.BatchUpdateException`    | true     | 通过 ** 匹配任意级数目录                           |
| `java.**.*Exception`               | true     | 组合使用                                           |
| `java.sql.`                        | false    | * 号不能缺省                                       |
| `java.sql`                         | false    | 不支持直接目录匹配                                 |

### 自定义 msg 格式化

如需对 msg 进行参数替换格式化需自行扩展。

#### 实现 ExceptionMsgConverter 接口

```java
package com.szkingdom.koca.support.exception;

public interface ExceptionMsgConverter {

    /**
     * 格式化msg
     * @param msg 原配置消息
     * @return 替换后的msg
     */
    String convertMsg(String msg);

}
```
