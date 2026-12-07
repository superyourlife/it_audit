import type { ICommand, IAccessor } from "@univerjs/core";
import {
  CommandType,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PagiSettingOperation: ICommand = {
  id: "report-menu.operation.pagi-setting",
  type: CommandType.COMMAND,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      remotePagi: params?.value,
    });

    return true;
  },
};
