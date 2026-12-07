import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const ModeOperation: ICommand = {
  id: "report-menu.operation.mode",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      mode: params?.value,
    });
    return true;
  },
};
