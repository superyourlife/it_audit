import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ConditionPopupOperation } from "../../commands/conditionPopup";

export function CustomMenuItemConditionPopupFactory(): IMenuButtonItem<string> {
  return {
    id: ConditionPopupOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "condition-popup",
        txt: "menu.conditionPopup.label",
      },
    },
    tooltip: "conditionPopup.label",
  };
}
