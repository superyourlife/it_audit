---
name: koca-i18n
description: KOCA TEMPLATE 项目中国际化（i18n）的配置方法、使用方式和新增语言的方法。
---

## 编写指南

KOCA TEMPLATE 支持国际化配置，默认支持中文（zh-CN）和英文（en）两种语言。可以通过配置语言文件、切换语言等方式实现多语言支持。

### 1. 推荐工具

如果使用的 vscode 开发工具，则推荐安装 [I18n-ally](https://marketplace.visualstudio.com/items?itemName=Lokalise.i18n-ally) 这个插件。安装了该插件后，代码内可以实时看到对应的语言内容。

### 2. 配置默认语言

在 `src/settings/localeSetting.ts` 内可以配置默认语言：

```ts
export const LOCALE: { [key: string]: LocaleType } = {
  ZH_CN: 'zh_CN',
  EN_US: 'en',
};

export const localeSetting: LocaleSetting = {
  // 是否显示语言选择器
  showPicker: true,
  // 当前语言
  locale: LOCALE.ZH_CN,
  // 默认语言
  fallback: LOCALE.ZH_CN,
  // 允许的语言
  availableLocales: [LOCALE.ZH_CN, LOCALE.EN_US],
};

// 配置语言列表
export const localeList: DropMenu[] = [
  {
    text: '简体中文',
    event: 'zh_CN',
  },
  {
    text: 'English',
    event: 'en',
  },
];
```

### 3. 语言文件配置

在 `src/locales/lang/` 可以配置具体的语言。

### 4. 语言导入逻辑说明

**注入：**

在 `src/main.ts`：

```ts
import { setupI18n } from '@szkingdom.koca/template/locales';
import messages from './locale';

await setupI18n(app, messages);
```

这会导入 `src/locales/lang` 文件语言包，此文件会导入对应语言下的所有文件。

**语言文件结构示例：**

```ts
import { genMessage } from '../helper';
import elLocale from 'element-plus/lib/locale/lang/zh-cn';
import momentLocale from 'moment/dist/locale/zh-cn';

const modules = import.meta.globEager('./zh-CN/**/*.ts');

export default {
  message: {
    ...genMessage(modules, 'zh-CN'),
    elLocale,
  },
  momentLocale,
  momentLocaleName: 'zh-cn',
};
```

并将其按相应的目录结构转化为多层级的。

**示例：**

`lang/zh_CN/components/modal.ts` 的文件内容为：

```ts
{
  title: '标题';
}
```

则在使用的使用直接使用 `t('components.modal.title')` 进行获取。

这样做的好处在于更容易管理大型项目的多语言。如果不需要分模块划分，可以直接自己手动导入即可。

### 5. 使用方式

引入项目自带的 `useI18n` **注意不要引入 vue-i18n 的 useI18n**：

```ts
import { useI18n } from '@szkingdom.koca/template/hooks';

const { t } = useI18n();

const title = t('components.modal.title');
```

### 6. 切换语言

切换语言需要使用 `@szkingdom.koca/template/locales/useLocale.ts`：

```ts
import { useLocale } from '@szkingdom.koca/template/locales/useLocale';

const { changeLocale } = useLocale();

changeLocale('en');
```

### 7. 新增语言（V6.3.0）

目前项目自带的语言只有 **中文（zh-CN）** 和 **英文（en）** 两种。如果需要新增，按以下操作，以 **繁体中文（zh-tw）** 举例：

**① 在入口 `main.ts` 中添加语言选项：**

```ts
// main.ts
const settings: AppSettings = {
  projectSetting: {
    headerSetting: {
      localeOptions: ['zh-CN', 'en', 'zh-tw'],
    },
  },
  LocaleSetting: {
    availableLocales: ['zh-CN', 'en', 'zh-tw'],
    localeList: [
      {
        text: '简体中文',
        event: 'zh-CN',
      },
      {
        text: 'English',
        event: 'en',
      },
      {
        text: '繁体中文',
        event: 'zh-tw',
        // icon: 自定义
      },
    ],
  },
};
```

**② 在 `src/locales/lang/` 下新增相应的语言目录及语言文件：**

在 `src/lang/zh-tw` 文件夹下新建 `el.ts`：

```ts
// src/lang/zh-tw/el.ts
// 导入 element-plus 的繁体中文包
import zhTw from 'element-plus/es/locale/lang/zh-tw';

export default {
  ...zhTw.el,
};
```

**③ 添加自己定义的语言物料和覆盖项目中已使用的语言物料：**

如果没有重写项目中已使用的语言物料，会默认显示英文语言。

1. 覆盖 KOCA 框架内置的语言物料，在 `@szkingdom.koca/template/locales/lang/en` 中包含了框架相关的语言物料，将其文件夹全部复制到 `src/locale/lang/zh-tw` 文件夹下，然后文案改为繁体中文。

2. 覆盖 KOCA 组件库内置的语言物料，在 `@szkingdom.koca/ui/es/locale/lang/en` 中包含组件库相关的语言物料，创建 `src/locale/lang/zh-tw/kui.ts` 文件：

```ts
// src/locale/lang/zh-tw/kui.ts
export default {
  table: {
    zanwushuju: '沒有數據',
  },
  form: {
    please: {
      input: '請輸入',
    },
  },
  // ...其他
};
```

至此项目中支持了新增的语言，如果没有翻译相应的物料，会显示为英文。

### 8. 远程读取语言数据

目前项目会在 `src/main.ts` 内等待 `setupI18n` 这个函数执行完之后才会渲染界面，所以只需在 `setupI18n` 内发送 ajax 请求，将对应的数据设置到 i18n 实例上即可。

**setupI18n 函数：**

代码: `src/locales/setupI18n/`

```ts
// setup i18n instance with glob
export async function setupI18n(app: App, localeMessage = {}) {
  const options = await createI18nOptions(localeMessage);
  i18n = createI18n(options) as I18n;
  app.use(i18n);
}

async function createI18nOptions(localeMessage = {}): Promise<I18nOptions> {
  const locale = localeStore.getLocale;

  // 这里改成接口获取
  const defaultLocal = await import(`./lang/${locale}.ts`);
  const message = defaultLocal.default?.message ?? {};

  return {
    legacy: false,
    locale,
    fallbackLocale: fallback,
    messages: {
      [locale]: message,
    },
    availableLocales: availableLocales,
    sync: true,
    silentTranslationWarn: true,
    missingWarn: false,
    silentFallbackWarn: true,
  };
}
```

**changeLocale 函数：**

代码: `@szkingdom.koca/template/locales/useLocale/`

当手动切换语言的时候会触发 `useLocale` 函数，useLocale 也是异步函数，只需等待接口返回响应的数据后，再进行设置即可：

```ts
async function changeLocale(locale: LocaleType) {
  const globalI18n = i18n.global;
  const currentLocale = unref(globalI18n.locale);
  if (currentLocale === locale) return locale;

  if (loadLocalePool.includes(locale)) {
    setI18nLanguage(locale);
    return locale;
  }
  // 这里改成接口获取
  const langModule = ((await import(`./lang/${locale}.ts`)) as any).default as LangModule;
  if (!langModule) return;

  const { message, momentLocale, momentLocaleName } = langModule;

  globalI18n.setLocaleMessage(locale, message);
  moment.updateLocale(momentLocaleName, momentLocale);
  loadLocalePool.push(locale);

  setI18nLanguage(locale);
  return locale;
}
```

### 9. 使用场景

- **多语言支持**: 为应用添加多语言支持
- **动态切换语言**: 用户可以在运行时切换语言
- **远程语言包**: 从服务器加载语言包
- **自定义语言**: 添加新的语言支持

### 10. 注意事项

- 使用项目自带的 `useI18n`，不要引入 vue-i18n 的 `useI18n`
- 语言文件按目录结构组织，便于管理大型项目的多语言
- 新增语言时需要覆盖框架和组件库的语言物料
- 远程读取语言数据时，需要在 `setupI18n` 和 `changeLocale` 函数中修改导入逻辑
