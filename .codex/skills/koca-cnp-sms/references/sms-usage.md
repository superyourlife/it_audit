---
name: sms-usage
description: KOCA短信模块的配置与使用，支持阿里云、腾讯云等多厂商，提供统一的发送接口。
---

## 依赖引入

```xml
<!-- 短信模块客户端 -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-sms-client</artifactId>
    <version>5.0.0</version>
</dependency>

<!-- 阿里云短信服务（可选） -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-sms-ali-provider</artifactId>
    <version>5.0.0</version>
</dependency>

<!-- 腾讯云短信服务（可选） -->
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-sms-tencent-provider</artifactId>
    <version>5.0.0</version>
</dependency>
```

## 配置说明

### 阿里云短信配置

```yaml
koca:
  sms:
    default-provider: ali
    ali:
      access-key-id: xxx
      access-key-secret: xxx
      sign-name: xxx
      template-code: xxx
```

## 构建短信消息

```java
import com.szkingdom.koca.sms.model.TemplateSmsMessage;
import com.szkingdom.koca.sms.model.template.TemplateParam;
import java.util.ArrayList;
import java.util.List;

TemplateSmsMessage templateSmsMessage = new TemplateSmsMessage();
templateSmsMessage.setMobile("15817466760");

List<TemplateParam> templateParams = new ArrayList<>();
templateParams.add(new TemplateParam("code", "12345"));
templateSmsMessage.setTemplateParams(templateParams);

templateSmsMessage.setTemplateId("SMS_154950909");
```

## 发送短信

```java
import com.szkingdom.koca.sms.KocaSmsClient;
import com.szkingdom.koca.sms.model.response.SmsBaseResponse;
import org.springframework.beans.factory.annotation.Autowired;

@Autowired
private KocaSmsClient kocaSmsClient;

// 使用默认配置渠道发送
SmsBaseResponse send = kocaSmsClient.send(templateSmsMessage);

// 指定渠道发送
SmsBaseResponse send = kocaSmsClient.send("ali", templateSmsMessage);
```

## 业务扩展

### 自定义短信发送渠道

继承 `AbstractSmsSender` 接口实现自己的短信发送渠道。

### 消息前后置处理器

- `SmsMessagePreProcessor`：消息前置处理器
- `SmsMessagePostProcessor`：消息后置处理器

通过实现这两个接口可以在发送前后添加自定义业务逻辑。
