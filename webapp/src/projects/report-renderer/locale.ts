import { createI18n } from "vue-i18n";
import messages from "/@/locale";

import { currentLocale } from "@/projects/report-spreadsheet/utils/locale";

export default createI18n({ locale: currentLocale(), messages });
