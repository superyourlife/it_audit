import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { ParamSettingOperation } from "../../commands/paramsetting";

export function CustomMenuItemParamSettingFactory(): IMenuButtonItem<string> {
  return {
    id: ParamSettingOperation.id,
    type: MenuItemType.BUTTON,
    label: {
      name: "CustomMenuItem",
      props: {
        icon: "param-setting",
        txt: "menu.menu.paramSetting",
      },
    },
    tooltip: "menu.paramSetting",
  };
}
