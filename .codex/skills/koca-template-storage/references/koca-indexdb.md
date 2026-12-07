---
name: koca-indexdb
description: KOCA TEMPLATE 项目中使用 IndexedDB 进行客户端大量结构化数据存储的方法。
---

## 编写指南

当需要在客户端存储大量结构化数据（包括文件/二进制大型对象）时，KOCA TEMPLATE 推荐使用 Dexie.js 库来封装 IndexedDB。

### 1. 安装和引入

项目推荐使用 [dexie](https://dexie.org/)，它封装了 IndexedDB，提供了简洁的 API。

### 2. 创建数据库和表

**定义数据表结构：**

```ts
import Dexie, { Table } from 'dexie';

export interface Friend {
  id?: number;
  name: string;
  age: number;
}

export class AppDataBase extends Dexie {
  friends!: Table<Friend>;

  constructor() {
    super('FriendsDatabase');
    this.version(1).stores({
      friends: '++id, name, age', // Primary key and indexed props
    });
  }
}

export const db = new AppDataBase();
```

**说明：**
- `++id` 表示自增主键
- `name, age` 表示可索引的属性
- 数据库名称：`FriendsDatabase`
- 版本号：`1`

### 3. 在 Vue 组件中使用

**引入数据库和响应式查询：**

```vue
<script lang="ts" setup>
import { db, Friend } from '@@szkingdom.koca/template/db/db';
import { liveQuery } from 'dexie';
import { useObservable } from '@vueuse/rxjs';
import { reactive, ref } from 'vue';

const friend = reactive({
  friendName: '',
  friendAge: 18,
});

const status = ref('');

// 使用 liveQuery 创建响应式查询
// ts类型不匹配解决方案：https://github.com/dexie/Dexie.js/issues/1461
const friendList = useObservable<Friend[]>(liveQuery(() => db.friends.toArray()) as any);
```

**添加数据：**

```ts
async function addFriend() {
  try {
    // 向friend表添加数据
    const id = await db.friends.add({
      name: friend.friendName,
      age: friend.friendAge,
    });
    status.value = `Friend ${friend.friendName} successfully added. Got id ${id}`;
    // Reset form:
    friend.friendName = '';
    friend.friendAge = 18;
  } catch (err) {
    status.value = `Failed to add ${friend.friendName}: ${err}`;
  }
}
```

### 4. 响应式数据绑定

**使用 `liveQuery` 和 `useObservable` 实现响应式：**

```ts
// liveQuery 会自动监听数据库变化并更新响应式数据
const friendList = useObservable<Friend[]>(
  liveQuery(() => db.friends.toArray()) as any
);
```

**在模板中使用：**

```vue
<template>
  <kui-table :items="items" :data="friendList" />
</template>
```

### 5. 使用场景

- **大量结构化数据存储**：需要存储大量结构化数据时
- **文件/二进制数据存储**：需要存储文件或二进制大型对象时
- **离线数据缓存**：需要离线访问的数据缓存
- **复杂查询需求**：需要复杂查询和索引的场景

### 6. 注意事项

- **类型问题**：使用 `liveQuery` 时，如果遇到 TypeScript 类型不匹配，参考 [Dexie.js issue #1461](https://github.com/dexie/Dexie.js/issues/1461)
- **数据库版本**：修改表结构时需要升级版本号
- **存储限制**：IndexedDB 存储容量较大，但仍有浏览器限制
- **异步操作**：所有数据库操作都是异步的，需要使用 `async/await`
