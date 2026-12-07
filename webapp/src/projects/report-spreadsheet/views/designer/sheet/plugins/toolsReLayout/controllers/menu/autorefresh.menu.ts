import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { AutoRefreshOperation } from "../../commands/autorefresh";
import { presetRefresh } from "/@/projects/report-spreadsheet/constant/preview";

export function CustomMenuItemAutoRefreshFactory(
  accessor: IAccessor,
): IMenuSelectorItem<string, any> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "none";

  const value$ = deriveStateFromActiveSheet$(
    univerInstanceService,
    defaultValue,
    ({ workbook }) =>
      new Observable<string>((subscriber) => {
        const disposable = commandService.onCommandExecuted((c) => {
          const id = c.id;

          if (id === AutoRefreshOperation.id) {
            const custom = workbook.getCustomMetadata();
            subscriber.next(custom?.refresh || defaultValue);
          }
        });

        const custom = workbook.getCustomMetadata();
        subscriber.next(custom?.refresh || defaultValue);

        return disposable.dispose;
      }),
  );
  return {
    id: AutoRefreshOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "AutoRefresh",
    tooltip: "menu.autoRefresh",
    title: "menu.autoRefresh",
    selections: [
      ...presetRefresh,
      {
        label: {
          name: "RefreshInput",
          hoverable: false,
        },
        value$,
      },
    ],
    value$,
  };
}
