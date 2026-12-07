---
name: koca-http-request
description: 使用 KOCA 平台封装的数据请求库（$http 或 httpClient）进行 API 调用。
---

## 编写指南

KOCA 平台提供了统一的数据请求接口，支持 Vue 组件和普通的 JS/TS 文件。

### 1. 在 Vue 组件中使用
在 Vue 组件中，可以通过 `proxy.$http`（组合式 API）或 `this.$http`（选项式 API）访问请求方法。

```vue
<script lang="ts" setup>
import { getCurrentInstance } from 'vue';

const { proxy } = getCurrentInstance()!;

async function fetchData() {
  try {
    // 使用 GET 请求
    const resp = await proxy.$http.get("demo/project");
    const { code, msg, data } = resp;
  } catch (e) {
    console.error(e);
  }
}
</script>
```

### 2. 在 JS/TS 文件中使用
在非 Vue 组件文件中，直接从 `@szkingdom.koca/template/utils` 导入 `httpClient`。

```ts
import { httpClient } from '@szkingdom.koca/template/utils'

export const getMenuList = async () => {
  const { data } = await httpClient.post<getMenuListResultModel>(
    'admin/queryMenu',
    { type: 'all' }
  )
  return data
}
```

### 3. 支持的请求方法
所有请求方法都遵循以下定义：
`httpMethod<T>(url: string, data?: any, option?: IKocaOptions): Promise<IKocaResponse<T>>`

- **get**: `get(url, data, option)`
- **post**: `post(url, data, option)`
- **put**: `put(url, data, option)`
- **patch**: `patch(url, data, option)`
- **delete**: `delete(url, data, option)`

### 4. 响应结构
默认情况下，请求返回 `IKocaResponse<T>` 对象，包含：
- `code`: 状态码
- `msg`: 提示信息
- `data`: 业务数据
- `level`: 消息级别
