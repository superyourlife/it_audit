import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PageSizeMutation, PageSizeOperation } from "../../commands/pagesize";
import { presetPageSize } from "/@/projects/report-spreadsheet/constant/page";
export function CustomMenuItemPageSizeFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "A4";
  const customValue = {
    width: 0,
    height: 0,
  };
  return {
    id: PageSizeOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "PageSize",
    tooltip: "menu.pageSize",
    title: "menu.pageSize",
    selections: [
      ...presetPageSize,
      {
        label: {
          name: "SizeInput",
          hoverable: false,
        },
        value$: deriveStateFromActiveSheet$(univerInstanceService, customValue, ({ worksheet }) => {
          return new Observable<Record<string, any>>((subscriber) => {
            const disposable = commandService.onCommandExecuted((c) => {
              const id = c.id;

              if (id === PageSizeMutation.id) {
                const custom = worksheet.getCustomMetadata();
                subscriber.next({
                  width: custom?.page?.width || 0,
                  height: custom?.page?.height || 0,
                  presetSize: custom?.page.presetSize,
                });
              }
            });

            const custom = worksheet.getCustomMetadata();
            subscriber.next({
              width: custom?.page?.width || 0,
              height: custom?.page?.height || 0,
              presetSize: custom?.page.presetSize,
            });

            return disposable.dispose;
          });
        }),
      },
    ],
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ worksheet }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === PageSizeMutation.id) {
              const custom = worksheet.getCustomMetadata();
              if (custom?.page?.width || custom?.page?.height) {
                subscriber.next("");
              } else {
                subscriber.next(custom?.page?.presetSize || defaultValue);
              }
            }
          });

          const custom = worksheet.getCustomMetadata();
          if (custom?.page?.width || custom?.page?.height) {
            subscriber.next("");
          } else {
            subscriber.next(custom?.page?.presetSize || defaultValue);
          }

          return disposable.dispose;
        }),
    ),
  };
}
