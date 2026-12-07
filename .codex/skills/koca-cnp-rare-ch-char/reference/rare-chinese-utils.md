---
name: rare-chinese-utils
description: 生僻字工具类。提供生僻字判断、UTF-8/GB18030 与 GBK 伪码互转功能。
---

## 生僻字工具类

koca-rare-chinese 组件提供生僻字处理能力，在系统存储、跨系统报文或文件传输过程中保证生僻字信息的完整性。

### Maven 依赖

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-rare-chinese</artifactId>
</dependency>
```

### 核心概念

GBK 伪码标识符：以 `H 为前缀（反引号 + H），将生僻字转换为 GBK 伪码形式表示。

例如：生僻字 "䶮" 转换为 GBK 伪码形式：`H4DAE

### API 方法

#### 判断是否包含生僻字

```java
import com.szkingdom.koca.rucc.RareChineseUtils;

public static boolean containsRareCharacter(String text)
```

**参数**：待检测的字符串
**返回**：包含生僻字返回 true，否则返回 false

```java
import com.szkingdom.koca.rucc.RareChineseUtils;
// 生僻字 - 返回 true
RareChineseUtils.containsRareCharacter("䶮");      // true
RareChineseUtils.containsRareCharacter("𬱖");      // true
RareChineseUtils.containsRareCharacter("崔龿");    // true

// 非生僻字 - 返回 false
RareChineseUtils.containsRareCharacter("你好");    // false
RareChineseUtils.containsRareCharacter("!@#$%");  // false
```

#### UTF-8 字符串转 GBK 伪码

```java
public static String utf8ToGbk(String text)
```

**参数**：UTF-8 编码的字符串
**返回**：GBK 伪码字符串，生僻字以 `Hxxx 形式表示

```java
import com.szkingdom.koca.rucc.RareChineseUtils;

// 生僻字会被转码
String c1 = RareChineseUtils.utf8ToGbk("张𬱖。，,.");
// 结果: "张`H2CC56。，,."

// 非生僻字保持不变
String c2 = RareChineseUtils.utf8ToGbk("你好");
// 结果: "你好"

// 另一个示例
String str = new String(hexStringToBytes("E5B494E9BEBF"), StandardCharsets.UTF_8);
// str = "崔龿"
String result = RareChineseUtils.utf8ToGbk(str);
// result = "崔`H9FBF"
```

#### GB18030 字符串转 GBK 伪码

```java
public static String gb18030ToGbk(String text)
```

**参数**：GB18030 编码的字符串
**返回**：GBK 伪码字符串

```java
import com.szkingdom.koca.rucc.RareChineseUtils;
import static java.nio.charset.StandardCharsets.*;

String str = new String(hexStringToBytes("B4DE82359138"), GB18030);
// str = "崔龿"
String result = RareChineseUtils.gb18030ToGbk(str);
// result = "崔`H9FBF"
```

#### GBK 伪码转 UTF-8

```java
public static String gbkToUtf8(String input)
```

**参数**：GBK 伪码字符串
**返回**：UTF-8 编码的原始字符串

```java
import com.szkingdom.koca.rucc.RareChineseUtils;

// 解码生僻字
String s1 = RareChineseUtils.gbkToUtf8("张`H2CC56。，,.");
// 结果: "张𬱖。，,."

// 非生僻字保持不变
String s2 = RareChineseUtils.gbkToUtf8("你好");
// 结果: "你好"

// 验证编码
String s = RareChineseUtils.gbkToUtf8("崔`H9FBF");
byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
String hex = bytesToHex(bytes);
// hex = "E5B494E9BEBF"
```

#### GBK 伪码转 GB18030

```java
public static String gbkToGb18030(String input)
```

**参数**：GBK 伪码字符串
**返回**：GB18030 编码的原始字符串

```java
import com.szkingdom.koca.rucc.RareChineseUtils;
import static java.nio.charset.StandardCharsets.*;

// 解码生僻字
String s1 = RareChineseUtils.gbkToGb18030("张`H2CC56。，,.");
// 结果: "张𬱖。，,."

// 验证编码
String s = RareChineseUtils.gbkToGb18030("崔`H9FBF");
byte[] bytes = s.getBytes(GB18030);
String hex = bytesToHex(bytes);
// hex = "B4DE82359138"
```

### 辅助方法

```java
// 十六进制字符串转字节数组
byte[] hexStringToBytes(String hexString)

// 字节数组转十六进制字符串
String bytesToHex(byte[] bytes)
```

### 使用场景

| 场景 | 编码方向 | 方法 |
|------|----------|------|
| 存储到只支持 GBK 的系统 | UTF-8 → GBK 伪码 | `utf8ToGbk()` |
| 从 GBK 系统读取数据 | GBK 伪码 → UTF-8 | `gbkToUtf8()` |
| 跨系统报文传输 | 编码/解码 | 根据目标系统选择 |
| 判断是否需要处理 | 检测生僻字 | `containsRareCharacter()` |
