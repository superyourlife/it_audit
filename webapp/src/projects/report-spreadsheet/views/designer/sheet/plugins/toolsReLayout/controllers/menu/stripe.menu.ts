import type { IMenuSelectorItem } from "@univerjs/ui";
import { MenuItemType } from "@univerjs/ui";
import { Observable } from "rxjs";
import { IAccessor, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { deriveStateFromActiveSheet$ } from "@univerjs/sheets-ui";
import { StripeMutation, StripeOperation } from "../../commands/stripe";
import { presetStripe } from "/@/projects/report-spreadsheet/constant/page";

export function CustomMenuItemStripeFactory(accessor: IAccessor): IMenuSelectorItem<string> {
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

          if (id === StripeMutation.id) {
            const custom = worksheet.getCustomMetadata();
            subscriber.next(custom?.stripe?.name || defaultValue);
          }
        });

        const custom = worksheet.getCustomMetadata();
        subscriber.next(custom?.stripe?.name || defaultValue);

        return disposable.dispose;
      }),
  );
  return {
    id: StripeOperation.id,
    type: MenuItemType.SELECTOR,
    icon: "Stripe",
    tooltip: "menu.stripe",
    title: "menu.stripe",
    selections: [
      ...presetStripe,
      {
        label: {
          name: "MoreStripe",
          hoverable: true,
        },
        value$,
      },
    ],
    value$,
  };
}
