import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { InsertSlashHeaderCommand } from "../../commands/insertSlashHeader";

export function InsertSlashHeaderMenuItemFactory(): IMenuButtonItem<string> {
  return {
    id: InsertSlashHeaderCommand.id,
    type: MenuItemType.BUTTON,
    icon: "SlashHeader",
    tooltip: "menu.insertSlashHeader",
    title: "menu.insertSlashHeader",
  };
}
