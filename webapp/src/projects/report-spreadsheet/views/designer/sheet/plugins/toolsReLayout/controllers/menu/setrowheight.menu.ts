import type { IAccessor } from '@univerjs/core';
import { ICommandService, IUniverInstanceService } from '@univerjs/core';
import { SheetsSelectionsService, SetRowHeightCommand  } from '@univerjs/sheets';
import { SetRangeValuesMutation, SetSelectionsOperation, SetWorksheetRowIsAutoHeightMutation } from '@univerjs/sheets';
import { WorkbookEditablePermission, WorksheetEditPermission, WorksheetSetRowStylePermission, RangeProtectionPermissionEditPoint } from '@univerjs/sheets';
import { deriveStateFromActiveSheet$, getCurrentRangeDisable$ } from '@univerjs/sheets-ui';
import { MenuItemType, IMenuButtonItem } from '@univerjs/ui';
import { Observable } from 'rxjs';

const MENU_ITEM_INPUT_COMPONENT = `UI_PLUGIN_SHEETS_MENU_ITEM_INPUT_COMPONENT`;
export function SetRowHeightMenuItemFactory(accessor: IAccessor): IMenuButtonItem<number> {
    const commandService = accessor.get(ICommandService);
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const selectionManagerService = accessor.get(SheetsSelectionsService);

    const defaultValue = 0;

    return {
        id: SetRowHeightCommand.id,
        type: MenuItemType.BUTTON,
        icon: 'AdjustHeight',
        label: {
            name: MENU_ITEM_INPUT_COMPONENT,
            props: {
                prefix: 'rightClick.rowHeight',
                suffix: 'px',
                min: 1,
                max: 1000,
            },
        },
        value$: deriveStateFromActiveSheet$(univerInstanceService, defaultValue, ({ worksheet }) => new Observable((subscriber) => {
            function update() {
                const primary = selectionManagerService.getCurrentLastSelection()?.primary;
                const rowHeight = primary ? worksheet.getRowHeight(primary.startRow) : defaultValue;
                subscriber.next(rowHeight);
            }

            const disposable = commandService.onCommandExecuted((c) => {
                const id = c.id;
                if (id === SetRangeValuesMutation.id || id === SetSelectionsOperation.id || id === SetWorksheetRowIsAutoHeightMutation.id) {
                    return update();
                }
            });

            update();
            return disposable.dispose;
        })),
        hidden$: getCurrentRangeDisable$(accessor, { workbookTypes: [WorkbookEditablePermission], worksheetTypes: [WorksheetEditPermission, WorksheetSetRowStylePermission], rangeTypes: [RangeProtectionPermissionEditPoint] }),
    };
}