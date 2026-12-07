import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { BooleanNumber, IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { AutoQueryOperation } from "../../commands/autoquery";

export function CustomMenuItemAutoQueryFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  return {
    id: AutoQueryOperation.id,
    type: MenuItemType.BUTTON,
    icon: "AutoQuery",
    tooltip: "menu.autoQuery",
    activated$: deriveStateFromActiveSheet$(
      univerInstanceService,
      false,
      ({ workbook }) =>
        new Observable<boolean>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;
            if (id === AutoQueryOperation.id) {
              const custom = workbook.getCustomMetadata();
              subscriber.next(custom?.autoQuery === BooleanNumber.TRUE);
            }
          });

          const custom = workbook.getCustomMetadata();
          subscriber.next(custom?.autoQuery === BooleanNumber.TRUE);

          return disposable.dispose;
        }),
    ),
  };
}
