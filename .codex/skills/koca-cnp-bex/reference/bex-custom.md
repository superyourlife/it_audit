---
name: bex-custom
description: 自定义 Bex 类型开发指南。扩展 Bex 引擎支持新的实现类型。
---

## 自定义 Bex 类型

Bex 引擎支持自定义扩展 Bex 类型，以满足特殊业务需求。

### 实现步骤

#### 1. 定义 Bex 类型类

```java
package com.szkingdom.sample.bex;

import com.szkingdom.koca.bex.entity.Bex;

public class MyBex extends Bex {

    private String my;

    public String getMy() {
        return my;
    }

    public void setMy(String my) {
        this.my = my;
    }
}
```

#### 2. 创建 Bex 解析器

使用 `@BexParser` 注解标记解析器：

```java
package com.szkingdom.sample.bex;

import com.szkingdom.koca.bex.config.parser.AbstractXmlBexParser;
import com.szkingdom.koca.bex.annotation.BexParser;
import com.szkingdom.koca.bex.config.entity.Bex;
import org.dom4j.Element;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

@BexParser
@Component
public class MyBexParser extends AbstractXmlBexParser<MyBex> {

    @Override
    protected void selfCheck(MyBex bex) {
        // 校验属性 my 是否有值
        if (ObjectUtils.isEmpty(bex.getMy())) {
            throw new IllegalArgumentException("my bex 的 my 属性不能为 null");
        }
    }

    @Override
    public String getName() {
        // 对应 XML 标签名
        return "my-bex";
    }

    @Override
    public MyBex parse(Element element) {
        return super.parseElement(element, MyBex.class);
    }
}
```

#### 3. 创建 Bex 执行器

使用 `@BexExecutor` 注解标记执行器：

```java
package com.szkingdom.sample.bex;

import com.szkingdom.koca.bex.config.entity.Bex;
import com.szkingdom.koca.bex.annotation.BexExecutor;
import com.szkingdom.koca.bex.executor.ServiceExecutor;
import com.szkingdom.koca.bex.bean.ServiceRequest;
import com.szkingdom.koca.bex.bean.ServiceResponse;
import org.springframework.stereotype.Component;

@BexExecutor(type = MyBex.class)
@Component
public class MyBexExecutor implements ServiceExecutor {

    @Override
    public ServiceResponse execute(ServiceRequest serviceRequest) {
        MyBex myBex = (MyBex) serviceRequest.getBex();
        // 执行业务逻辑
        ServiceResponse serviceResponse = new ServiceResponse();
        serviceResponse.setBody(myBex.getMy());
        return serviceResponse;
    }
}
```

### XML 配置使用

```xml
<bexs>
    <my-bex api="my-test" my="aaa" name="我的Bex">
    </my-bex>
</bexs>
```

### 请求示例

```bash
curl -X POST -d '{}' http://127.0.0.1:8080/api/my-test
```

**响应示例：**

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": "aaa"
}
```

### 核心接口说明

**BexParser 接口：**

| 方法 | 说明 |
|------|------|
| getName() | 返回 XML 标签名 |
| parse(Element) | 解析 XML 元素为 Bex 对象 |
| selfCheck(Bex) | 自定义校验逻辑 |

**ServiceExecutor 接口：**

| 方法 | 说明 |
|------|------|
| execute(ServiceRequest) | 执行 Bex 业务逻辑 |

## 自定义 Bex 参数解析器

Bex 引擎默认使用 JSON 参数解析器。对于性能要求更高或使用非 JSON 传输协议的场景，可以扩展自定义参数解析器。

### 使用场景

- 传输数据协议不是 JSON（如 Kgbp、Protobuf 等）
- 对性能有极高要求的场景（避免 JSON 解析损耗）

### 实现方式

实现 `BexArgumentResolver` 接口：

```java
package com.szkingdom.sample.resolver;

import com.szkingdom.koca.bex.resolver.BexArgumentResolver;
import com.szkingdom.koca.bex.config.entity.Bex;
import com.szkingdom.koca.bex.bean.GrpcRequest;
import org.springframework.stereotype.Component;

@Component
public class KgbpDataArgumentResolver implements BexArgumentResolver<KgbpData> {

    @Override
    public Object argumentResolver(Bex bex, GrpcRequest request) {
        // 对 KgbpData 类型的参数进行处理
        // ... 省略其它处理逻辑
        return request;
    }

    @Override
    public boolean support(Object obj) {
        return obj instanceof KgbpData;
    }
}
```

**接口说明：**

| 方法 | 说明 |
|------|------|
| argumentResolver(Bex, Object) | 解析参数，返回处理后的参数对象 |
| support(Object) | 判断是否支持处理该类型的参数 |
