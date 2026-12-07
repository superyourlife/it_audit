import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { BooleanNumber, IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { ShowFormOperation } from "../../commands/showForm";

export function CustomMenuItemShowFormFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  return {
    id: ShowFormOperation.id,
    type: MenuItemType.BUTTON,
    icon: "ShowForm",
    tooltip: "menu.showForm",
    activated$: deriveStateFromActiveSheet$(
      univerInstanceService,
      false,
      ({ workbook }) =>
        new Observable<boolean>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;
            if (id === ShowFormOperation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.showForm !== BooleanNumber.TRUE);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.showForm !== BooleanNumber.TRUE);

          return disposable.dispose;
        }),
    ),
  };
}
