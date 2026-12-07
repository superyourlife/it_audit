---
name: bex-kcbp
description: KCBP Bex 开发指南。调用 LBM（Kingdom Business Message）服务。
---

## KCBP Bex 开发

KCBP Bex 用于调用 LBM 服务，通过消息队列与后端系统通信。

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-bex</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-kcbp</artifactId>
</dependency>
```

### 配置 KCBP 连接

```yaml
koca:
  kcbp:
    default-service-id: kcbp01
    services:
      - id: kcbp01
        load-balance: ha
        servers:
          - servername: KCBP01
            host: 10.202.63.14
            port: 21000
            send-queue: req_zhang
            receive-queue: ans_zhang
            username: KCXP00
            password: 888888
            minIdle: 5
            maxIdle: 10
            maxTotal: 20
```

**配置说明：**

| 配置项 | 说明 |
|--------|------|
| id | 服务 ID |
| load-balance | 负载均衡模式：ha（高可用） |
| host/port | 服务器地址和端口 |
| send-queue | 发送队列名 |
| receive-queue | 接收队列名 |
| username/password | 认证信息 |
| minIdle/maxIdle/maxTotal | 连接池配置 |

### Bex 配置

```xml
<bexs>
    <kcbp-bex api="kcbp-test" id="kcbp-test" name="KCBP测试"
              lbm="test2" dataSource="kcbp01">
        <request>
            <param code="key1" name="参数1" required="true" type="string"/>
            <param code="key2" name="参数2" required="true" type="string"/>
        </request>
    </kcbp-bex>
</bexs>
```

**配置说明：**

#### KCBP Bex 专用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| lbm | Y | 功能号 |
| dataSource | Y | KCBP 服务 ID（对应 koca.kcbp.services 配置） |

#### Bex 通用属性（所有类型共用）

| 配置项 | 必填 | 说明 |
|--------|------|------|
| api | Y | 接口 URL 路径 |
| id | N | Bex 标识，默认与 api 相同 |
| name | Y | 接口中文名称 |
| version | N | 版本号，默认 1.0 |
| apiType | N | API 类型，默认 "00" |
| allowEmptyString | N | 是否允许空字符串，默认 true |
| enableStoreLog | N | 是否支持调用日志存储，默认 true |

### 请求示例

```bash
curl -X POST -d '{"key1":"a","key2":"b"}' http://127.0.0.1:8080/api/kcbp-test
```

**响应示例：**

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "key1": "a",
        "key2": "b"
    }
}
```
