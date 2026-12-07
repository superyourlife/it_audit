import type { IMenuButtonItem } from "@univerjs/ui";
import { ContextMenuGroup, ContextMenuPosition } from "@univerjs/ui";
import { SheetPasteCommand, SheetsUIMenuSchema } from "@univerjs/sheets-ui";
import { IAccessor } from "@univerjs/core";

export function CustomMenuItemPasteFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const pasteMenuMenuItemFactory =
    SheetsUIMenuSchema[ContextMenuPosition.MAIN_AREA][ContextMenuGroup.FORMAT][
      SheetPasteCommand.name
    ].menuItemFactory;
  return {
    ...pasteMenuMenuItemFactory(accessor),
    tooltip: "menu.paste",
    disabled$: null,
  };
}
