---
name: utility-classes
description: KOCA 基础工具类的使用方法，涵盖加解密、日期处理、JSON 转换、日志、对象复制、Web 工具等功能。
---

## 基础工具类

### 概述

KOCA 提供多种封装的基础工具类，包括配置属性获取、加解密、日期工具、JSON 工具、日志、序列化、类型工具、Web 工具、对象复制等。

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-commons</artifactId>
</dependency>
```

### 配置属性获取（ConfigUtils）

#### 配置文件位置

配置文件支持 properties、yml 两种文件格式，默认需建在 **config** 目录下：

```
resources/config/config1.properties
resources/config/config2.yml
```

#### 修改配置文件位置

```yaml
koca:
  config:
    location: classpath*:config1 # 配置文件扫描路径，默认在classpath下的config目录
```

**注意：配置文件中 key 不要重复，会发生覆盖**

#### 配置获取方式

**方式一：AppContext**

```java
package com.szkingdom.koca.core.context;

public final class AppContext {
    /**
     * 获取字符串配置
     */
    public static String getString(String key);

    /**
     * 获取布尔配置
     */
    public static boolean getBoolean(String key);

    /**
     * 获取整型配置
     */
    public static int getInt(String key);
}
```

**方式二：@Value**

```java
@Value("${data.user}")
private String user;
```

**方式三：@ConfigurationProperties**

```java
@Component
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "user1")
public class PropertiesUserEntity {

}

@Autowired
private PropertiesUserEntity propertiesUserEntity;
```

### 加解密（CryptoUtils）

#### 支持的加密算法

- AES 加解密
- DES 加解密
- SM2 加解密（非对称加密，公钥加密、私钥解密）
- SM3 加密（摘要算法）
- SM4 加解密（对称加密）
- MD5 加密
- SHA1 加密
- SHA2 加密
- SHA3 加密

#### 默认加解密

```java
package com.szkingdom.koca.core.util;

public final class CryptoUtils {
    /**
     * 默认加密实现，从配置中获取加密算法类型及密钥
     * @param painText 明文
     * @return 密文
     */
    public static String encrypt(String painText);

    /**
     * 默认解密实现，从配置中获取加密算法类型及密钥
     * @param cipherText 密文
     * @return 明文
     */
    public static String decrypt(String cipherText);
}
```

#### AES 加解密

```java
/**
 * AES加密
 * @param painText 明文
 * @return 密文
 */
public static String aesEncrypt(String painText);

/**
 * AES加密（指定密钥）
 * @param painText 明文
 * @param secretKey 密钥
 * @return 密文
 */
public static String aesEncrypt(String painText, String secretKey);

/**
 * AES解密
 * @param cipherText 密文
 * @return 明文
 */
public static String aesDecrypt(String cipherText);

/**
 * AES解密（指定密钥）
 * @param cipherText 密文
 * @param secretKey 密钥
 * @return 明文
 */
public static String aesDecrypt(String cipherText, String secretKey);
```

#### SM4 加解密

```java
/**
 * SM4加密
 * @param painText 明文
 * @return 密文
 */
public static String sm4Encrypt(String painText);

/**
 * SM4解密
 * @param cipherText 密文
 * @return 明文
 */
public static String sm4Decrypt(String cipherText);

/**
 * SM4加密（指定密钥）
 * @param painText 明文
 * @param secretKey 密钥
 * @return 密文
 */
public static String sm4Encrypt(String painText, String secretKey);

/**
 * SM4解密（指定密钥）
 * @param cipherText 密文
 * @param secretKey 密钥
 * @return 明文
 */
public static String sm4Decrypt(String cipherText, String secretKey);
```

#### SM2 加解密（非对称加密）

```java
/**
 * SM2加密（使用配置的公钥）
 * @param painText 明文
 * @return 密文
 */
public static String sm2Encrypt(String painText);

/**
 * SM2解密（使用配置的私钥）
 * @param cipherText 密文
 * @return 明文
 */
public static String sm2Decrypt(String cipherText);

/**
 * SM2加密（指定公钥）
 * @param painText 明文
 * @param publicKey 公钥
 * @return 密文
 */
public static String sm2Encrypt(String painText, String publicKey);

/**
 * SM2解密（指定私钥）
 * @param cipherText 密文
 * @param privateKey 私钥
 * @return 明文
 */
public static String sm2Decrypt(String cipherText, String privateKey);
```

#### SM2 秘钥对生成

```java
package com.szkingdom.koca.core.crypto.algorithm;

import java.util.Map;

public class Sm2CryptoAlgorithm {

    /**
     * 生成 SM2 秘钥对
     * @return Map 包含 privateKey 和 publicKey
     */
    public static Map<String, String> generateKeyPair();
}
```

```java
import com.szkingdom.koca.core.crypto.algorithm.Sm2CryptoAlgorithm;

Map<String, String> keyPair = Sm2CryptoAlgorithm.generateKeyPair();
String privateKey = keyPair.get("privateKey");
String publicKey = keyPair.get("publicKey");
```

#### 单向加密（MD5、SHA、SM3）

```java
/**
 * MD5加密
 */
public static String md5Encrypt(String painText);

/**
 * SHA1加密
 */
public static String sha1Encrypt(String painText);

/**
 * SHA2加密
 */
public static String sha2Encrypt(String painText);

/**
 * SHA3加密
 */
public static String sha3Encrypt(String painText);

/**
 * SM3加密
 */
public static String sm3Encrypt(String painText);
```

#### DES 加解密

```java
/**
 * DES加密
 */
public static String desEncrypt(String painText);

/**
 * DES解密
 */
public static String desDecrypt(String cipherText);

/**
 * DES加密（指定密钥）
 */
public static String desEncrypt(String painText, String secretKey);

/**
 * DES解密（指定密钥）
 */
public static String desDecrypt(String cipherText, String secretKey);
```

#### 加密配置

```yaml
koca:
  crypto:
    type: sm4  # 加解密算法默认实现，默认sm4
    secretKey: xxxxx  # 密钥key，默认值不进行说明
    aes:
      secretKeyLength: 32  # AES密钥长度，默认16
      cipherAlgorithm: AES/CBC/PKCS5Padding  # AES加解密算法，默认AES/CBC/PKCS5Padding
```

#### 加密算法扩展

实现 `CryptoAlgorithm` 接口：

```java
package com.szkingdom.koca.core.crypto;

public class MyCryptoAlgorithm implements CryptoAlgorithm {

    public static String TYPE = "my";

    @Override
    public String encrypt(String painText) {
        return painText + "--";
    }

    @Override
    public String decrypt(String cipherText) {
        return cipherText.replace("--", "");
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
```

使用静态代码块进行加载：

```java
import com.szkingdom.koca.core.crypto.CryptoAlgorithm;
import com.szkingdom.koca.core.crypto.CryptoAlgorithmFactory;

static {
    CryptoAlgorithmFactory.register(new MyCryptoAlgorithm());
}
```

自定义加密算法使用：

```java
// 1. 使用工具类，需配置 crypto.type=my
CryptoUtils.encrypt("i love coding");

// 2. 使用工厂方法
CryptoAlgorithmFactory.get(MyCryptoAlgorithm.TYPE).encrypt("i love coding");
```

### 日期工具（DateUtils）

```java
package com.szkingdom.koca.core.util;

import java.util.Date;

public class DateUtils {
    /**
     * 获取当前日期（格式：yyyy-MM-dd）
     */
    public static String currentDate();

    /**
     * 格式化日期（格式：yyyy-MM-dd）
     * @param date 日期
     * @return 格式化后的字符串
     */
    public static String formatDate(Date date);

    /**
     * 获取当前日期时间（格式：yyyy-MM-dd HH:mm:ss）
     */
    public static String currentDateTime();

    /**
     * 格式化日期时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param date 日期
     * @return 格式化后的字符串
     */
    public static String formatDateTime(Date date);
}
```

### JSON 转换（JsonUtils）

```java
package com.szkingdom.koca.core.util;

public final class JsonUtils {
    /**
     * 将传入的对象转换成一个Json字符串返回
     * @param src 待转换的对象
     * @return String Json字符串
     */
    public static String toJson(Object src);

    /**
     * 将传入的json字符串转换成T类型的对象返回
     * @param json 待转换的json字符串
     * @param clazz 结果类型的class对象
     * @param <T> t
     * @return t
     */
    public static <T> T fromJson(String json, Class<T> clazz);
}
```

### 日志工具（LogUtils）

```java
package com.szkingdom.koca.core.util;

public class LogUtils {
    /**
     * 判断是否开启debug级别
     */
    public static boolean isDebug();

    /**
     * 输出info级别日志
     */
    public static void info(String msg);
    public static void info(String format, Object arg);
    public static void info(String format, Object arg1, Object arg2);
    public static void info(String format, Object... arguments);
    public static void info(String msg, Throwable t);

    /**
     * 输出debug级别日志
     */
    public static void debug(String msg);
    // ... 其他重载方法

    /**
     * 输出warn级别日志
     */
    public static void warn(String msg);
    // ... 其他重载方法

    /**
     * 输出trace级别日志
     */
    public static void trace(String msg);
    // ... 其他重载方法

    /**
     * 输出error级别日志
     */
    public static void error(String msg);
    // ... 其他重载方法
}
```

### 序列化工具（SeqUtils）

```java
package com.szkingdom.koca.core.util;

public class SeqUtils {
    /**
     * 获取随机且唯一的uuid
     */
    public static String uuid();
}
```

### 类型工具（TypeUtils）

```java
package com.szkingdom.koca.core.util;

public final class TypeUtils {
    /**
     * 判断是否为原生数据类型
     */
    public static boolean isPrimitive(String type);

    /**
     * 获取原生数据类型的Class对象
     */
    public static Class<?> getPrimitiveClass(String type);

    /**
     * 判断是否为包装类型（Integer/Long...等）
     */
    public static boolean isWrapClass(Class<?> clazz);

    /**
     * 检查传入的class对象是否为java类型
     */
    public static boolean isJavaClass(Class<?> clazz);

    /**
     * 检查传入的class对象是否为自定义JavaBean类型
     */
    public static boolean isBeanClass(Class<?> clazz);

    /**
     * 判断clazz是否为Map类型
     */
    public static boolean isMapType(Class<?> clazz);

    /**
     * 判断clazz是否为java.util.List类型
     */
    public static boolean isListType(Class<?> clazz);

    /**
     * 判断clazz是否为java.util.Set类型
     */
    public static boolean isSetType(Class<?> clazz);

    /**
     * 判断clazz是否为数组类型
     */
    public static boolean isArray(Class<?> clazz);

    /**
     * 判断是否为集合类型
     */
    public static boolean isCollectionType(Class<?> clazz);

    /**
     * 判断clazz是否为基础数据类型，包括：原生数据类型、原生数据类型对应的包装类型、String类型
     */
    public static boolean isBaseType(Class<?> clazz);
}
```

### Web 工具（WebUtils）

```java
package com.szkingdom.koca.core.util;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public final class WebUtils {
    /**
     * 判断是否Ajax请求
     * @param request 请求
     * @return 是否为Ajax请求
     */
    public static boolean isAjax(HttpServletRequest request);

    /**
     * 获取请求体中流式数据
     * @param request 请求
     * @return 流式数据字符串
     */
    public static String getApplicationData(HttpServletRequest request);

    /**
     * 获取发起请求客户端ip地址
     * @param request 请求
     * @return ip地址
     */
    public static String getRemoteIp(HttpServletRequest request);

    /**
     * 获取请求体中键值对的参数
     * @param request 请求
     * @return 参数Map
     */
    public static Map<String, Object> getParameters(HttpServletRequest request);
}
```

### 对象复制工具（BeanUtils）

```java
package com.szkingdom.koca.core.util;

import java.util.List;

public final class BeanUtils {
    private BeanUtils() {

    }

    /**
     * 复制List对象
     * 主要支持ArrayList, PageList 对象转换
     * @param sources list 来源
     * @param targetClass 目标list泛型类型
     * @param <S> 来源类型
     * @param <T> 目标类型
     * @return List
     */
    public static <S, T> List<T> copyListProperties(List<S> sources, Class<T> targetClass);

    /**
     * 对象属性复制
     * @param source 源对象
     * @param targetClass 目标类型
     * @param <S> 源类型
     * @param <T> 目标类型
     * @return 目标对象 target
     */
    public static <S, T> T copyProperties(S source, Class<T> targetClass);
}
```

#### 使用示例

```java
import com.szkingdom.koca.core.util.BeanUtils;

// 复制单个对象
UserDto dto = BeanUtils.copyProperties(userEntity, UserDto.class);

// 复制列表
List<UserDto> dtoList = BeanUtils.copyListProperties(userEntityList, UserDto.class);
```
