import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const PageHeaderOperation: ICommand = {
  id: "report-menu.operation.page-header",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);
    const dialogId = "UNIVER_SHEET_PAGE_HEADER_DIALOG_ID";

    dialogService.open({
      id: dialogId,
      title: { title: "menu.pageSetting" },
      children: { label: { name: "PageSetting", props: { accessor } } },
      width: 800,
      destroyOnClose: true,
      onClose: () => dialogService.close(dialogId),
    });

    return true;
  },
};
