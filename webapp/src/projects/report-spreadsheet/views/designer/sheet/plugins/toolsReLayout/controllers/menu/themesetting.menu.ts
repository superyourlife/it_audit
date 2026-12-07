import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ThemeSettingOperation } from "../../commands/themesetting";

export function CustomMenuItemThemeSettingFactory(): IMenuButtonItem<string> {
  return {
    id: ThemeSettingOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "theme",
        txt: "menu.menu.themeSetting",
      },
    },
    tooltip: "menu.themeSetting",
  };
}
