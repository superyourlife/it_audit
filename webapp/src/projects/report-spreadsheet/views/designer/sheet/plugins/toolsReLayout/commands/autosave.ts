import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { setAutoSave } from "../../../init-helper/autoSave";
const { REPORT_AUTO_SAVE } = (window as any).__PRODUCTION__KOCA__CONF__ ?? {};

export const AutoSaveOperation: ICommand = {
  id: "report-menu.operation.auto-save",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor, params: any) => {
    const autoSave =
      localStorage.getItem("AUTOSAVE") || (REPORT_AUTO_SAVE ? "disabled" : "enabled");
    localStorage.setItem("AUTOSAVE", autoSave == "enabled" ? "disabled" : "enabled");
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    if (!autoSave) {
      setAutoSave(target.workbook, target.unitId);
    }

    return true;
  },
};
