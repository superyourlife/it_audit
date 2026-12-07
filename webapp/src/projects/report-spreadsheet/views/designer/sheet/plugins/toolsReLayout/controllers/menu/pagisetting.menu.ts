import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PagiSettingOperation } from "../../commands/pagisetting";
import { ReportTypeMutation } from "../../commands/reporttype";

export function CustomMenuItemPagiSettingFactory(
  accessor: IAccessor,
): IMenuSelectorItem<string, any> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "none";
  return {
    id: PagiSettingOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "Pagi",
    tooltip: "menu.pagi",
    title: "menu.pagi",
    selections: [
      {
        label: "pagi.none",
        value: "none",
      },
      {
        label: {
          name: "PagiSize",
          hoverable: false,
        },
        value$: deriveStateFromActiveSheet$(
          univerInstanceService,
          defaultValue,
          ({ workbook }) =>
            new Observable<any>((subscriber) => {
              const disposable = commandService.onCommandExecuted((c) => {
                const id = c.id;

                if (id === PagiSettingOperation.id || id === ReportTypeMutation.id) {
                  const custom = workbook.getCustomMetadata();
                  subscriber.next({
                    pageSize: custom?.remotePagi || defaultValue,
                    type: custom?.type || "list",
                  });
                }
              });
              const custom = workbook.getCustomMetadata();
              subscriber.next({
                pageSize: custom?.remotePagi || defaultValue,
                type: custom?.type || "list",
              });
              return disposable.dispose;
            }),
        ),
      },
    ],
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ workbook }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === PagiSettingOperation.id || id === ReportTypeMutation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.remotePagi || defaultValue);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.remotePagi || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
