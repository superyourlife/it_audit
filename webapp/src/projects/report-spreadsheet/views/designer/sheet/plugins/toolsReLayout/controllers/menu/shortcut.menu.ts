import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ShortCutOperation } from "../../commands/shortcut";

export function CustomMenuItemShortCutFactory(): IMenuButtonItem<string> {
  return {
    id: ShortCutOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "shortcut",
        txt: "menu.menu.shortcut",
      },
    },
    tooltip: "menu.shortcut",
  };
}
