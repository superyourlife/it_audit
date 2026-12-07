/**
 * @ Author: Jing Xu
 * @ Create Time: 2024-10-23 13:14:06
 * @ Description:
 */

import { LcUI } from "@szkingdom.koca/lowcode-engine/ui";
import "@szkingdom.koca/lowcode-engine/ui/style.css";
import { loadComponents } from "../../lowcode/utils/components";

export function init(app) {
  app.use(LcUI);
  loadComponents(app, () => {
    console.log("Components loaded dynamically");
    app.mount("#app");
  });
}
