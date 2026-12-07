import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PositionOperation } from "../../commands/position";
import { presetPosition } from "/@/projects/report-spreadsheet/constant/preview";

export function CustomMenuItemPositionFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "left";
  return {
    id: PositionOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "Left",
    tooltip: "menu.position",
    title: "menu.position",
    selections: presetPosition,
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ workbook }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === PositionOperation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.position || defaultValue);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.position || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
