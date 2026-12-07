---
name: internationalization
description: KOCA 国际化功能的使用方法，涵盖日志国际化、错误提示多语言化和数据库数据多语言化等场景。
---

## 国际化

### 概述

KOCA 国际化支持将所需要的信息按选定的语言类型获得，在日志、错误提示中使用国际化。

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-common-tools</artifactId>
</dependency>
```

### 配置

```properties
koca.i18n.enabled=true
```

默认值是 false。可以通过配置打开国际化语言拦截器。

### 资源文件准备

#### 目录规划

资源文件目录规划，所有资源文件都必须建在 **i18n** 目录下，资源文件可按模块划分：

```
resources/i18n/user/message_zh_CN.properties
resources/i18n/user/message_en_US.properties
resources/i18n/oem/message_zh_CN.properties
resources/i18n/oem/message_en_US.properties
```

#### 资源文件示例

**message_zh_CN.properties**

```properties
150001=测试异常,{0}
150002=操作失败,{0}
150003=测试国际化
test1=测试国际化
test2=测试国际化，{0}
```

**message_en_US.properties**

```properties
100001=server error.
100002=parameter {0} validation error:{1}
150003=test i18n testtest
test1=test i18n
test2=test i18n，{0}
```

资源文件的命名需要具有代表性，文件编码采用 UTF-8 格式。

### 日志信息国际化

使用 `I18nUtils` 工具类获取国际化消息。

```java
package com.szkingdom.koca.core.util;

public class I18nUtils {
    /**
     * 获取当前语言环境的消息
     * @param code 消息码
     * @return 消息文本
     */
    public static String getMessage(String code);

    /**
     * 获取当前语言环境的消息，支持参数替换
     * @param code 消息码
     * @param args 参数
     * @return 消息文本
     */
    public static String getMessage(String code, Object... args);

    /**
     * 根据指定语言获取消息
     * @param code 消息码
     * @param language 语言类型
     * @return 消息文本
     */
    public static String getMsgByLanguage(String code, String language);

    /**
     * 获取当前语言环境
     * @return 语言类型
     */
    public static String getLanguage();
}
```

#### 语言获取

语言从 header 中获取，默认为 zh_CN。

#### 语言切换

在 web 请求头中添加 header，如：`Lang=en-US`

#### 使用示例

```java
package com.szkingdom.sample.service;

import com.szkingdom.koca.core.util.I18nUtils;

public class I18nDemoService {

    public void demo() {
        // test1 是文件中的键
        String msg1 = I18nUtils.getMessage("test1");

        // test2 对应的键值中还有占位符
        String msg2 = I18nUtils.getMessage("test2", "占位符");
    }
}
```

### 错误提示信息国际化

#### 资源文件中定义错误码消息

**message_zh_CN.properties**

```properties
150001=测试异常,{0}
150002=操作失败,{0}
150003=测试国际化
```

**message_en_US.properties**

```properties
100001=server error.
100002=parameter {0} validation error:{1}
150003=test i18n testtest
```

#### 在错误码枚举类中定义对应的错误码

```java
package com.szkingdom.sample.exception;

import com.szkingdom.koca.core.exception.ExceptionLevel;
import com.szkingdom.koca.core.exception.ResultMessage;

public enum DemoExceptionMessage implements ResultMessage {
    DEMO_ERROR1("150001", "测试，[{0}]", ExceptionLevel.LEVEL_NORMAL),
    DEMO_ERROR2("150002", "失败，[{0}]", ExceptionLevel.LEVEL_NORMAL),
    DEMO_ERROR3("150003", "", ExceptionLevel.LEVEL_NORMAL);

    // ... 实现省略
}
```

抛出异常时会从国际化资源文件中根据对应的错误码提示对应的异常信息。

### 数据库数据国际化

当需要数据库数据能够多语言化时，需要以某个表的主键为主键，建立一个从表。该表需要有至少三个字段：主表的主键、需要被翻译的字段、语言类型。

#### 主表示例

**SYS_DICTIONARY**

| DIC_CODE    | DIC_NAME | DIC_TYPE | MAINTAIN_FLAG | REMARK |
| ----------- | -------- | -------- | ------------- | ------ |
| CITIZENSHIP | 国籍     | 0        | @             | Null   |
| SEX         | 性别     | 0        | @             | Null   |
| EDUCATION   | 学历     | 0        | @             | Null   |

#### 从表示例

**SYS_DICTIONARY_I18N**

| DIC_CODE    | DIC_NAME    | LANGUAGE_TYPE |
| ----------- | ----------- | ------------- |
| CITIZENSHIP | 国籍        | zh_CN         |
| SEX         | 性别        | zh_CN         |
| EDUCATION   | 学历        | zh_CN         |
| CITIZENSHIP | citizenship | en_US         |
| SEX         | sex         | en_US         |
| EDUCATION   | education   | en_US         |

#### MyBatis 查询示例

```xml
<sql id="columns">
    dic_code,
    dic_name,
    language_type
</sql>

<select id="listByMap" resultType="com.szkingdom.sample.i18n.model.SysDictionary">
    select
    <include refid="columns"/>
    from
    sys_dictionary_i18n
    <where>
        <if test="dicCode!=null and dicCode!=''">
            dic_code = #{dicCode, jdbcType=VARCHAR}
        </if>
        <if test="languageType!=null and languageType!=''">
            and language_type = #{languageType, jdbcType=VARCHAR}
        </if>
    </where>
</select>
```
