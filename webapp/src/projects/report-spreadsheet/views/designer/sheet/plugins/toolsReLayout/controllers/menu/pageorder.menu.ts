import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PageOrderOperation } from "../../commands/pageorder";
import { presetPageOrder } from "/@/projects/report-spreadsheet/constant/page";

export function CustomMenuItemPageOrderFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = presetPageOrder[0].value;
  return {
    id: PageOrderOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "RowFirst",
    tooltip: "menu.pageOrder",
    title: "menu.pageOrder",
    selections: presetPageOrder,
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ worksheet }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === PageOrderOperation.id) {
              const custom = worksheet.getCustomMetadata();
              subscriber.next(custom?.page?.order || defaultValue);
            }
          });

          const custom = worksheet.getCustomMetadata();
          subscriber.next(custom?.page?.order || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
