---
name: bex-webservice
description: Bex WebService 调用。通过 SOAP 协议调用 Bex 服务。
---

## Bex WebService 调用

bex-webservice 基于已有的 Bex 接口提供 WebService（SOAP）调用支持。

### 服务端配置

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-bex-webservice</artifactId>
    <version>${koca.version}</version>
</dependency>
```

**服务地址：**

```
http://host:port/webservice/BexService?wsdl
```

### 客户端调用

客户端可以是任何编程语言，发送包含 bexId 和请求参数的 SOAP 请求。

#### SOAP 请求格式（完整结构）

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                 xmlns:soap="http://bex.szkingdom.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:doBex>
         <request>
         {
            "bexId": "test",
            "request": {
                "head": {},
                "body": {
                    "name": "lalal",
                    "value": 116000
                }
            }
         }
         </request>
      </soap:doBex>
   </soapenv:Body>
</soapenv:Envelope>
```

#### SOAP 请求格式（简化结构）

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                 xmlns:soap="http://bex.szkingdom.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:doBex>
         <request>
         {
            "bexId": "test",
            "request": {
                "name": "lalal",
                "value": 116000
            }
         }
         </request>
      </soap:doBex>
   </soapenv:Body>
</soapenv:Envelope>
```

### Java 客户端调用示例

```java
package com.szkingdom.sample.client;

import com.szkingdom.koca.core.protocol.Result;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class WebServiceClient {

    public Result<String> test(Map<String, Object> params) {
        try {
            URL url = new URL("http://localhost:8080/webservice/BexService?wsdl");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/xml;charset=UTF-8");
            connection.setDoInput(true);
            connection.setDoOutput(true);

            String soapRequest = getRequestSoap(params.get("userName").toString());
            connection.getOutputStream().write(soapRequest.getBytes(StandardCharsets.UTF_8));

            if (connection.getResponseCode() == 200) {
                InputStream in = connection.getInputStream();
                InputStreamReader inputStreamReader = new InputStreamReader(in);
                char[] buff = new char[1024];
                int len;
                StringBuilder result = new StringBuilder();
                while ((len = inputStreamReader.read(buff)) != -1) {
                    result.append(buff, 0, len);
                }
                return new Result<>(result.toString());
            } else {
                return new Result<>("调用bex接口失败，code: " + connection.getResponseCode());
            }
        } catch (IOException e) {
            return new Result<>("调用bex接口失败");
        }
    }

    private String getRequestSoap(String userName) {
        return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://bex.szkingdom.com/\">\n" +
                "   <soapenv:Header/>\n" +
                "   <soapenv:Body>\n" +
                "      <soap:doBex>\n" +
                "         <request>\n" +
                "\t{\n" +
                "\t\t\"bexId\":\"addUser\",\n" +
                "\t\t\"request\":{\n" +
                "\t\t\t\"userName\":\"" + userName + "\"\n" +
                "\t\t}\n" +
                "\t}\n" +
                "         </request>\n" +
                "      </soap:doBex>\n" +
                "   </soapenv:Body>\n" +
                "</soapenv:Envelope>";
    }
}
```

**导入包：**

```java
import com.szkingdom.koca.core.protocol.Result;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
```

### 字段说明

| 字段 | 说明 |
|------|------|
| bexId | Bex 接口的 api code |
| request.head | 请求头信息 |
| request.body | 请求参数（可直接写业务参数，省略 head 和 body 包装） |

### 调用示例

**请求参数：**

```json
{
    "userName": "testUser"
}
```

**SOAP 请求：**

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                 xmlns:soap="http://bex.szkingdom.com/">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:doBex>
         <request>
         {
            "bexId": "addUser",
            "request": {
                "userName": "testUser"
            }
         }
         </request>
      </soap:doBex>
   </soapenv:Body>
</soapenv:Envelope>
```
