# 流程操作接口异常 detail 返回格式说明

## 后端原始响应结构

接口异常时，后端返回如下 JSON：

```json
{
  "code": "100100",
  "msg": "服务器异常",
  "detail": "{\"type\":\"confirm\",\"title\":\"提示\",\"content\":\"审批金额超限，是否继续？\"}",
  "head": { "level": "2" },
  "body": null
}
```

| 字段     | 类型   | 说明                                          |
|----------|--------|---------------------------------------------|
| `code`   | string | 错误码，正常为 `"0"`，异常时为其他值          |
| `msg`    | string | 错误简要描述                                  |
| `detail` | string | 详细异常信息，直接为普通字符串或 JSON 字符串   |
| `body`   | null   | 异常时固定为 `null`                           |

---

## detail 字段解析规则

`detail` 原始值为字符串，`useOperation` 内部的 `parseDetail` 函数直接尝试 `JSON.parse`：

- 解析成功 → 返回 **JSON 对象**
- 解析失败（不是合法 JSON）→ 返回**原始字符串**
- 原始值为空 → 返回 `null`

**① detail 为 JSON 字符串（结构化场景）：**

```
{"type":"confirm","title":"大额审批提醒","content":"本次审批金额超过10万元，是否确认继续？"}
```

**解析后结果：**

```json
{
  "type": "confirm",
  "title": "大额审批提醒",
  "content": "本次审批金额超过10万元，是否确认继续？"
}
```

**② detail 为普通字符串（非结构化场景）：**

```
单据已被锁定，无法审批
```

解析失败，原样返回该字符串。

---

## OperationResult 前端统一返回结构

所有流程操作接口（批准、否决、移交等）通过 `safePost` 统一包装，**不会 reject**，始终返回以下结构：

```ts
type OperationResult<T = any> = {
  success: boolean;     // true = 成功；false = 后端返回异常
  data: T | null;       // 成功时的业务数据
  code: string | null;  // 后端错误码
  msg: string | null;   // 后端错误简要信息
  detail: string | null | {
    type: string;       // 交互类型（见下方语义表）
    title: string;      // 弹窗标题
    content: string;    // 弹窗正文 / 终止提示文案
  };
};
```

### 三种返回示例

**① 成功**
```json
{ "success": true, "data": {}, "code": null, "msg": null, "detail": null }
```

**② 失败 — 结构化 detail**
```json
{
  "success": false,
  "data": null,
  "code": "100100",
  "msg": "服务器异常",
  "detail": { "type": "confirm", "title": "提示", "content": "审批金额超限，是否继续？" }
}
```

**③ 失败 — 普通字符串 detail**
```json
{
  "success": false,
  "data": null,
  "code": "100100",
  "msg": "服务器异常",
  "detail": "原始异常堆栈信息..."
}
```

---

## detail.type 语义与前端交互规则

| `detail.type` | 语义             | 前端行为                                                                                   |
|---------------|------------------|------------------------------------------------------------------------------------------|
| `reject`      | 后端主动终止流程 | `$message.error(detail.content)` 展示终止原因，操作中断                                   |
| `confirm`     | 需要用户二次确认 | 弹出确认框（`title` / `content` 为入参），用户**确认**后携带 `requestCount: 2` 重试；**取消**则静默中断 |
| 其他 / 无     | 普通异常         | `$message.error(msg)`                                                                    |

### confirm 重试机制

用户点击确认后，在原始 `params` 基础上合并 `{ requestCount: 2 }` 发起重试：

```ts
// retryFn 签名
(extra?: Record<string, any>) => Promise<OperationResult>

// 调用示例（以批准为例）
(extra) => handleApprove({ ...params, ...extra })
// 实际发出 params：{ taskId, specificBizDataMap, ..., requestCount: 2 }
```

后端可通过 `requestCount` 字段区分首次请求与用户确认后的重试。

---

## 后端抛出异常参考格式

后端在 TaskListener 中，`detail` 直接设置为字符串或 JSON 字符串：

```java
// reject：终止流程，展示原因
throw new WorkflowException("100100", "服务器异常",
    "{\"type\":\"reject\",\"title\":\"终止\",\"content\":\"单据已被锁定，无法审批\"}");

// confirm：需要用户二次确认
throw new WorkflowException("100100", "服务器异常",
    "{\"type\":\"confirm\",\"title\":\"大额审批提醒\",\"content\":\"本次审批金额超过10万元，是否确认继续？\"}");

// 普通错误：detail 为普通字符串
throw new WorkflowException("100100", "服务器异常", "单据状态异常，请刷新后重试");
```
