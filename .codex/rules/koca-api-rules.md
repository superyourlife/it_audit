---
trigger: always_on
---

# 接口请求规范

## 接口请求方式（推荐）

使用 `httpClient` 进行接口调用

## 接口返回格式

### 后端请求返回格式

后端接口返回的原始数据结构：

```json
{
  "code": "0", // 业务状态码，"0" 表示成功，非 "0" 表示失败
  "msg": "请求处理成功", // 提示信息
  "detail": "", // 详细信息（可选）
  "head": {}, // 响应头信息（可选）
  "body": [] // 业务数据，可能是数组、对象或其他类型
}
```

### 经前端框架处理后的数据格式说明

后端返回的数据，会经过koca template的`request.adaptor.ts` 的 `responseFormatter` 处理。

比如：
我们通过如下方式请求：

```ts
const res = httpClient.post("xxx", {});
```

**`res`对应的就是处理后的数据，格式示例：**

- **普通接口返回JSON（非文件下载）**
  ```json
  {
    "response": {
      // 完整的 Axios 响应对象
      "data": {
        "code": "0",
        "msg": "请求处理成功",
        "detail": "",
        "body": [] // 从后端接口返回的body中提取，可能是数组、对象或其他类型
      },
      "status": 200,
      "statusText": "OK",
      "headers": {},
      "config": {},
      "request": {}
    },
    "code": "0", // 从后端接口返回的code提取
    "msg": "请求处理成功", // 从后端接口返回的msg 提取
    "detail": "", // 从后端接口返回的detail 提取
    "total": 5, // 可能不存在，从后端接口返回的body.length或total中提取
    "data": [] // 从后端接口返回的body中提取，可能是数组、对象或其他类型
  }
  ```

#### JSON接口示例

`responseFormatter` 会根据 后端返回的数据中`body` 的类型进行不同处理：

- **body 是数组**：

  ```json
  {
    "code": "0",
    "msg": "请求处理成功",
    "total": 3, // total = body.length
    "data": [{ "id": 1 }, { "id": 2 }, { "id": 3 }] // data = body
  }
  ```

- **body 是对象且包含 total 和 data**：（分页场景）

  ```json
  {
    "code": "0",
    "msg": "请求处理成功",
    "total": 100,
    "data": [{ "id": 1 }, { "id": 2 }]
  }
  ```

- **body 是其他类型**：`data = 后端返回的body`

  ```json
  {
    "code": "0",
    "msg": "请求处理成功",
    "data": { "id": 1, "name": "test" } // 该对象对应后端返回的body
  }
  ```

  ```json
  {
    "code": "0",
    "msg": "请求处理成功",
    "data": "" // 该对象对应后端返回的body
  }
  ```

- **body 不存在**:
  ```json
  {
    "code": "0",
    "msg": "请求处理成功"
  }
  ```

### 错误处理规则

1. **业务错误码判断**：
   - 在 `interceptorsResponse` 中，如果 后端返回的数据中`code !== "0"`，会触发 `Promise.reject(data)`
   - 错误会被 `errorFormatter` 处理，并显示错误提示

2. **HTTP 状态码判断**：
   - `status >= 200 && status < 300`：正常状态码
   - 其他状态码会根据 `VALIDATE_STATUS` 进行特殊处理（如 401 会话过期）

3. **成功判断标准**：
   - HTTP status code 在 200-299 范围内
   - **且** 后端返回的数据中`code === "0"`

4. **自动错误提示机制**：
   - **默认行为**：所有接口错误都会自动通过 `errorFormatter` 显示错误提示
   - 错误提示的触发场景：
     - HTTP 状态码在 200-299 范围内，但 后端返回的数据中`code !== "0"`（业务错误）
     - HTTP 状态码不在 200-299 范围内（如 4xx、5xx）
     - 网络错误（断网、超时等）
   - 错误消息的优先级：
     1. `error.msg` 或 `error.message`（后端返回的错误信息）
     2. `error.response.data.msg` 或 `error.response.data.message`（服务器错误信息）
     3. HTTP 状态码和状态文本（如 "404: Not Found"）
     4. 网络错误信息（如 "ECONNABORTED: timeout"）
   - 错误提示显示方式：
     - 如果 `option.msgDuration === 0`：显示持久化的错误提示（需要手动关闭）
     - 否则：显示普通错误提示（默认 3 秒后自动关闭）

### 文件下载标准方法

**标准文件下载方式（推荐）**：

当设置 `downloadFile: true` 时，框架会自动处理文件下载：

- 自动设置 `responseType: "blob"`
- 自动从响应头 `content-disposition` 中提取文件名
- 使用 `js-file-download` 库自动触发浏览器下载
- **无需手动调用下载函数**

```typescript
// 方式一：使用 $http（Vue 组件中）
this.$http.post("/api/download", data, { downloadFile: true });

// 方式二：使用 httpClient（TypeScript 文件中）
import { httpClient } from "@szkingdom.koca/template/utils";
await httpClient.post("/api/download", data, { downloadFile: true });
```

**自定义文件名下载方式**：

如果需要自定义文件名或特殊处理，可以手动处理 Blob 数据：

```typescript
import { httpClient } from "@szkingdom.koca/template/utils";
import fileDownload from "js-file-download";

// 下载接口调用（设置 responseType: "blob"，不设置 downloadFile）
const response = await httpClient.post("/api/download", data, {
  responseType: "blob",
  // 注意：不设置 downloadFile: true，否则框架会自动下载
});

// 方式一：使用 js-file-download（推荐）
fileDownload(response.data as Blob, "自定义文件名.xlsx");

// 方式二：手动创建下载链接
const url = window.URL.createObjectURL(response.data as Blob);
const link = document.createElement("a");
link.href = url;
link.download = "自定义文件名.xlsx";
document.body.appendChild(link);
link.click();
document.body.removeChild(link);
window.URL.revokeObjectURL(url);
```

**注意事项**：

1. **自动下载**：设置 `downloadFile: true` 时，框架会自动从响应头提取文件名并触发下载，无需手动处理
2. **响应头文件名**：后端需要在响应头中设置 `Content-Disposition: attachment; filename="文件名.xlsx"`

#### 文件下载接口示例

返回格式

```json
{
    "response": {},        // 完整的 Axios 响应对象
    "data": Blob,         // 文件数据（Blob 类型）
    "msg": "",            // 从 response.data.msg 提取（可选）
    "code": "0"           // 从 response.data.code 提取（可选）
}
```
