import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { BackgroundOperation } from "../../commands/background";

export function CustomMenuItemBackgroundFactory(): IMenuButtonItem<string> {
  return {
    id: BackgroundOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "background-image",
        txt: "menu.menu.background",
      },
    },
    tooltip: "menu.background",
  };
}
