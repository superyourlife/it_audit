import type { IMenuButtonItem } from "@univerjs/ui";
import { RibbonStartGroup } from "@univerjs/ui";
import { SetOnceFormatPainterCommand, SheetsUIMenuSchema } from "@univerjs/sheets-ui";
import { IAccessor } from "@univerjs/core";
import { OnceFormatOperation } from "../../commands/onceFormat";

export function CustomMenuItemOnceFormatFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const FormatPainterMenuItemFactory =
    SheetsUIMenuSchema[RibbonStartGroup.FORMAT][SetOnceFormatPainterCommand.id].menuItemFactory;
  return {
    ...FormatPainterMenuItemFactory(accessor),
    id: OnceFormatOperation.id,
  };
}
