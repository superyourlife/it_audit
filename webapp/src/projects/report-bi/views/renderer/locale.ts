import { createI18n } from "vue-i18n";
import messages from "/@/locale";

let locale;
try {
  locale = window.parent.document.documentElement.lang || "zh-CN";
} catch {
  locale = "zh-CN";
}

export default createI18n({ locale, messages });
