import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_PARAM_SETTING_DIALOG_ID = "UNIVER_SHEET_PARAM_SETTING_DIALOG_ID";
export const ParamSettingOperation: ICommand = {
  id: "report-menu.operation.param-setting",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_PARAM_SETTING_DIALOG_ID,
      title: { title: "menu.paramSetting" },
      children: { label: { name: "ParamSetting", props: { accessor } } },
      width: 800,
      // style: {
      //   height: "500px",
      // },
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_PARAM_SETTING_DIALOG_ID),
    });

    return true;
  },
};

export const ParamSettingMutation: ICommand = {
  id: "report-menu.mutation.param-setting",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      params,
    });
    return true;
  },
};
