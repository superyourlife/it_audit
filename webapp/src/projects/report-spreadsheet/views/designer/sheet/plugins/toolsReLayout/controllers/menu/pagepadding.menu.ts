import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PagePaddingMutation, PagePaddingOperation } from "../../commands/pagepadding";
import { presetPagePadding } from "/@/projects/report-spreadsheet/constant/page";

export function CustomMenuItemPagePaddingFactory(accessor: IAccessor): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = presetPagePadding[0].value;
  const value$ = deriveStateFromActiveSheet$(
    univerInstanceService,
    defaultValue,
    ({ worksheet }) =>
      new Observable<string>((subscriber) => {
        const disposable = commandService.onCommandExecuted((c) => {
          const id = c.id;

          if (id === PagePaddingMutation.id) {
            const custom = worksheet.getCustomMetadata();
            subscriber.next(custom?.page?.presetPadding || defaultValue);
          }
        });

        const custom = worksheet.getCustomMetadata();
        subscriber.next(custom?.page?.presetPadding || defaultValue);

        return disposable.dispose;
      }),
  );
  return {
    id: PagePaddingOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "PaddingIcon",
    tooltip: "menu.padding",
    title: "menu.padding",
    selections: [
      ...presetPagePadding,
      {
        label: {
          name: "MorePadding",
          hoverable: true,
        },
        value$,
      },
    ],
    value$,
  };
}
