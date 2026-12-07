---
name: koca-hooks-core
description: KOCA TEMPLATE 项目中 core 类型 Hooks 的使用方法，包括组件属性获取、生命周期钩子、ref 管理和定时器封装。
---

## 编写指南

core 类型的 Hooks 提供核心功能，包括组件属性获取、生命周期管理、ref 管理和定时器封装。

### useAttrs

使用 `useAttrs` 获取组件标签上的属性。

**定义：**

```ts
interface Params {
  excludeListeners?: boolean; // 是否排除事件
  excludeKeys?: string[];  // 排除属性名
  excludeDefaultKeys?: boolean; // 是否排除默认属性，即class和style
}
useAttrs(params: Params = {})
```

**参数说明：**
- `excludeListeners`: 默认为 `false`，是否排除事件监听器
- `excludeKeys`: 需要排除的属性名数组
- `excludeDefaultKeys`: 默认为 `true`，是否排除默认属性（class 和 style）

**使用示例：**

```ts
import { useAttrs } from '@szkingdom.koca/template/hooks';

const attrs = useAttrs();
return () => {
  const propsData = { ...unref(attrs), ...props } as Recordable;
  return <el-dialog {...propsData}>{extendSlots(slots)}</el-dialog>;
};
```

**使用场景：**
- 需要透传组件属性到子组件
- 需要合并组件属性和 props
- 在 JSX 中使用组件属性

### onMountedOrActivated

组件渲染完成或激活的钩子函数，接收一个函数作为参数。

**定义：**

```ts
onMountedOrActivated(hook: Fn)
```

**使用场景：**
- 需要在组件挂载或激活时执行操作
- 适用于 keep-alive 缓存的组件
- 需要在组件显示时重新初始化数据

### useRefs

`useRefs` 用于给列表设置和获取列表 ref。

**返回值：**
- `refs`: ref 对象集合
- `setRefs`: 设置 ref 的函数

**使用示例：**

```vue
<template>
  <ul :class="`${prefixCls}-list`" v-show="!getIsNotData" ref="scrollWrap">
    <li
      :ref="setRefs(index)"
      v-for="(item, index) in searchResult"
      :key="item.path"
      :data-index="index"
    >
      <div :class="`${prefixCls}-list__item-text`"></div>
    </li>
  </ul>
</template>

<script lang="ts" setup>
import { useRefs } from '@szkingdom.koca/template/hooks';
const [refs, setRefs] = useRefs();
</script>
```

**使用场景：**
- 需要动态管理列表项的 ref
- 需要批量操作列表中的 DOM 元素
- 需要获取列表中特定项的引用

### useTimeoutFn

定时器，对 `setTimeout` 函数进行了封装，对比原生的 `setTimeout`，使用 `useTimeoutFn`，开发者无需再清除定时器，会内部处理。

**定义：**

```ts
/**
 * 定时器
 * @param handle 定时器回调事件
 * @param wait 定时时间
 * @param native 是否需要清除定时器
 * @returns
 */
useTimeoutFn(handle: Fn<any>, wait: number, native = false)
```

**参数说明：**
- `handle`: 定时器回调函数
- `wait`: 延迟时间（毫秒）
- `native`: 默认为 `false`，是否需要清除定时器

**使用示例：**

```ts
import { useTimeoutFn } from '@szkingdom.koca/template/hooks';

onMounted(() => {
  const { timeout } = props;
  timeout &&
    useTimeoutFn(() => {
      init();
    }, timeout);
});
```

**使用场景：**
- 需要延迟执行某些操作
- 需要定时刷新数据
- 需要在组件卸载时自动清理定时器

### 注意事项

- `useAttrs` 返回的属性是响应式的，需要使用 `unref` 或 `.value` 访问
- `useTimeoutFn` 会在组件卸载时自动清理，无需手动清除
- `useRefs` 返回的 `setRefs` 函数需要在模板中使用，不能直接调用
