import type { ICommand, IAccessor } from "@univerjs/core";
import { BooleanNumber, CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const AutoQueryOperation: ICommand = {
  id: "report-menu.operation.auto-query",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      autoQuery: custom?.autoQuery ? BooleanNumber.FALSE : BooleanNumber.TRUE,
    });

    return true;
  },
};
