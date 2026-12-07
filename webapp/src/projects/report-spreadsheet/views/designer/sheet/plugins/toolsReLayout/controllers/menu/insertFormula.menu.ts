import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { InsertFormulaCommand } from "../../commands/insertFormula";

export function InsertFormulaMenuItemFactory(): IMenuButtonItem<string> {
  return {
    id: InsertFormulaCommand.id,
    type: MenuItemType.BUTTON,
    icon: "Formula",
    tooltip: "menu.insertFormula",
    title: "menu.insertFormula",
  };
}
