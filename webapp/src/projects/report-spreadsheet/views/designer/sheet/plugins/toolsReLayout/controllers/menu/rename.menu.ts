import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { RenameOperation } from "../../commands/rename";

export function CustomMenuItemRenameFactory(): IMenuButtonItem<string> {
  return {
    id: RenameOperation.id,
    type: MenuItemType.BUTTON,
    title: "menu.rename",
    tooltip: "menu.rename",
  };
}
