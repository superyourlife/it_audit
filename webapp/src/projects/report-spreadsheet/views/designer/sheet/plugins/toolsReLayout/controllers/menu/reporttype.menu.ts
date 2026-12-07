import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { ReportTypeMutation, ReportTypeOperation } from "../../commands/reporttype";
import { presetReportType } from "/@/projects/report-spreadsheet/constant/setting";

export function CustomMenuItemReportTypeFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "list";
  return {
    id: ReportTypeOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "List",
    tooltip: "menu.reportType",
    title: "menu.reportType",
    selections: presetReportType,
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ workbook }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === ReportTypeMutation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.type || defaultValue);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.type || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
