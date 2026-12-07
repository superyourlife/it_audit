---
name: koca-hooks-event
description: KOCA TEMPLATE 项目中 event 类型 Hooks 的使用方法，包括窗口尺寸监听、事件监听、页面滚动等功能。
---

## 编写指南

event 类型的 Hooks 提供事件监听和窗口相关的功能，包括窗口尺寸监听、DOM 事件监听、页面滚动等。

### createBreakpointListen

窗口尺寸监听，此函数只执行一次，传入的参数 `fn` 会随着窗口尺寸变动多次执行。

**定义：**

```ts
createBreakpointListen(fn?: (opt: CreateCallbackParams) => void)

export interface CreateCallbackParams {
  screen: ComputedRef<sizeEnum | undefined>; // 屏幕总尺寸代称，sizeEnum XL, SM, MD, XS 等
  width: ComputedRef<number>; // 屏幕尺寸对应宽度
  realWidth: ComputedRef<number>; // 屏幕实际宽度
  screenEnum: typeof screenEnum; // 屏幕尺寸枚举
  screenMap: Map<sizeEnum, number>; // 屏幕尺寸数值Map
  sizeEnum: typeof sizeEnum; // 屏幕尺寸数值枚举
}
```

**使用示例：**

```ts
// Monitor screen breakpoint information changes
createBreakpointListen(({ screenMap, sizeEnum, width }) => {
  const lgWidth = screenMap.get(sizeEnum.LG);
  if (lgWidth) {
    isMobile.value = width.value - 1 < lgWidth;
  }
  handleRestoreState();
});
```

**使用场景：**
- 需要响应式监听窗口尺寸变化
- 需要根据屏幕尺寸切换布局
- 需要实现响应式设计

### useBreakpoint

获取屏幕尺寸 `screenRef`，屏幕宽度区间 `widthRef`，屏幕尺寸枚举 `screenEnum`，屏幕实际宽度 `realWidthRef`。

**返回值：**
- `screenRef`: 屏幕尺寸（响应式）
- `widthRef`: 屏幕宽度区间（响应式）
- `screenEnum`: 屏幕尺寸枚举
- `realWidthRef`: 屏幕实际宽度（响应式）

**定义：**

```ts
export function useBreakpoint() {
  return {
    screenRef: computed(() => unref(globalScreenRef)),
    widthRef: globalWidthRef,
    screenEnum,
    realWidthRef: globalRealWidthRef,
  };
}
```

**使用示例：**

```ts
import { useBreakpoint } from '@szkingdom.koca/template/hooks';

const { widthRef, screenEnum } = useBreakpoint();
if (unref(widthRef) <= screenEnum.MD || el.offsetHeight === 0) {
  useTimeoutFn(() => {
    resizeFn();
  }, 30);
}
```

**使用场景：**
- 需要获取当前屏幕尺寸信息
- 需要根据屏幕尺寸条件判断
- 需要实现响应式布局

### useEventListener

事件监听，返回移除事件函数。

**定义：**

```ts
useEventListener({
  el = window,
  name,
  listener,
  options,
  autoRemove = true,
  isDebounce = true,
  wait = 80,
}: UseEventParams): { removeEvent: RemoveEventFn }
```

**参数说明：**
- `el`: 监听的目标元素，默认为 `window`
- `name`: 事件名称
- `listener`: 事件处理函数
- `options`: 事件选项（如 `capture`、`once` 等）
- `autoRemove`: 默认为 `true`，是否自动移除事件监听
- `isDebounce`: 默认为 `true`，是否防抖
- `wait`: 防抖延迟时间，默认为 `80` 毫秒

**使用示例：**

```ts
import { useEventListener } from '@szkingdom.koca/template/hooks';

useEventListener({
  el: document,
  name: 'mouseup',
  listener: () => {
    if (state.isMoving) {
      resume();
    }
  },
});
```

**使用场景：**
- 需要监听 DOM 事件
- 需要监听窗口事件（resize、scroll 等）
- 需要在组件卸载时自动清理事件监听

### useScrollTo

使用该 hooks 可自动将页面滚动定位，返回两个函数 `start()` 和 `stop()`，分别代表滚动、结束滚动。

**定义：**

```ts
useScrollTo({ el, to, duration = 500, callback }: ScrollToParams)

export interface ScrollToParams {
  el: any;  // 滚动的容器
  to: number; // 滚动到的位置
  duration?: number; // 滚动动画的时间
  callback?: () => any; // 滚动完后的回调函数
}
```

**使用示例：**

```ts
import { useScrollTo } from '@szkingdom.koca/template/hooks';

nextTick(() => {
  const wrap = unref(scrollbar.wrap);
  if (!wrap) {
    return;
  }
  const { start } = useScrollTo({
    el: wrap,
    to,
    duration,
  });
  start();
});
```

**使用场景：**
- 需要平滑滚动到指定位置
- 需要滚动到页面顶部或底部
- 需要在容器内滚动到指定元素

### useWindowSizeFn

窗口大小改变的钩子函数。

**定义：**

```ts
useWindowSizeFn<T>(fn: Fn<T>, wait = 150, options?: WindowSizeOptions)
```

**参数说明：**
- `fn`: 窗口大小改变时的回调函数
- `wait`: 防抖延迟时间，默认为 `150` 毫秒
- `options`: 选项对象，可包含 `immediate` 等

**使用示例：**

```ts
import { useWindowSizeFn } from '@szkingdom.koca/template/hooks';

useWindowSizeFn(
  () => {
    calcContentHeight();
  },
  50,
  { immediate: true },
);
```

**使用场景：**
- 需要监听窗口大小变化
- 需要在窗口大小改变时重新计算布局
- 需要实现响应式布局

### 注意事项

- 所有事件监听 hooks 会在组件卸载时自动清理，无需手动移除
- `useBreakpoint` 返回的值都是响应式的，需要使用 `unref` 或 `.value` 访问
- `useScrollTo` 需要传入有效的 DOM 元素，确保在元素挂载后使用
- `useWindowSizeFn` 默认会防抖，避免频繁触发回调
