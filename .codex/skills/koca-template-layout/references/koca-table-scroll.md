---
name: koca-table-scroll
description: KOCA TEMPLATE 项目中表格高度自适应的实现方法，包括 kui-page 组件和 useTableScroll hook 的使用。
---

## 编写指南

对于查询管理页面，要求表格高度固定且随窗口大小变化。KOCA TEMPLATE 提供了两种方式来实现表格高度自适应。

### 1. 使用 kui-page 组件

**适用场景：** 使用 kui-page 组件开发的查询管理页面

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-page>
      <!-- kui-page 会自动处理表格高度 -->
      <kui-table :data="tableData"></kui-table>
    </kui-page>
  </PageWrapper>
</template>
```

**关键点：**
- 将 `kui-page` 嵌套在 `PageWrapper` 组件中
- `kui-page` 会自动处理内部表格的高度自适应
- 必须使用 `fixedHeight contentFullHeight` 属性

### 2. 使用 useTableScroll hook

**适用场景：** 非 kui-page 开发的页面，需要手动处理表格高度

**实现方式：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout>
      <template #header>
        <!-- 头部内容，如查询表单 -->
      </template>
      <kui-table ref="tableRef" :data="tableData"></kui-table>
    </kui-layout>
  </PageWrapper>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useTableScroll } from '@szkingdom.koca/template/hooks';
import type { ComponentRef } from '@szkingdom.koca/template';

const tableRef = ref<ComponentRef>();
useTableScroll(tableRef);
</script>
```

**Hook 签名：**
```ts
function useTableScroll(tablePageElRef: Ref<ComponentRef>): void
```

**参数说明：**
- `tablePageElRef`：表格组件的 ref 引用，类型为 `Ref<ComponentRef>`

**使用步骤：**
1. 在模板中为表格组件添加 `ref` 属性
2. 在 script 中导入 `useTableScroll` hook
3. 创建表格的 ref 引用
4. 调用 `useTableScroll(tableRef)` 传入表格引用

### 3. 完整示例

**使用 kui-page 的完整示例：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-page>
      <template #search>
        <!-- 查询表单 -->
        <kui-form>
          <!-- 表单内容 -->
        </kui-form>
      </template>
      <kui-table :data="tableData" :columns="columns"></kui-table>
    </kui-page>
  </PageWrapper>
</template>
```

**使用 useTableScroll 的完整示例：**
```vue
<template>
  <PageWrapper fixedHeight contentFullHeight>
    <kui-layout is-block>
      <template #header>
        <kui-form>
          <!-- 查询表单 -->
        </kui-form>
      </template>
      <kui-table 
        ref="tableRef" 
        :data="tableData" 
        :columns="columns"
      ></kui-table>
    </kui-layout>
  </PageWrapper>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useTableScroll } from '@szkingdom.koca/template/hooks';
import type { ComponentRef } from '@szkingdom.koca/template';

const tableRef = ref<ComponentRef>();
const tableData = ref([]);
const columns = [];

useTableScroll(tableRef);
</script>
```

### 4. 注意事项

- **PageWrapper 属性：** 必须使用 `fixedHeight contentFullHeight` 属性组合
- **kui-page 优先：** 如果使用 kui-page 组件，它会自动处理表格高度，无需手动调用 hook
- **ref 引用：** 使用 useTableScroll 时，必须正确设置表格组件的 ref
- **布局结构：** 表格通常放在 kui-layout 的主内容区或 kui-page 中
- **窗口变化：** 表格高度会自动响应窗口大小变化
