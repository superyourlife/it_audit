import type { IAccessor } from '@univerjs/core';
import { ICommandService, IUniverInstanceService } from '@univerjs/core';
import { SheetsSelectionsService, SetColWidthCommand  } from '@univerjs/sheets';
import { SetRangeValuesMutation, SetSelectionsOperation, SetWorksheetColWidthMutation } from '@univerjs/sheets';
import { WorkbookEditablePermission, WorksheetEditPermission, WorksheetSetColumnStylePermission, RangeProtectionPermissionEditPoint } from '@univerjs/sheets';
import { deriveStateFromActiveSheet$, getCurrentRangeDisable$ } from '@univerjs/sheets-ui';
import { MenuItemType, IMenuButtonItem } from '@univerjs/ui';
import { Observable } from 'rxjs';


const MENU_ITEM_INPUT_COMPONENT = `UI_PLUGIN_SHEETS_MENU_ITEM_INPUT_COMPONENT`;
export function SetColWidthMenuItemFactory(accessor: IAccessor): IMenuButtonItem<number> {
    const commandService = accessor.get(ICommandService);
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const selectionManagerService = accessor.get(SheetsSelectionsService);

    const defaultValue = 0;

    return {
        id: SetColWidthCommand.id,
        type: MenuItemType.BUTTON,
        icon: 'AdjustWidth',
        label: {
            name: MENU_ITEM_INPUT_COMPONENT,
            props: {
                prefix: 'rightClick.columnWidth',
                suffix: 'px',
                min: 1,
                max: 1000,
            },
        },
        value$: deriveStateFromActiveSheet$(univerInstanceService, defaultValue, ({ worksheet }) => new Observable((subscriber) => {
            function update() {
                const primary = selectionManagerService.getCurrentLastSelection()?.primary;
                let colWidth: number = defaultValue;
                if (primary != null) {
                    colWidth = worksheet.getColumnWidth(primary.startColumn);
                }

                subscriber.next(colWidth);
            }

            const disposable = commandService.onCommandExecuted((c) => {
                const id = c.id;
                if (id === SetRangeValuesMutation.id || id === SetSelectionsOperation.id || id === SetWorksheetColWidthMutation.id) {
                    return update();
                }
            });

            update();
            return disposable.dispose;
        })),
        hidden$: getCurrentRangeDisable$(accessor, { workbookTypes: [WorkbookEditablePermission], worksheetTypes: [WorksheetEditPermission, WorksheetSetColumnStylePermission], rangeTypes: [RangeProtectionPermissionEditPoint] }),
    };
}