import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { PageScaleMutation, PageScaleOperation } from "../../commands/pagescale";

export function CustomMenuItemPageScaleFactory(
  accessor: IAccessor,
): IMenuSelectorItem<string, any> {
  const commandService = accessor.get(ICommandService);
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const defaultValue = "none";

  const value$ = deriveStateFromActiveSheet$(
    univerInstanceService,
    defaultValue,
    ({ worksheet }) =>
      new Observable<string>((subscriber) => {
        const disposable = commandService.onCommandExecuted((c) => {
          const id = c.id;

          if (id === PageScaleMutation.id) {
            const custom = worksheet.getCustomMetadata();
            subscriber.next(custom?.page?.scale || defaultValue);
          }
        });

        const custom = worksheet.getCustomMetadata();
        subscriber.next(custom?.page?.scale || defaultValue);

        return disposable.dispose;
      }),
  );
  return {
    id: PageScaleOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "PageScale",
    tooltip: "menu.pageScale",
    title: "menu.pageScale",
    selections: [
      {
        label: "page.scale.none",
        value: "none",
      },
      {
        label: "page.scale.allPage",
        value: "allPage",
      },
      {
        label: "page.scale.allCol",
        value: "allCol",
      },
      {
        label: "page.scale.allRow",
        value: "allRow",
      },
      {
        label: {
          name: "ScaleInput",
          hoverable: false,
        },
        value$,
      },
    ],
    value$,
  };
}
