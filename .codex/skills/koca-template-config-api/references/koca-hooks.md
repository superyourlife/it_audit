---
name: koca-hooks
description: KOCA TEMPLATE 项目中 Hooks 函数的使用方法和功能说明。
---

## 编写指南

KOCA TEMPLATE 封装了一些 hooks，方便用户去集成或获取一些通用的功能。按照其功能 hooks 可划分为以下几种类型：component、core、event、setting、web。

### 1. 使用方法

```ts
import { useContentHeight } from '@szkingdom.koca/template/hooks';

bodyHeight() {
  const { contentHeight } = useContentHeight();
  return contentHeight.value;
}
```

### 2. component 类型 Hooks

提供关于组件的一些数据：pageHeight、pageWidth、contentHeight、contentWidth。

**usePageContext：**

```ts
import { usePageContext } from '@szkingdom.koca/template/hooks';

const { contentHeight, pageHeight, pageWidth, contentWidth } = usePageContext();
```

### 3. core 类型 Hooks

#### useAttrs

使用 `useAttrs` 获取组件标签上的属性：

```ts
import { useAttrs } from '@szkingdom.koca/template/hooks';

const attrs = useAttrs();
return () => {
  const propsData = { ...unref(attrs), ...props } as Recordable;
  return <el-dialog {...propsData}>{extendSlots(slots)}</el-dialog>;
};
```

**定义：**

```ts
interface Params {
  excludeListeners?: boolean; // 是否排除事件
  excludeKeys?: string[];  // 排除属性名
  excludeDefaultKeys?: boolean; // 是否排除默认属性，即class和style
}
useAttrs(params: Params = {})
```

`excludeDefaultKeys`: 默认为 `true`。排除属性：`excludeKeys` 与 `class` 和 `style` 合集。

#### onMountedOrActivated

组件渲染完成或激活的钩子函数，接收一个函数作为参数：

```ts
onMountedOrActivated(hook: Fn)
```

#### useRefs

`useRefs` 用于给列表设置和获取列表 ref：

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

#### useTimeoutFn

定时器，对 `setTimeout` 函数进行了封装，对比原生的 `setTimeout`，使用 `useTimeoutFn`，开发者无需再清除设计器，会内部处理：

```ts
/**
 * 定时器
 * @param handle 定时器回调事件
 * @param wait 定时事件
 * @param native 是否需要清除定时器
 * @returns
 */
useTimeoutFn(handle: Fn<any>, wait: number, native = false)
```

**例子：**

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

### 4. event 类型 Hooks

#### createBreakpointListen

窗口尺寸监听，此函数只执行一次，传入的参数 `fn` 会随着窗口尺寸变动多次执行：

```ts
createBreakpointListen(fn?: (opt: CreateCallbackParams) => void)

export interface CreateCallbackParams {
  screen: ComputedRef<sizeEnum | undefined>;// 屏幕总尺寸代称，sizeEnum XL, SM, MD, XS 等
  width: ComputedRef<number>; // 屏幕尺寸对应宽度
  realWidth: ComputedRef<number>; // 屏幕实际宽度
  screenEnum: typeof screenEnum; // 屏幕尺寸枚举
  screenMap: Map<sizeEnum, number>; // 屏幕尺寸数值Map
  sizeEnum: typeof sizeEnum; // 屏幕尺寸数值枚举
}
```

**例子：**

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

#### useBreakpoint

获取屏幕尺寸 `screenRef`，屏幕宽度区间 `widthRef`，屏幕尺寸枚举 `screenEnum`，屏幕实际宽度 `realWidthRef`：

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

**例子：**

```ts
import { useBreakpoint } from '@szkingdom.koca/template/hooks';
const { widthRef, screenEnum } = useBreakpoint();
if (unref(widthRef) <= screenEnum.MD || el.offsetHeight === 0) {
  useTimeoutFn(() => {
    resizeFn();
  }, 30);
}
```

#### useEventListener

事件监听，返回移除事件函数：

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

**例子：**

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

#### useScrollTo

使用该 hooks 可自动将页面滚动定位，返回两个函数 `start()` 和 `stop()`，分别代表滚动、结束滚动：

```ts
useScrollTo({ el, to, duration = 500, callback }: ScrollToParams)

export interface ScrollToParams {
  el: any;  // 滚动的容器
  to: number; // 滚动到的位置
  duration?: number; // 滚动发展的时间
  callback?: () => any; // 滚动完后的回调函数
}
```

**例子：**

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

#### useWindowSizeFn

窗口大小改变的钩子函数：

```ts
useWindowSizeFn<T>(fn: Fn<T>, wait = 150, options?: WindowSizeOptions)
```

**例子：**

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

### 5. setting 类型 Hooks

#### useGlobSetting

获取全局变量 `env` 变量：

```ts
useGlobSetting = (): Readonly<GlobConfig>

export interface GlobConfig {
  // Site title
  title: string; // 站点名
  //  Service interface url prefix
  urlPrefix?: string;
  // Project abbreviation
  shortName: string;
  logo?: string;
  collapsedLogo?: string;
  customConfig?: Recordable;
  moduleUrlPrefix?: Recordable;
}
```

**例子：**

```ts
import { useGlobSetting } from '@szkingdom.koca/template/hooks';
const { title, logo, collapsedLogo } = useGlobSetting();
```

#### useMenuSetting

获取菜单相关配置，如菜单当前的折叠状态，菜单类型，菜单宽度，菜单折叠出发按钮的位置等：

```ts
export function useMenuSetting() {
  return {
    setMenuSetting,
    toggleCollapsed,
    getMenuFixed,
    getRealWidth,
    getMenuType,
    getMenuMode,
    getShowMenu,
    getCollapsed,
    getMiniWidthNumber,
    getCalcContentWidth,
    getMenuWidth,
    getTrigger,
    getAboutus,
    getSplit,
    getMenuTheme,
    getCanDrag,
    getCollapsedShowTitle,
    getIsHorizontal,
    getIsSidebarType,
    getAccordion,
    getShowTopMenu,
    getShowHeaderTrigger,
    getTopMenuAlign,
    getMenuHidden,
    getIsTopMenu,
    getMenuBgColor,
    getShowSidebar,
    getIsMixMode,
    getIsMixSidebar,
    getCloseMixSidebarOnChange,
    getMixSideTrigger,
    getMixSideFixed,
    mixSideHasChildren,
  };
}
```

**例子：**

```ts
import { useMenuSetting } from '@szkingdom.koca/template/hooks';
const { getCollapsedShowTitle, getCollapsed } = useMenuSetting();
```

#### usePagePath

获取页面路径常量：

```ts
export function usePagePath(){
  const { BASE_HOME, BASE_LOGIN, ABOUTUS_PAGE, ERROR_PAGE } = pagePath;

  return {
    pagePath,
    BASE_HOME, // 首页url
    BASE_LOGIN, // 登录页url
    ABOUTUS_PAGE, // 关于页url
    ERROR_PAGE   // 错误页url
  }
}
```

**例子：**

```ts
import { usePagePath } from '@szkingdom.koca/template/hooks';

if (to.path === usePagePath().BASE_LOGIN) {
  // ...
}
```

#### useRootSetting

获取项目当前的配置：

```ts
import { useRootSetting } from '@szkingdom.koca/template/hooks';
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;
```

### 6. web 类型 Hooks

#### useDesign

获取类名前缀：

```ts
export function useDesign(scope: string) {
  return {
    prefixCls: `${values.prefixCls}-${scope}`,
    prefixVar: values.prefixCls,
  };
}
```

**例子：**

```ts
import { useDesign } from '@szkingdom.koca/template/hooks';
const { prefixCls } = useDesign('basic-title');
const getClass = computed(() => [
  prefixCls,
  { [`${prefixCls}-show-span`]: props.span && slots.default },
  { [`${prefixCls}-normal`]: props.normal },
]);
```

#### useFullContent

是否全屏展示内容：

```ts
import { useFullContent } from '@szkingdom.koca/template/hooks';
const { getFullContent } = useFullContent();

const { getShowMultipleTab } = useMultipleTabSetting();

const getShowTabs = computed(() => {
  return unref(getShowMultipleTab) && !unref(getFullContent);
});
```

#### useI18n

国际化：

```ts
import { useI18n } from '@szkingdom.koca/template/hooks';
const { t } = useI18n();

throw new Error(timeoutMsg || t('sys.api.apiRequestFailed'));
```

#### useMessage

用于创建提示消息：

```ts
/**
 * @description: message
 */
export function useMessage() {
  return {
    createMessage: Message,
    createConfirm,
  };
}
```

**例子：**

```ts
import { useMessage } from '@szkingdom.koca/template/hooks/web/useMessage';
const { createMessage } = useMessage();

createMessage.info({
  message: t('sys.app.menuLoading'),
  duration: 1,
});
```

#### useGo、useRedo

路由跳转钩子 `useGo`，页面刷新 `useRedo`：

```ts
import { useGo, useRedo } from '@szkingdom.koca/template/hooks';
const go = useGo();
const redo = useRedo();
function goAbout() {
  go(ABOUTUS_PAGE);
}

handler: () => redo(),
```

#### useTabs

多页签操作的相关钩子函数：

```ts
return {
  refreshPage // 刷新页面
  closeAll // 关闭全部
  closeLeft // 关闭左侧页签
  closeRight // 关闭右侧页签
  closeOther // 关闭其他页签
  closeCurrent // 关闭当前页签
  close  // 关闭某个页面
  setTitle // 设置页签显示文字
  updatePath
};
```

**例子：**

```ts
const { refreshPage } = useTabs();

async function handleRedo() {
  loading.value = true;
  await refreshPage();
  setTimeout(() => {
    loading.value = false;
    // Animation execution time
  }, 1200);
}
```

#### useXss

xss 防御：

```ts
import xss, { getDefaultWhiteList } from 'xss';
import projectSetting from '/@/settings/projectSetting';

export function useXss() {
  const defaultWhiteList = getDefaultWhiteList();

  const addWhiteAttr = (attrList) => {
    for (const key in defaultWhiteList) {
      defaultWhiteList[key]?.push(...attrList);
    }
  };

  addWhiteAttr(['style', 'class']);

  return (html: string) =>
    xss(html, Object.assign({ whiteList: defaultWhiteList }, projectSetting.xssOptions || {}));
}
```

**例子：**

```ts
const xss = useXss()
const dangerHtml = '<img src="some/path" onerror="alert(\'error\')">'
const safeHtml = xss(dangerHtml)
```

#### useGlobal

获取全局方法或数据：

```ts
// hooks/useGlobal.ts
import { getCurrentInstance } from 'vue';
export function useGlobal<GlobalPropertiesApi>() {
  const {
    appContext: {
      config: { globalProperties },
    },
  } = getCurrentInstance() as unknown as ICurrentInstance;
  return globalProperties;
}
```

**例子：**

```ts
<script lang="ts" setup>
import { useI18n, useGlobal } from '@szkingdom.koca/template/hooks';
async function initDays() {
  await useGlobal()?.$http.post(getApiList.value.calendarInitializeVo, params);
  const appStore = userGlobal()?.$app;
}
</script>
```

### 7. 使用场景

- **组件数据获取**: 使用 `usePageContext` 获取页面尺寸信息
- **事件监听**: 使用 `useEventListener` 监听 DOM 事件
- **路由操作**: 使用 `useGo`、`useRedo` 进行路由跳转和刷新
- **多页签操作**: 使用 `useTabs` 操作多页签
- **国际化**: 使用 `useI18n` 获取翻译文本
- **全局配置**: 使用 `useGlobSetting`、`useMenuSetting` 等获取系统配置

### 8. 注意事项

- 所有 hooks 都从 `@szkingdom.koca/template/hooks` 导入
- 某些 hooks 返回的是响应式对象，需要使用 `unref` 或 `.value` 访问
- 事件监听 hooks 会自动清理，无需手动移除
- 定时器 hooks 会自动清理，无需手动清除
