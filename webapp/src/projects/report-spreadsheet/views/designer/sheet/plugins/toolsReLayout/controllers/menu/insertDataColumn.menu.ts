import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { InsertDataColumnCommand } from "../../commands/insertDataColumn";

export function InsertDataColumnMenuItemFactory(): IMenuButtonItem<string> {
  return {
    id: InsertDataColumnCommand.id,
    type: MenuItemType.BUTTON,
    icon: "dataColumn",
    tooltip: "menu.insertDataColumn",
    title: "menu.insertDataColumn",
  };
}
