---
name: bex-kjdp
description: KJDP Bex 开发指南。调用遗留的 KJDP 系统服务。
---

## KJDP Bex 开发

KJDP Bex 通过远程调用访问遗留的 KJDP 系统，自动进行数据格式转换。

**引入依赖：**

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-bex</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.base</groupId>
    <artifactId>koca-client</artifactId>
</dependency>
```

### 配置 KJDP 服务

在 `resources/config` 目录下创建 `http.yml`：

```yaml
koca:
  auth:
    enabled: false
  registry:
    type: local
  client:
    services:
      - name: sys3
        type: kjdp
        instances:
          - address: 127.0.0.1:8083
      - name: sys4
        type: kjdp
        instances:
          - address: 127.0.0.1:8084
  http:
    defaultService:
      kjdp: sys3
```

**配置说明：**

| 配置项 | 说明 |
|--------|------|
| name | 服务名 |
| type | 服务类型：kjdp |
| address | 服务地址 |
| defaultService.kjdp | 默认 KJDP 服务名 |

### Bex 配置

假设调用服务号为 `YG000101` 的业务，该业务有三个参数：岗位ID、岗位名称、标志。

```xml
<bexs>
    <kjdp-bex api="kjdp-test" id="kjdp-test" name="KJDP测试"
              service="YG000101" dataSource="kjdp1">
        <request>
            <param code="POST_ID" name="岗位ID" type="string" required="true"/>
            <param code="POST_NAME" name="岗位名称" type="string" required="true"/>
            <param code="MAINTAIN_FLAG" name="标志" type="string" required="true"/>
        </request>
    </kjdp-bex>
</bexs>
```

**配置说明：**

#### KJDP/KJAX/JROS Bex 专用属性

| 配置项 | 必填 | 说明 |
|--------|------|------|
| service | Y | KJDP 服务号 |
| dataSource | Y | HTTP 服务名（对应 http.yml 中的 services） |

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
curl -X POST -d '{"POST_ID":"1001","POST_NAME":"开发工程师","MAINTAIN_FLAG":"@"}' \
  http://127.0.0.1:8080/api/kjdp-test
```

### 其他类型

KJDP Bex 还支持 `kjax-bex` 和 `jros-bex`，配置方式相同：

```xml
<kjax-bex api="kjax-test" id="kjax-test" name="KJAX测试"
          service="SERVICE001" dataSource="kjdp1">
    <request>
        <!-- 参数配置 -->
    </request>
</kjax-bex>

<jros-bex api="jros-test" id="jros-test" name="JROS测试"
          service="SERVICE002" dataSource="kjdp1">
    <request>
        <!-- 参数配置 -->
    </request>
</jros-bex>
```
