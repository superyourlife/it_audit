import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { SignatureOperation } from "../../commands/signature";

export function CustomMenuItemSignatureFactory(): IMenuButtonItem<string> {
  return {
    id: SignatureOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "signature",
        txt: "menu.menu.signature",
      },
    },
    tooltip: "menu.signature",
  };
}
