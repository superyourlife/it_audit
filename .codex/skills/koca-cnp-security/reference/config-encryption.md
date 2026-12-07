---
name: config-encryption
description: KOCA 属性加解密功能，支持对配置文件中的敏感信息（如数据库密码、Redis密码）进行加密存储，提供SM4、AES等加解密算法。
---

## 属性加解密

### 概述

项目中通常有许多配置项，例如数据库连接密码、Redis 连接密码等敏感信息。KOCA 提供属性加解密模块对配置中的属性进行加解密处理，保护存储在配置文件中数据的安全性。

在应用启动阶段，加载配置过程中会根据规则获取配置文件的加密字段，并解密替换到 Spring 上下文中。

### 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-web</artifactId>
</dependency>

<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-crypto</artifactId>
</dependency>
```

### 加密算法配置

```yaml
koca:
  crypto:
    type: sm4                              # 加解密算法，默认sm4
    secretKey: xxxxx                       # 密钥key
    aes:
      secretKeyLength: 32                  # AES密钥长度，默认16
      cipherAlgorithm: AES/CBC/PKCS5Padding  # AES算法模式，默认AES/CBC/PKCS5Padding
```

### 加密配置格式

**重要：bootstrap.yml 中的内容不支持加密。**

将加密后的密文使用 `ENC()` 包裹：

```yaml
koca:
  jdbc:
    defaultDataSourceId: default
    dataSources:
      - id: default
        pool:
          url: jdbc:oracle:thin:@10.202.63.26:1521/orclpdb
          username: koca_admin_dev
          password: ENC(yPifx11c1yHOdnB7aQw02w==)
          initialSize: 5
          minIdle: 10
          maxActive: 30
          maxWait: 60000
```

### 使用用户名作为密钥加密

对于 Redis 等配置，可以使用用户名作为密钥进行加密：

**配置示例：**

```yaml
spring:
  redis:
    host: 10.202.63.xx
    port: 6379
    username: default
    password: ENC(9G4xTK5Ikm8T2ZF8jvktHw==)

koca:
  crypto:
    key-map:
      spring.redis.password: spring.redis.username
      koca.jdbc.data-sources[0].pool.password: koca.jdbc.data-sources[0].pool.username
      koca.jdbc.data-sources[1].pool.password: koca.jdbc.data-sources[1].pool.username
    type: sm4
```

**配置说明：**

- `key-map` 配置需要以用户名为密钥进行加密的配置项映射
- 格式：`密文配置路径: 用户名配置路径`
- 如 Redis 配置中，解密时以 `default` 为密钥把 `ENC()` 里面的密文进行解密

### 密文获取方式

#### 方式一：使用加密工具

KOCA 提供图形化加密工具和命令行工具：

- 图形化界面：KOCA 官网工具处下载
- 命令行工具：`koca-encrypt.jar`

#### 方式二：使用代码生成

```java
import com.szkingdom.koca.core.util.CryptoUtils;

public class EncryptTool {
    public static void main(String[] args) {
        String plaintext = "123456";
        String key = "default";  // 用户名作为密钥

        // SM4 加密
        String ciphertext = CryptoUtils.encryptSm4(plaintext, key);
        System.out.println("密文: ENC(" + ciphertext + ")");
    }
}
```

#### 方式三：使用 CryptoUtils 工具类

```java
import com.szkingdom.koca.core.util.CryptoUtils;

public class CryptoExample {
    /**
     * SM4 加密
     */
    public static String encryptSm4(String plaintext) {
        return CryptoUtils.encryptSm4(plaintext);
    }

    /**
     * SM4 解密
     */
    public static String decryptSm4(String ciphertext) {
        return CryptoUtils.decryptSm4(ciphertext);
    }

    /**
     * 使用指定密钥加密
     */
    public static String encryptWithKey(String plaintext, String key) {
        return CryptoUtils.encryptSm4(plaintext, key);
    }
}
```

### 加密算法说明

KOCA 支持多种加解密算法：

| 算法 | 说明 |
|------|------|
| sm4 | 国密 SM4 算法，默认 |
| sm3 | 国密 SM3 哈希算法 |
| sm2 | 国密 SM2 非对称加密 |
| aes | AES 对称加密 |
| des | DES 对称加密 |
| md5 | MD5 哈希算法 |
| sha1/sha2/sha3 | SHA 系列哈希算法 |

### CryptoAlgorithm 工厂类使用

```java
import com.szkingdom.koca.core.crypto.CryptoAlgorithmFactory;
import com.szkingdom.koca.core.crypto.CryptoAlgorithm;

public class CryptoFactoryExample {
    public void encrypt() {
        // 获取默认算法（SM4）
        CryptoAlgorithm defaultAlgorithm = CryptoAlgorithmFactory.getAlgorithm();

        // 获取指定算法
        CryptoAlgorithm sm4Algorithm = CryptoAlgorithmFactory.getAlgorithm("sm4");
        CryptoAlgorithm aesAlgorithm = CryptoAlgorithmFactory.getAlgorithm("aes");

        // 加密
        String encrypted = sm4Algorithm.encrypt("plaintext");

        // 解密
        String decrypted = sm4Algorithm.decrypt(encrypted);
    }
}
```

### 多数据源密码加密示例

```yaml
koca:
  jdbc:
    defaultDataSourceId: default
    dataSources:
      - id: default
        pool:
          url: jdbc:oracle:thin:@host1:1521/orcl
          username: user1
          password: ENC(encrypted_password_1)
      - id: secondary
        pool:
          url: jdbc:oracle:thin:@host2:1521/orcl
          username: user2
          password: ENC(encrypted_password_2)

  crypto:
    key-map:
      koca.jdbc.data-sources[0].pool.password: koca.jdbc.data-sources[0].pool.username
      koca.jdbc.data-sources[1].pool.password: koca.jdbc.data-sources[1].pool.username
    type: sm4
```

### 注意事项

1. **bootstrap.yml 不支持加密**：加密配置只能放在 application.yml 或其他配置文件中
2. **密钥管理**：生产环境建议使用环境变量或配置中心管理密钥
3. **密文格式**：密文必须使用 `ENC()` 包裹，如 `ENC(encrypted_value)`
4. **算法一致性**：加密和解密必须使用相同的算法和密钥
