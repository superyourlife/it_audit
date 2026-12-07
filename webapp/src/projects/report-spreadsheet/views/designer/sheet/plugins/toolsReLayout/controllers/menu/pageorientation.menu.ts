import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PageOrientationOperation } from "../../commands/pageorientation";
import { presetPageOrientation } from "/@/projects/report-spreadsheet/constant/page";

export function CustomMenuItemPageOrientationFactory(
  accessor: IAccessor,
): IMenuSelectorItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = presetPageOrientation[0].value;
  return {
    id: PageOrientationOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "PageOrientation",
    tooltip: "menu.orientation",
    title: "menu.orientation",
    selections: presetPageOrientation,
    value$: deriveStateFromActiveSheet$(
      univerInstanceService,
      defaultValue,
      ({ worksheet }) =>
        new Observable<string>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;

            if (id === PageOrientationOperation.id) {
              const custom = worksheet.getCustomMetadata();
              subscriber.next(custom?.page?.orientation || defaultValue);
            }
          });

          const custom = worksheet.getCustomMetadata();
          subscriber.next(custom?.page?.orientation || defaultValue);

          return disposable.dispose;
        }),
    ),
  };
}
