import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PageSizeOperation: ICommand = {
  id: "report-menu.operation.page-size",
  type: CommandType.COMMAND,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);

    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.worksheet.getCustomMetadata();
    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: {
        presetSize: custom?.page?.presetSize,
        width: custom?.page?.width,
        height: custom?.page?.height,
      },
    };
    let newMeta: any = {};
    if (typeof params?.value == "string") {
      newMeta = {
        presetSize: params?.value,
        width: "",
        height: "",
      };
    } else {
      newMeta = {
        presetSize: "custom",
        width: params?.value?.width,
        height: params?.value?.height,
      };
    }

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: newMeta,
    };
    const result = commandService.syncExecuteCommand(PageSizeMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: PageSizeMutation.id, params: undoParam }],
      redoMutations: [{ id: PageSizeMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const PageSizeMutation: ICommand = {
  id: "report-menu.mutation.page-size",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params) => {
    const { custom, unitId, subUnitId } = params;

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
