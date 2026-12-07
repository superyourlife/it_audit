import { toolbarItems } from "/@/projects/report-spreadsheet/constant/setting";
import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IPermissionService,
  IUndoRedoService,
  IUniverInstanceService,
  LocaleService,
  sequenceExecute,
} from "@univerjs/core";
import {
  getSheetCommandTarget,
  PermissionPointsDefinitions,
  SheetInterceptorService,
} from "@univerjs/sheets";
import { ElMessage, ElMessageBox } from "element-plus";
import { cloneDeep } from "lodash-es";

export const ReportTypeOperation: ICommand = {
  id: "report-menu.operation.report-type",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const localeService = accessor.get(LocaleService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const sheetInterceptorService = accessor.get(SheetInterceptorService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom: any = target.workbook.getCustomMetadata();
    // 1. 修改custom
    // 2. 修改权限
    // 3. 数据列
    const undoMutations: any = [];
    const redoMutations: any = [];
    const type = params?.value;
    if (type == "group") {
      redoMutations.push({
        id: ReportTypeMutation.id,
        params: {
          unitId: target.unitId,
          custom: {
            type,
            toolbar: {
              ...custom?.toolbar,
              items: toolbarItems.slice(0),
            },
          },
        },
      });
      undoMutations.push({
        id: ReportTypeMutation.id,
        params: {
          unitId: target.unitId,
          custom: {
            type: "list",
            toolbar: cloneDeep(custom.toolbar),
          },
        },
      });
    } else if (type == "list") {
      const { dataSubject } = custom;
      const sheetList = target.workbook.getSheets().length;
      if (sheetList > 1 || dataSubject?.length > 1) {
        // 页签大于1h
        ElMessage.error(localeService.t("reportType.tips3"));
        return false;
      }
      await ElMessageBox.confirm(
        localeService.t("reportType.tips2"),
        localeService.t("reportType.confirmTitle"),
        {
          type: "warning",
        },
      );

      redoMutations.push({
        id: ReportTypeMutation.id,
        params: {
          unitId: target.unitId,
          custom: {
            mode: "excel",
            type,
            toolbar: {
              ...custom?.toolbar,
              items: toolbarItems.slice(0, 2),
            },
          },
        },
      });
      undoMutations.push({
        id: ReportTypeMutation.id,
        params: {
          unitId: target.unitId,
          custom: {
            mode: custom.mode,
            type: "group",
            toolbar: cloneDeep(custom.toolbar),
          },
        },
      });
    }

    undoMutations.push(
      ...[
        {
          id: SetPermissionMutation.id,
          params: {
            unitId: target.unitId,
            FPointClass: PermissionPointsDefinitions.WorkbookCreateSheetPermission,
            value: type == "list",
          },
        },
        {
          id: SetPermissionMutation.id,
          params: {
            unitId: target.unitId,
            FPointClass: PermissionPointsDefinitions.WorkbookDuplicatePermission,
            value: type == "list",
          },
        },
      ],
    );

    redoMutations.push(
      ...[
        {
          id: SetPermissionMutation.id,
          params: {
            unitId: target.unitId,
            FPointClass: PermissionPointsDefinitions.WorkbookCreateSheetPermission,
            value: type == "group",
          },
        },
        {
          id: SetPermissionMutation.id,
          params: {
            unitId: target.unitId,
            FPointClass: PermissionPointsDefinitions.WorkbookDuplicatePermission,
            value: type == "group",
          },
        },
      ],
    );

    const result = sequenceExecute([...redoMutations], commandService);
    if (!result.result) {
      return false;
    }

    const { undos, redos } = sheetInterceptorService.onCommandExecute({
      id: ReportTypeOperation.id,
      params: { ...params, unitId: target.unitId, subUnitId: target.subUnitId },
    });

    sequenceExecute([...redos], commandService);

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [...undoMutations, ...undos],
      redoMutations: [...redoMutations, ...redos],
    });

    return true;
  },
};

export const ReportTypeMutation: ICommand = {
  id: "report-menu.mutation.report-type",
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
      ...custom,
    });

    return true;
  },
};

export const SetPermissionMutation: ICommand = {
  id: "report-menu.mutation.set-permission",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const _permissionService = accessor.get(IPermissionService);
    const { unitId, FPointClass, value } = params;
    const instance = new FPointClass(unitId);
    const permissionPoint = _permissionService.getPermissionPoint(instance.id);
    if (!permissionPoint) {
      _permissionService.addPermissionPoint(instance);
    }
    _permissionService.updatePermissionPoint(instance.id, value);
    return true;
  },
};
