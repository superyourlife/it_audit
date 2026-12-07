import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { WatermarkOperation } from "../../commands/watermark";

export function CustomMenuItemWatermarkFactory(): IMenuButtonItem<string> {
  return {
    id: WatermarkOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "watermark",
        txt: "menu.menu.watermark",
      },
    },
    tooltip: "menu.watermark",
  };
}
