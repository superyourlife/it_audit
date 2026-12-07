import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { PageHeaderOperation } from "../../commands/pageheader";

export function CustomMenuItemPageHeaderFactory(): IMenuButtonItem<string> {
  return {
    id: PageHeaderOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "pageHeader",
        txt: "menu.menu.pageHeader",
      },
    },
    tooltip: "menu.pageHeader",
  };
}
