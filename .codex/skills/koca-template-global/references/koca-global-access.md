---
name: koca-global-access
description: KOCA TEMPLATE 项目中在组件和 TypeScript 文件中获取全局方法和数据的方式。
---

## 编写指南

KOCA TEMPLATE 框架提供了多种方式获取全局方法和数据，包括在 Vue 组件中使用 `useGlobal` hook，以及在 TypeScript 文件中直接导入。

### 1. 框架提供的全局方法和数据

框架在全局属性上绑定了以下方法和数据：

```ts
declare interface GlobalPropertiesApi {
  $http: (typeof import("@szkingdom.koca/template/utils"))["httpClient"];
  $message: (typeof import("element-plus"))["ElMessage"];
  $notify: (typeof import("element-plus"))["ElNotification"];
  $msgbox: (typeof import("element-plus"))["ElMessageBox"];
  $messageBox: (typeof import("element-plus"))["ElMessageBox"];
  $alert: (typeof import("element-plus"))["ElMessageBox"]["alert"];
  $confirm: (typeof import("element-plus"))["ElMessageBox"]["confirm"];
  $prompt: (typeof import("element-plus"))["ElMessageBox"]["prompt"];
  $loading: (typeof import("element-plus"))["ElLoadingService"];
  $dict: import("@szkingdom.koca/template/store/modules/dict").DictStoreType;
  $app: import("@szkingdom.koca/template/store/modules/app").AppStoreType;
  $user: import("@szkingdom.koca/template/store/modules/user").UserStoreType;
  $permission: import("@szkingdom.koca/template/store/modules/permission").PermissionStoreType;
  $storage: ResponsiveStorage;
  $config: ProjectConfig;
}
```

### 2. 在组件中获取全局方法或数据

在 Vue 3 Composition API 中，使用 `useGlobal` hook 获取全局方法和数据：

```vue
<script lang="ts" setup>
  import { useI18n, useGlobal } from "@szkingdom.koca/template/hooks";

  async function initDays() {
    // 使用全局 http 客户端发送请求
    await useGlobal()?.$http.post(getApiList.value.calendarInitializeVo, params);

    // 获取全局 app store
    const appStore = useGlobal()?.$app;
  }
</script>
```

**useGlobal 实现原理：**

```ts
// hooks/useGlobal.ts
import { getCurrentInstance } from "vue";

export function useGlobal<GlobalPropertiesApi>() {
  const {
    appContext: {
      config: { globalProperties },
    },
  } = getCurrentInstance() as unknown as ICurrentInstance;
  return globalProperties;
}
```

### 3. 在 TypeScript 文件中获取全局方法或数据

在 TypeScript 文件中（非组件），不能使用 `useGlobal`，需要直接导入：

**通信方法：**

```ts
// 导入 http 客户端
import { httpClient } from "@szkingdom.koca/template/utils";

// 使用 httpClient 发送请求
httpClient.post("/api/endpoint", data);
```

**Store 数据：**

```ts
// 导入 store 实例（无需组件上下文）
import {
  useDictStoreWithOut,
  usePermissionStoreWithOut,
  useAppStoreWithOut,
  useUserStoreWithOut,
} from "@szkingdom.koca/template/store";

// 获取 store 实例
const appStore = useAppStoreWithOut();
const userStore = useUserStoreWithOut();
const dictStore = useDictStoreWithOut();
const permissionStore = usePermissionStoreWithOut();

// 使用 store
const appSettings = appStore.getAppSettings;
const userInfo = userStore.getUserInfo;
```

### 4. Options API 中的使用方式

使用 Options API 开发代码时，仍可以通过 `this` 获取全局数据或方法：

```vue
<script lang="ts">
  export default {
    methods: {
      async fetchData() {
        // 通过 this 访问全局方法
        await this.$http.post("/api/endpoint", data);

        // 通过 this 访问全局 store
        const appStore = this.$app;
        const userStore = this.$user;
      },
    },
  };
</script>
```

### 5. 使用场景

- **组件中使用**：在 Vue 组件的 `<script setup>` 中使用 `useGlobal()` 获取全局方法和数据
- **工具函数中使用**：在 TypeScript 工具函数中直接导入 `httpClient` 或 store 实例
- **适配器中使用**：在请求适配器等配置文件中使用 `useXXXStoreWithOut()` 获取 store
- **Options API 兼容**：在 Options API 组件中继续使用 `this.$xxx` 方式访问

### 6. 注意事项

- **useGlobal 限制**：`useGlobal` 只能在 Vue 组件的 setup 函数中使用，因为它依赖于 `getCurrentInstance()`
- **TypeScript 文件**：在非组件的 TypeScript 文件中，必须使用直接导入的方式，不能使用 `useGlobal`
- **Store 导入**：使用 `useXXXStoreWithOut()` 可以在组件外部获取 store 实例，`WithOut` 后缀表示不需要组件上下文
- **向后兼容**：Options API 中仍可使用 `this.$xxx` 方式，保持与 Vue 2 的兼容性
