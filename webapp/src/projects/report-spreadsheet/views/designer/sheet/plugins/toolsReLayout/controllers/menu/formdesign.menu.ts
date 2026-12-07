import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { FormDesignOperation } from "../../commands/formdesign";

export function CustomMenuItemFormDesignFactory(): IMenuButtonItem<string> {
  return {
    id: FormDesignOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "form-designer",
        txt: "menu.menu.formDesign",
      },
    },
    tooltip: "menu.formDesign",
  };
}
