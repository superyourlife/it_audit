import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService, ICommandService } from "@univerjs/core";
import {
  getSheetCommandTarget,
  SetRangeValuesCommand,
  SheetsSelectionsService,
} from "@univerjs/sheets";

export const InsertTextCommand: ICommand = {
  id: "report-menu.operation.insert-text",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor) => {
    const commandService = accessor.get(ICommandService);
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const selectionManagerService = accessor.get(SheetsSelectionsService);
    let range;
    if (!range) {
      range = selectionManagerService.getCurrentLastSelection()?.range;
    }

    commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      value: {
        v: "",
      },
    });

    return true;
  },
};
