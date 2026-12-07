---
name: security-overview
description: KOCA 安全设计方案概述，涵盖数据验证、XSS/SQL注入防护、敏感数据保护、访问控制、安全审计等安全功能。
---

## 安全设计概述

### 数据完整性验证

#### 后端数据校验

后端通过 `javax.validation` 注解对输入内容进行多维度校验：

```java
import javax.validation.constraints.*;

public class UserDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度3-50位")
    private String username;

    @NotNull(message = "年龄不能为空")
    @Min(value = 1, message = "年龄最小为1")
    @Max(value = 150, message = "年龄最大为150")
    private Integer age;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;
}
```

#### Bex 参数校验

在 Bex 参数解析阶段会对配置的请求参数进行校验：

```yaml
# Bex 参数校验配置
koca:
  bex:
    param-validation:
      enabled: true
```

### XSS 防护

通过统一拦截器对输入数据进行 XSS 校验，支持表单请求、JSON 请求、GET 请求等多种方式。

```yaml
koca:
  security:
    xss:
      enabled: true
      # 白名单URL，这些URL不进行XSS校验
      ignored-url:
        - /api/rich-text/**
      # 自定义校验规则（可选）
      pattern:
```

**默认校验规则覆盖内容：**
- `<script>` 标签
- `javascript:` 协议
- `onerror`、`onload` 等事件属性
- 其他常见 XSS 攻击向量

### SQL 注入防护

#### Mybatis 规范写法

使用 Mybatis 的 `#{}` 参数绑定，防止 SQL 注入：

```java
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    // 正确：使用 #{} 参数绑定
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    // 错误：使用 ${} 字符串拼接（存在SQL注入风险）
    // @Select("SELECT * FROM user WHERE username = ${username}")
}
```

#### JdbcHelper 防护

JdbcHelper 内置 SQL 注入防护能力：

```java
import com.szkingdom.koca.jdbc.JdbcHelper;
import java.util.List;
import java.util.Map;

public class UserService {
    // JdbcHelper 使用参数化查询，自动防护SQL注入
    public List<Map<String, Object>> queryUsers(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        return JdbcHelper.queryForList(sql, username);
    }
}
```

### 敏感数据存储

对于存入数据库的敏感数据（如用户密码），采用 SM4 和 SM3 加盐结合的加密方式：

```java
import com.szkingdom.koca.core.crypto.algorithm.Sm4CryptoAlgorithm;
import com.szkingdom.koca.core.crypto.algorithm.Sm3CryptoAlgorithm;
import com.szkingdom.koca.core.util.CryptoUtils;

public class PasswordService {
    /**
     * 密码加密：SM3(SM4(password) + salt)
     */
    public String encryptPassword(String password, String salt) {
        // 先使用SM4加密
        String sm4Result = CryptoUtils.encryptSm4(password);
        // 再使用SM3加盐哈希
        return CryptoUtils.encryptSm3(sm4Result + salt);
    }

    /**
     * 密码校验
     */
    public boolean verifyPassword(String rawPassword, String encodedPassword, String salt) {
        String encrypted = encryptPassword(rawPassword, salt);
        return encrypted.equals(encodedPassword);
    }
}
```

### 日志敏感数据脱敏

通过扩展 Logback 输出，对指定字段内容进行加密：

```yaml
koca:
  log:
    sensitive:
      enabled: true
      # 需要脱敏的字段
      fields:
        - password
        - idCard
        - phone
        - bankCard
      # 脱敏策略
      strategy: encrypt  # encrypt(加密) 或 mask(掩码)
```

### 返回数据脱敏

Bex 返回数据脱敏功能，对敏感信息（如手机号、身份证号）进行脱敏处理：

```yaml
koca:
  bex:
    desensitization:
      enabled: true
      rules:
        - field: phone
          type: phone      # 手机号脱敏：138****1234
        - field: idCard
          type: idCard     # 身份证脱敏：110***********1234
        - field: bankCard
          type: bankCard   # 银行卡脱敏：6222****1234
        - field: name
          type: name       # 姓名脱敏：张*
        - field: email
          type: email      # 邮箱脱敏：a***@example.com
```

### 异常处理

对所有异常进行统一处理，包装数据库异常等敏感信息，不暴露表名、字段等：

```java
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.protocol.Result;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        // 数据库异常包装，不暴露敏感信息
        if (isDatabaseException(e)) {
            return Result.error("系统繁忙，请稍后重试");
        }
        // 业务异常直接返回
        if (e instanceof BizException) {
            return Result.error(e.getMessage());
        }
        return Result.error("系统异常");
    }
}
```

### 防重放攻击

使用数字签名方式对请求进行校验：

**前端请求签名流程：**
1. 获取加密密钥
2. 生成请求 UUID 和时间戳
3. 拼接签名内容：`body + userNo + uuid + timestamp`
4. 使用密钥进行签名

```javascript
// 前端签名示例
function signRequest(body, userNo, secretKey) {
    const uuid = generateUUID();
    const timestamp = Date.now();
    const signContent = JSON.stringify(body) + userNo + uuid + timestamp;
    const signature = hmacSha256(signContent, secretKey);

    return {
        headers: {
            'X-Request-Id': uuid,
            'X-Timestamp': timestamp,
            'X-Signature': signature
        }
    };
}
```

**后端验签示例：**

```java
import javax.servlet.http.HttpServletRequest;
import com.szkingdom.koca.core.util.CryptoUtils;

@Component
public class ReplayAttackInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, Object handler) {
        String requestId = request.getHeader("X-Request-Id");
        String timestamp = request.getHeader("X-Timestamp");
        String signature = request.getHeader("X-Signature");
        String body = getRequestBody(request);
        String userNo = getCurrentUserNo();

        // 校验时间戳（5分钟内有效）
        if (System.currentTimeMillis() - Long.parseLong(timestamp) > 5 * 60 * 1000) {
            throw new BizException("请求已过期");
        }

        // 校验请求ID是否重复
        if (isRequestIdUsed(requestId)) {
            throw new BizException("重复请求");
        }

        // 验证签名
        String signContent = body + userNo + requestId + timestamp;
        String expectedSignature = CryptoUtils.hmacSha256(signContent, getSecretKey());
        if (!expectedSignature.equals(signature)) {
            throw new BizException("签名验证失败");
        }

        return true;
    }
}
```

### 文件上传安全

统一上传接口进行文件校验：

```yaml
koca:
  file:
    upload:
      # 最大文件大小
      max-size: 10MB
      # 允许的文件类型
      allowed-types:
        - jpg
        - png
        - pdf
        - doc
        - docx
        - xls
        - xlsx
      # 禁止的文件类型
      forbidden-types:
        - exe
        - bat
        - sh
        - cmd
```

```java
import org.springframework.web.multipart.MultipartFile;
import com.szkingdom.koca.core.exception.BizException;

@Service
public class FileUploadService {
    public String upload(MultipartFile file) {
        // 校验文件大小
        if (file.getSize() > maxSize) {
            throw new BizException("文件大小超出限制");
        }

        // 校验文件类型
        String extension = getFileExtension(file.getOriginalFilename());
        if (!allowedTypes.contains(extension)) {
            throw new BizException("不支持的文件类型");
        }

        // 保存文件
        return saveFile(file);
    }
}
```
