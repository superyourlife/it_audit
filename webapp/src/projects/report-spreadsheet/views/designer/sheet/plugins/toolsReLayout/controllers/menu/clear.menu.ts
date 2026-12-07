import { ContextMenuGroup, ContextMenuPosition } from "@univerjs/ui";
import { SheetsUIMenuSchema } from "@univerjs/sheets-ui";
import { IAccessor } from "@univerjs/core";

// from @univerjs/sheets-ui
export const CLEAR_SELECTION_MENU_ID = "sheet.menu.clear-selection";

const clearMenuMenuItem =
  SheetsUIMenuSchema[ContextMenuPosition.MAIN_AREA][ContextMenuGroup.FORMAT][
    CLEAR_SELECTION_MENU_ID
  ];
const factory = clearMenuMenuItem.menuItemFactory;
export default {
  ...clearMenuMenuItem,
  menuItemFactory(accessor: IAccessor) {
    return {
      ...factory(accessor),
      tooltip: "menu.clear",
    };
  },
};
