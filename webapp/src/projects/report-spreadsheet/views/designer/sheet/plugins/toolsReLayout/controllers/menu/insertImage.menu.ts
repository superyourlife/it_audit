import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { InsertImageCommand } from "../../commands/insertImage";

export function InsertImageMenuItemFactory(): IMenuButtonItem<string> {
  return {
    id: InsertImageCommand.id,
    type: MenuItemType.BUTTON,
    icon: "Image",
    tooltip: "menu.insertImage",
    title: "menu.insertImage",
  };
}
