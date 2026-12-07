---
name: koca-bootstrap-i18n
description: KOCA TEMPLATE bootstrap 国际化配置
---

## 国际化配置

在 bootstrap 回调函数中配置国际化，包括语言包设置和组件库语言配置。

### 基本配置

```typescript
import { bootstrap } from "@szkingdom.koca/template/index";
import { setupI18n } from "@szkingdom.koca/template/locales";
import KocaUI from "@szkingdom.koca/ui";
import messages from "./locale";

await bootstrap({ messages, app }, async () => {
  // Multilingual configuration
  // Asynchronous case: language files may be obtained from the server side
  await setupI18n(app, messages, (locale) => {
    app.use(KocaUI, { locale });
  });

  app.mount("#app");
});
```

### 配置说明

1. **setupI18n**: 设置国际化实例，接收应用实例和语言包
2. **locale 回调**: 当语言设置完成后，将 locale 传递给 KOCA UI 组件库
3. **KocaUI**: 注册组件库时传入 locale，确保组件库使用正确的语言

### 异步语言加载

如果语言文件需要从服务器端获取，可以在 `setupI18n` 函数内部进行异步操作：

```typescript
await setupI18n(app, messages, async (locale) => {
  // 可以在这里等待异步语言文件加载
  const remoteMessages = await fetchLanguageFiles(locale);
  app.use(KocaUI, { locale });
});
```

### 注意事项

- bootstrap 的回调函数是异步的，可以等待 `setupI18n` 完成后再挂载应用
- 确保在挂载应用之前完成国际化配置，避免语言切换问题
- locale 需要传递给 KOCA UI 组件库，确保组件显示正确的语言
