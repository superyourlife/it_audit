import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import { WatermarkService, WatermarkTextBaseConfig } from "@univerjs/watermark";
import { IWatermarkTypeEnum } from "@univerjs/engine-render";

export const UNIVER_SHEET_WATERMARK_DIALOG_ID = "UNIVER_SHEET_WATERMARK_DIALOG_ID";
export const WatermarkOperation: ICommand = {
  id: "report-menu.operation.watermark",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_WATERMARK_DIALOG_ID,
      title: { title: "menu.watermark" },
      children: { label: { name: "Watermark", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_WATERMARK_DIALOG_ID),
    });

    return true;
  },
};

export const SetWatermarkOperation: ICommand = {
  id: "report-menu.operation.set-watermark",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: custom?.watermark,
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: params,
    };
    const result = commandService.syncExecuteCommand(SetWatermarkMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: SetWatermarkMutation.id, params: undoParam }],
      redoMutations: [{ id: SetWatermarkMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const SetWatermarkMutation: ICommand = {
  id: "report-menu.nmutation.set-watermark",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { custom, unitId } = params;

    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const oldMeta = workbook.getCustomMetadata();
    workbook.setCustomMetadata({
      ...oldMeta,
      watermark: custom,
    });

    const univerWatermarkService = accessor.get(WatermarkService);
    if (custom?.enabled) {
      univerWatermarkService.updateWatermarkConfig({
        type: IWatermarkTypeEnum.Text,
        config: {
          text: {
            ...WatermarkTextBaseConfig,
            ...toRaw(custom),
          },
        },
      });
    } else {
      univerWatermarkService.deleteWatermarkConfig();
    }

    return true;
  },
};
