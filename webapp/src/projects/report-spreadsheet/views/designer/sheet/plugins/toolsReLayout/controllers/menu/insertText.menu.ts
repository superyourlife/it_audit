import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { InsertTextCommand } from "../../commands/insertText";

export function InsertTextMenuItemFactory(): IMenuButtonItem<string> {
  return {
    id: InsertTextCommand.id,
    type: MenuItemType.BUTTON,
    icon: "Text",
    tooltip: "menu.insertText",
    title: "menu.insertText",
  };
}
