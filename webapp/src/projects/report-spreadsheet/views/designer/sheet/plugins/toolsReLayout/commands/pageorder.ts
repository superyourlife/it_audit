import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PageOrderOperation: ICommand = {
  id: "report-menu.operation.page-order",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.worksheet.getCustomMetadata();
    target.worksheet.setCustomMetadata({
      ...custom,
      page: {
        ...custom?.page,
        order: params?.value,
      },
    });

    return true;
  },
};
