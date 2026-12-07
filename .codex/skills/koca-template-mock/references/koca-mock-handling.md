---
name: koca-mock-handling
description: KOCA TEMPLATE 项目中 Mock 数据的创建、配置和使用方法。
---

## 编写指南

KOCA TEMPLATE 使用 vite-plugin-mock 进行 mock 数据处理，支持本地和线上两种模式。Mock 服务采用 Node.js 中间件进行参数拦截，便于开发时查看请求参数和响应结果。

### 1. Mock 接口创建

**文件位置：**
- 在项目根目录下的 `mock` 文件夹内新建文件
- 文件会自动注册，排除以 `_` 开头的文件夹及文件
- 文件新增后会自动更新，不需要手动重启

**基本格式：**
```ts
import { resultSuccess, requestParams } from '../_util';
import { MockMethod } from 'vite-plugin-mock';

export default [
  {
    url: '/api/admin/menu-exec/query',
    timeout: 1000,
    method: 'post',
    response: (request: requestParams) => {
      return resultSuccess(fakerMenuList);
    },
  },
] as MockMethod[];
```

**启用 Mock：**
- 修改 `VITE_USE_MOCK` 的值可开启或关闭使用 mock 数据（默认关闭）

### 2. Mock 响应类型

**成功返回数据：**
```ts
import { resultSuccess, requestParams } from '../_util';
import { MockMethod } from 'vite-plugin-mock';

export default [
  {
    url: 'xxxx',
    timeout: 1000,
    method: 'post',
    response: (request: requestParams) => {
      return resultSuccess(result);
    },
  },
] as MockMethod[];
```

**失败返回：**
```ts
import { resultError, requestParams } from '../_util';
import { MockMethod } from 'vite-plugin-mock';
import { ResultEnum } from '@szkingdom.koca/template/enums';

export default [
  {
    url: 'xxxx',
    timeout: 1000,
    method: 'post',
    response: (request: requestParams) => {
      return resultError('Token Expired!', { code: ResultEnum.TIMEOUT as number });
    },
  },
] as MockMethod[];
```

**分页查询数据返回：**
```ts
import { resultPageSuccess, requestParams } from '../_util';
import { MockMethod } from 'vite-plugin-mock';

const demoList = (() => {
  const result: any[] = [];
  for (let index = 0; index < 60; index++) {
    result.push({
      id: `${index}`,
      beginTime: '@datetime',
      endTime: '@datetime',
      address: '@city()',
      name: '@cname()',
      'no|100000-10000000': 100000,
      'status|1': ['正常', '启用', '停用'],
    });
  }
  return result;
})();

export default [
  {
    url: 'xxxx',
    timeout: 1000,
    method: 'get',
    response: ({ query }: requestParams) => {
      const { page = 1, pageSize = 20 } = query;
      return resultPageSuccess({page, pageSize, demoList});
    },
  },
] as MockMethod[];
```

**注意：** mock 的值可以直接使用 [mockjs](https://github.com/nuysoft/Mock/wiki) 的语法。

### 3. Mock 接口格式

```ts
{
  url: string; // mock 接口地址
  method?: MethodType; // 请求方式
  timeout?: number; // 延时时间
  statusCode: number; // 响应状态码
  response: ((opt: { // 响应结果
      body: any;
      query: any;
  }) => any) | object;
}
```

**requestParams 接口定义：**
```ts
export interface requestParams {
  url: string; // 接口地址
  body: any; // 请求体
  headers?: { authorization?: string }; // 请求头
  query: any; // 查询字符串参数
}
```

### 4. 参数获取

- **GET 接口：** 使用 `({ query }) => { }` 获取查询参数
- **POST 接口：** 使用 `({ body }) => { }` 获取请求体

**示例：**
```ts
// GET 请求
response: ({ query }: requestParams) => {
  const { page = 1, pageSize = 20 } = query;
  // ...
}

// POST 请求
response: ({ body }: requestParams) => {
  const { username, password } = body;
  // ...
}
```

### 5. Mock 匹配规则

如果接口匹配到 mock，则会优先使用 mock 进行响应。匹配基于 `url` 字段。

**示例：**
```ts
// API 调用
import { httpClient } from '@szkingdom.koca/template/utils';

export function loginApi(params: LoginParams) {
  return httpClient.post<LoginResultModel>(
    '/api/login',  // 会匹配到下方 mock 的 url
    params
  );
}

// Mock 配置
export default [
  {
    url: '/api/login',
    timeout: 1000,
    method: 'POST',
    response: () => {
      const someMockData = {}
      return resultPageSuccess(someMockData);
    },
  },
] as MockMethod[];
```

### 6. 移除 Mock 接口

当后台接口已经开发完成，只需要删除或注释掉对应的 mock 函数即可。

**示例：**
```ts
// 删除或注释掉这段代码
// export default [
//   {
//     url: '/api/login',
//     timeout: 1000,
//     method: 'POST',
//     response: () => {
//       const someMockData = {}
//       return resultPageSuccess(someMockData);
//     },
//   },
// ] as MockMethod[];
```

### 7. 注意事项

- **util 工具函数：** `_util` 中的 `resultSuccess`、`resultError`、`resultPageSuccess` 只作为服务处理结果数据使用，可以不用。如需使用可自行封装，需要将对应的字段改为接口的返回结构
- **Mock.js 语法：** mock 的值可以直接使用 mockjs 的语法，如 `'@datetime'`、`'@city()'`、`'@cname()'` 等
- **自动更新：** mock 文件夹内的文件新增后会自动更新，不需要手动重启，可以在代码控制台查看日志信息
