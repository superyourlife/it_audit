import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { IAccessor } from "@univerjs/core";
import { DuplicateRowColRemoveOperation } from "../../commands/duplicateRowColRemove";

export function duplicateRowColRemoveFactory(accessor: IAccessor): IMenuButtonItem<boolean> {
  return {
    id: DuplicateRowColRemoveOperation.id,
    type: MenuItemType.BUTTON,
    icon: "",
    tooltip: "contextMenu.removeDuplicate",
    title: "contextMenu.removeDuplicate",
  };
}
