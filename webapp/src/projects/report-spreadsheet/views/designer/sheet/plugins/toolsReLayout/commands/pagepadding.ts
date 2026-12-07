import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const PagePaddingOperation: ICommand = {
  id: "report-menu.operation.page-padding",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor, params) => {
    const commandService = accessor.get(ICommandService);
    if (params?.value == "custom") {
      commandService.executeCommand(MorePaddingOperation.id);
    } else {
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const undoRedoService = accessor.get(IUndoRedoService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return false;
      const custom = target.worksheet.getCustomMetadata();
      const undoParam = {
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        custom: {
          presetPadding: custom?.page?.presetPadding,
          paddingTop: custom?.page?.paddingTop,
          paddingLeft: custom?.page?.paddingLeft,
          paddingRight: custom?.page?.paddingRight,
          paddingBottom: custom?.page?.paddingBottom,
        },
      };

      const redoParam = {
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        custom: {
          presetPadding: params?.value || params?.presetPadding,
          paddingTop: params?.paddingTop,
          paddingLeft: params?.paddingLeft,
          paddingRight: params?.paddingRight,
          paddingBottom: params?.paddingBottom,
        },
      };
      const result = commandService.syncExecuteCommand(PagePaddingMutation.id, redoParam);
      if (!result) {
        return false;
      }

      undoRedoService.pushUndoRedo({
        unitID: target.unitId,
        undoMutations: [{ id: PagePaddingMutation.id, params: undoParam }],
        redoMutations: [{ id: PagePaddingMutation.id, params: redoParam }],
      });
    }

    return true;
  },
};

export const PagePaddingMutation: ICommand = {
  id: "report-menu.mutation.page-padding",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params) => {
    const { unitId, subUnitId, custom } = params;
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    const oldMeta = worksheet.getCustomMetadata();
    worksheet.setCustomMetadata({
      ...oldMeta,
      page: {
        ...oldMeta?.page,
        ...custom,
      },
    });

    return true;
  },
};

export const UNIVER_SHEET_PAGE_PADDING_DIALOG_ID = "UNIVER_SHEET_PAGE_PADDING_DIALOG_ID";
export const MorePaddingOperation: ICommand = {
  id: "report-menu.operation.more-padding",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_PAGE_PADDING_DIALOG_ID,
      title: { title: "menu.padding" },
      children: { label: { name: "PaddingSetting", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_PAGE_PADDING_DIALOG_ID),
    });

    return true;
  },
};
