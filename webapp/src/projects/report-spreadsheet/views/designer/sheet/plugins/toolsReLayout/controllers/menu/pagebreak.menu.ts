import type { IMenuButtonItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { BooleanNumber, IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PageBreakMutation, PageBreakOperation } from "../../commands/pagebreak";

export function CustomMenuItemPageBreakFactory(accessor: IAccessor): IMenuButtonItem<string> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  return {
    // Bind the command id, clicking the button will trigger this command
    id: PageBreakOperation.id,
    // The type of the menu item, in this case, it is a button
    type: MenuItemType.BUTTON,
    // The icon of the button, which needs to be registered in ComponentManager
    icon: "BreakIcon",
    // The tooltip of the button. Prioritize matching internationalization. If no match is found, the original string will be displayed
    tooltip: "menu.pageBreak",
    // The title of the button. Prioritize matching internationalization. If no match is found, the original string will be displayed
    title: "menu.pageBreak",
    activated$: deriveStateFromActiveSheet$(
      univerInstanceService,
      false,
      ({ worksheet }) =>
        new Observable<boolean>((subscriber) => {
          const disposable = commandService.onCommandExecuted((c) => {
            const id = c.id;
            if (id === PageBreakMutation.id) {
              const custom = worksheet.getCustomMetadata();
              subscriber.next(custom?.page?.break === BooleanNumber.TRUE);
            }
          });

          const custom = worksheet.getCustomMetadata();
          subscriber.next(custom?.page?.break === BooleanNumber.TRUE);

          return disposable.dispose;
        }),
    ),
  };
}
