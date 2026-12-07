---
name: koca-hooks-web
description: KOCA TEMPLATE 项目中 web 类型 Hooks 的使用方法，包括类名前缀、全屏、国际化、消息提示、路由操作、多页签、XSS 防御、全局方法获取等功能。
---

## 编写指南

web 类型的 Hooks 提供 Web 应用相关的功能，包括样式类名、国际化、消息提示、路由操作、多页签管理等。

### useDesign

获取类名前缀。

**定义：**

```ts
export function useDesign(scope: string) {
  return {
    prefixCls: `${values.prefixCls}-${scope}`,
    prefixVar: values.prefixCls,
  };
}
```

**使用示例：**

```ts
import { useDesign } from '@szkingdom.koca/template/hooks';

const { prefixCls } = useDesign('basic-title');
const getClass = computed(() => [
  prefixCls,
  { [`${prefixCls}-show-span`]: props.span && slots.default },
  { [`${prefixCls}-normal`]: props.normal },
]);
```

**使用场景：**
- 需要生成带前缀的 CSS 类名
- 需要统一管理组件样式类名
- 需要避免样式类名冲突

### useFullContent

是否全屏展示内容。

**返回值：**
- `getFullContent`: 是否全屏展示内容（响应式）

**使用示例：**

```ts
import { useFullContent } from '@szkingdom.koca/template/hooks';

const { getFullContent } = useFullContent();
const { getShowMultipleTab } = useMultipleTabSetting();

const getShowTabs = computed(() => {
  return unref(getShowMultipleTab) && !unref(getFullContent);
});
```

**使用场景：**
- 需要判断当前是否为全屏模式
- 需要根据全屏状态控制其他组件显示
- 需要实现全屏切换功能

### useI18n

国际化。

**返回值：**
- `t`: 翻译函数

**使用示例：**

```ts
import { useI18n } from '@szkingdom.koca/template/hooks';

const { t } = useI18n();
throw new Error(timeoutMsg || t('sys.api.apiRequestFailed'));
```

**使用场景：**
- 需要获取多语言翻译文本
- 需要实现国际化功能
- 需要根据语言切换显示内容

### useMessage

用于创建提示消息。

**返回值：**

```ts
export function useMessage() {
  return {
    createMessage: Message,
    createConfirm,
  };
}
```

**使用示例：**

```ts
import { useMessage } from '@szkingdom.koca/template/hooks/web/useMessage';

const { createMessage } = useMessage();

createMessage.info({
  message: t('sys.app.menuLoading'),
  duration: 1,
});
```

**使用场景：**
- 需要显示成功、错误、警告等消息提示
- 需要显示确认对话框
- 需要统一管理消息提示样式

### useGo、useRedo

路由跳转钩子 `useGo`，页面刷新 `useRedo`。

**使用示例：**

```ts
import { useGo, useRedo } from '@szkingdom.koca/template/hooks';

const go = useGo();
const redo = useRedo();

function goAbout() {
  go(ABOUTUS_PAGE);
}

handler: () => redo(),
```

**使用场景：**
- 需要编程式路由跳转
- 需要刷新当前页面
- 需要跳转到系统内置页面

### useTabs

多页签操作的相关钩子函数。

**返回值：**

```ts
return {
  refreshPage, // 刷新页面
  closeAll, // 关闭全部
  closeLeft, // 关闭左侧页签
  closeRight, // 关闭右侧页签
  closeOther, // 关闭其他页签
  closeCurrent, // 关闭当前页签
  close,  // 关闭某个页面
  setTitle, // 设置页签显示文字
  updatePath
};
```

**使用示例：**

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

**使用场景：**
- 需要刷新当前页签
- 需要关闭页签（当前、左侧、右侧、其他、全部）
- 需要设置页签标题
- 需要更新页签路径

### useXss

xss 防御。

**定义：**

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

**使用示例：**

```ts
const xss = useXss();
const dangerHtml = '<img src="some/path" onerror="alert(\'error\')">';
const safeHtml = xss(dangerHtml);
```

**使用场景：**
- 需要过滤用户输入的 HTML 内容
- 需要防止 XSS 攻击
- 需要安全地渲染 HTML 内容

### useGlobal

获取全局方法或数据。

**定义：**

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

**使用示例：**

```ts
<script lang="ts" setup>
import { useI18n, useGlobal } from '@szkingdom.koca/template/hooks';

async function initDays() {
  await useGlobal()?.$http.post(getApiList.value.calendarInitializeVo, params);
  const appStore = useGlobal()?.$app;
}
</script>
```

**使用场景：**
- 需要访问全局注册的方法（如 `$http`、`$app` 等）
- 需要访问全局状态管理实例
- 需要在组合式 API 中使用全局属性

### 注意事项

- `useDesign` 返回的 `prefixCls` 是字符串，`prefixVar` 是前缀变量名
- `useFullContent` 返回的值是响应式的，需要使用 `unref` 或 `.value` 访问
- `useI18n` 的 `t` 函数可以直接调用，传入翻译 key
- `useMessage` 返回的方法可以直接调用，用于显示消息
- `useTabs` 返回的方法可以直接调用，用于操作页签
- `useXss` 返回的函数接收 HTML 字符串，返回过滤后的安全 HTML
- `useGlobal` 可能返回 `undefined`，需要使用可选链操作符 `?.` 访问
