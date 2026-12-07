import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const AutoRefreshOperation: ICommand = {
  id: "report-menu.operation.auto-refresh",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      refresh: params?.value,
    });

    return true;
  },
};
