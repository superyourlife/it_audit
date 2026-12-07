import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ExportSettingOperation } from "../../commands/exportsetting";

export function CustomMenuItemExportSettingFactory(): IMenuButtonItem<string> {
  return {
    id: ExportSettingOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "export-setting",
        txt: "menu.menu.exportSetting",
      },
    },
    tooltip: "menu.exportSetting",
  };
}
