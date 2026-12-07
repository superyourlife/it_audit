import type { IMenuButtonItem } from "@univerjs/ui";
import { CutCommand, MenuItemType } from "@univerjs/ui";
import { IAccessor } from "@univerjs/core";

export function CutMenuItemFactory(accessor: IAccessor): IMenuButtonItem<string> {
  return {
    id: CutCommand.id,
    type: MenuItemType.BUTTON,
    icon: "Cut",
    tooltip: "menu.cut",
    title: "menu.cut",
  };
}
