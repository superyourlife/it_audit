---
name: bex-multi-call
description: Bex 多聚合调用。单次请求并行或串行调用多个 Bex 接口。
---

## Bex 多聚合调用

客户端发起单个请求，框架并行或串行调用多个 Bex 接口，返回聚合结果。

### 请求配置

**接口 URL：** `/multiapi`

**配置 URL 前缀：**

```yaml
koca:
  bex:
    web:
      api:
        multi-path: /multiapi     # 默认值
```

### 请求格式

```json
{
    "concurrent": true,
    "bexList": [
        {
            "api": "cf-confirm-check-biz-lock",
            "head": {},
            "body": {
                "name": "zhangsan",
                "age": 2
            }
        },
        {
            "api": "cf-confirm-check-biz-lock1",
            "body": {
                "code": "icode"
            }
        }
    ]
}
```

**字段说明：**

| 字段 | 类型 | 说明 | 默认值 |
|------|------|------|--------|
| concurrent | boolean | 是否并行执行，true 并行，false 串行 | true |
| bexList | array | Bex 调用列表 | - |
| bexList[].api | string | Bex api code | - |
| bexList[].head | object | Bex 请求头 | {} |
| bexList[].body | object | Bex 请求数据体 | - |

### 响应格式

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "detail": "",
    "head": {},
    "body": {
        "cf-confirm-check-biz-lock": {
            "code": "0",
            "msg": "请求处理成功",
            "detail": "",
            "head": {},
            "body": [
                {
                    "code1": "oh, zhangsan say hello",
                    "name": "2.00"
                }
            ]
        },
        "cf-confirm-check-biz-lock1": {
            "code": "0",
            "msg": "请求处理成功",
            "detail": "",
            "head": {},
            "body": {
                "mockUser": {
                    "iCode": "oh, icode say hello"
                }
            }
        }
    }
}
```

**响应结构说明：**
- `body` 为 Map 结构
- key 为 bex api code
- value 为对应 bex 的执行结果

### 并行调用示例

```json
{
    "concurrent": true,
    "bexList": [
        {"api": "getUserInfo", "body": {"userId": "001"}},
        {"api": "getUserOrders", "body": {"userId": "001"}},
        {"api": "getUserAssets", "body": {"userId": "001"}}
    ]
}
```

### 串行调用示例

```json
{
    "concurrent": false,
    "bexList": [
        {"api": "step1", "body": {"data": "1"}},
        {"api": "step2", "body": {"data": "2"}},
        {"api": "step3", "body": {"data": "3"}}
    ]
}
```

### 部分请求失败处理

聚合调用中，如果某个 Bex 调用失败，不影响其他 Bex 的执行。

**单个 Bex 失败示例：**

```json
{
    "code": "0",
    "msg": "请求处理成功",
    "body": {
        "api1": {
            "code": "0",
            "msg": "成功",
            "body": {"data": "result1"}
        },
        "api2": {
            "code": "E001",
            "msg": "业务异常",
            "body": null
        },
        "api3": {
            "code": "0",
            "msg": "成功",
            "body": {"data": "result3"}
        }
    }
}
```

### 使用场景

1. **并行获取用户相关数据**：同时获取用户信息、订单、资产等
2. **串行执行业务流程**：按顺序执行多个步骤的业务操作
3. **批量处理**：单次请求调用多个独立的业务接口
