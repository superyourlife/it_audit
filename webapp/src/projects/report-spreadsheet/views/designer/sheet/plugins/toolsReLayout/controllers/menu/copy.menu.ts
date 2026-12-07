import type { IMenuButtonItem } from "@univerjs/ui";
import { ContextMenuGroup, ContextMenuPosition } from "@univerjs/ui";
import { SheetCopyCommand, SheetsUIMenuSchema } from "@univerjs/sheets-ui";
import { IAccessor } from "@univerjs/core";

export function CustomMenuItemCopyFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const copyMenuMenuItemFactory =
    SheetsUIMenuSchema[ContextMenuPosition.MAIN_AREA][ContextMenuGroup.FORMAT][
      SheetCopyCommand.name
    ].menuItemFactory;
  return {
    ...copyMenuMenuItemFactory(accessor),
    tooltip: "menu.copy",
  };
}
