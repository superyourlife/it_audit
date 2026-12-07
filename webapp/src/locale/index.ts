import { genMessage } from "@szkingdom.koca/template/locales/helper";

const modules = import.meta.glob("./lang/**/*.ts", { eager: true });
export default genMessage(modules, "lang");
