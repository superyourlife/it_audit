import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { ModeOperation } from "../../commands/mode";
import { presetMode } from "/@/projects/report-spreadsheet/constant/preview";
import { getSheetCommandTarget } from "@univerjs/sheets";

export function CustomMenuItemModeFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "excel";
  return {
    id: ModeOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "Excel",
    tooltip: "menu.mode",
    title: "menu.mode",
    selections: new Observable((subscribe) => {
      const target = getSheetCommandTarget(univerInstanceService);
      if (target) {
        const { workbook } = target;
        const custom = workbook.getCustomMetadata();
        if (custom?.type == "list") {
          subscribe.next(presetMode.slice(0, 1));
        } else {
          subscribe.next(presetMode);
        }
      } else {
        subscribe.next(presetMode);
      }
    }),
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ workbook }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === ModeOperation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.mode || defaultValue);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.mode || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
