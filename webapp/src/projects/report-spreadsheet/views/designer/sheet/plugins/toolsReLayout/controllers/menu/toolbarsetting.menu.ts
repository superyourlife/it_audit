import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ToolbarSettingOperation } from "../../commands/toolbarsetting";

export function CustomMenuItemToolbarSettingFactory(): IMenuButtonItem<string> {
  return {
    id: ToolbarSettingOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "toolbar-setting",
        txt: "menu.menu.toolbar",
      },
    },
    tooltip: "menu.toolbar",
  };
}
