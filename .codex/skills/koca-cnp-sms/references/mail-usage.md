---
name: mail-usage
description: KOCA邮件模块的配置与使用，支持SMTP协议发送文本、HTML格式邮件及附件。
---

## 依赖引入

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-mail</artifactId>
</dependency>
```

## 邮件配置

```yaml
koca:
  mail:
    type: koca                          # 全局配置加载器类型，默认为koca
    host: smtp.szkingdom.com            # 邮件服务地址
    port: 25                            # 邮件服务端口，默认25
    from: demo@szkingdom.com            # 发送邮箱地址
    username: demo                      # 服务器认证用户名
    password: 123456                    # 发送邮箱密码
    debug: false                        # 是否开启debug模式
    smtp:
      auth: false                       # 是否需要验证
      connectionTimeout: 30000          # 连接超时时间(毫秒)
      timeout: 30000                    # 接收超时时间(毫秒)
      writeTimeout: 30000               # 发送超时时间(毫秒)
      starttls:
        enabled: false                  # 是否开启starttls
      ssl:
        enabled: false                  # 是否开启SSL
        socketFactory:
          className: javax.net.ssl.SSLSocketFactory
          fallback: false
          port: 465
```

## 快速使用

```java
import com.szkingdom.koca.mail.MailSender;
import com.szkingdom.koca.mail.model.MailAccount;
import com.szkingdom.koca.mail.model.MailSmtp;
import com.szkingdom.koca.mail.model.MailConfig;
import com.szkingdom.koca.core.protocol.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.Collections;
import java.util.Set;

@Service
public class MailSendDemo {

    @Autowired
    private MailSender mailSender;

    // 发送文本邮件
    public Result<String> sendText() {
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendText(tos, "测试邮件", "这是一封测试邮件");
    }

    // 发送HTML邮件
    public Result<String> sendHtml() {
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendHtml(tos, "测试邮件", "<h1>这是一封Html测试邮件</h1>");
    }

    // 发送带附件邮件
    public Result<String> sendWithFile() {
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendText(tos, "测试邮件", "这是一封测试邮件", new File("D:\\test.txt"));
    }

    // 发送带抄送人邮件
    public Result<String> sendWithCC() {
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        Set<String> ccs = Collections.singleton("cc@szkingdom.com");
        return mailSender.sendText(tos, ccs, null, "测试邮件", "这是一封测试邮件");
    }

    // 使用自定义账户发送
    public Result<String> sendWithAccount() {
        MailAccount account = new MailAccount("otherUser@szkingdom.com", "password");
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendText(account, tos, "测试邮件", "这是一封测试邮件");
    }

    // 使用自定义SMTP配置发送
    public Result<String> sendWithSmtp() {
        MailSmtp smtp = new MailSmtp();
        smtp.setTimeout(30000L);
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendText(smtp, tos, "测试邮件", "这是一封测试邮件");
    }

    // 使用完整自定义配置发送
    public Result<String> sendWithConfig() {
        MailSmtp smtp = new MailSmtp();
        smtp.setTimeout(30000L);
        MailAccount account = new MailAccount("otherUser@szkingdom.com", "password");
        MailConfig config = new MailConfig("smtp.host.com", 54);
        config.setAccount(account);
        config.setSmtp(smtp);
        Set<String> tos = Collections.singleton("demo@szkingdom.com");
        return mailSender.sendText(config, tos, "测试邮件", "这是一封测试邮件");
    }
}
```

## MailSender接口关键方法

| 方法 | 说明 |
|------|------|
| `sendText(tos, subject, content)` | 发送文本邮件 |
| `sendText(tos, subject, content, files)` | 发送带附件的文本邮件 |
| `sendText(tos, ccs, bccs, subject, content)` | 发送带抄送/密送的文本邮件 |
| `sendHtml(tos, subject, content)` | 发送HTML邮件 |
| `send(account, ...)` | 使用自定义账户发送 |
| `send(config, ...)` | 使用完整自定义配置发送 |

## 全局配置加载器

用户未设置的参数会从全局配置补充。可通过实现 `GlobalMailConfigLoader` 接口自定义全局配置加载逻辑：

```java
import com.szkingdom.koca.mail.model.MailConfig;
import com.szkingdom.koca.mail.ext.GlobalMailConfigLoader;

public class CustomMailConfigLoader implements GlobalMailConfigLoader {

    @Override
    public MailConfig load() {
        // 自定义加载全局邮件配置
        return new MailConfig();
    }
}
```
