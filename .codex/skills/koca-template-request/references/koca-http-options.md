---
name: koca-http-options
description: 配置 KOCA 数据请求的个性化参数，包括 Loading 样式、超时时间、成功提示和文件下载。
---

## 编写指南

在调用 `$http` 或 `httpClient` 方法时，可以通过第三个参数 `options` (类型为 `IKocaOptions`) 来定制请求行为。

### 1. 加载样式 (waiting_tip)
控制请求过程中的 Loading 状态展示。
- `0`: 无提示
- `1`: ElementUI-Loading 样式
- `2`: 进度条提示（nprogress 插件）[默认]

```ts
// 取消 Loading 提示
this.$http.post(url, params, { waiting_tip: 0 });
```

### 2. 请求超时 (timeout)
设置单个接口的超时时间（单位：ms）。优先级高于全局配置。

```ts
this.$http.post(url, params, { timeout: 10000 });
```

### 3. 成功消息提示 (successMsg)
设置请求成功后自动弹出的提示消息。

```ts
// 仅支持成功消息提示
this.$http.post(url, params, { successMsg: "操作成功" });
```
> **注意**：如果 `projectSetting` 中 `showReviewRequestMsg` 为 `true`，`successMsg` 会被接口返回的 `msg` 字段覆盖。

### 4. 文件下载 (downloadFile)
将请求模式切换为文件下载。

```ts
this.$http.post(url, params, { downloadFile: true });
```

### 5. 其他常用参数
- `headers`: 自定义请求头。
- `joinPrefix`: 是否自动拼接请求前缀（默认 `true`）。
- `isReturnNativeResponse`: 是否返回原生 Axios 响应。
- `isTransformResponse`: 是否转换响应结果（通常用于处理标准 KOCA 响应格式）。
