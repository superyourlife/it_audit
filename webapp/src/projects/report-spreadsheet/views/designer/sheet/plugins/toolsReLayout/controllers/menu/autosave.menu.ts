import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { AutoSaveOperation } from "../../commands/autosave";
const { REPORT_AUTO_SAVE } = (window as any).__PRODUCTION__KOCA__CONF__ ?? {};

export function CustomMenuItemAutoSaveFactory(accessor: IAccessor): IMenuButtonItem<boolean> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  return {
    id: AutoSaveOperation.id,
    type: MenuItemType.BUTTON,
    icon: "AutoSave",
    tooltip: "menu.autoSave",
    activated$: deriveStateFromActiveSheet$(
      univerInstanceService,
      false,
      ({ workbook }) =>
        new Observable<boolean>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;
            if (id === AutoSaveOperation.id) {
              subscriber.next((localStorage.getItem("AUTOSAVE") as any) == "enabled");
            }
          });

          const autoSave =
            localStorage.getItem("AUTOSAVE") || (REPORT_AUTO_SAVE ? "enabled" : "disabled");
          subscriber.next(autoSave == "enabled");

          return disposable.dispose;
        }),
    ),
  };
}
