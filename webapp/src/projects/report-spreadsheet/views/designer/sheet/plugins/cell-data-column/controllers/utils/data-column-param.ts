import { ReportTypeOperation } from "../../../toolsReLayout/commands/reporttype";
export function getDataColumnParam(command) {
  const { id, params } = command;
  let result: any = null;
  if (id == ReportTypeOperation.id && params.value == "list") {
    // 报表类型切换, 分组表改清单表
    result = {
      unitId: params.unitId,
      sheetId: params.subUnitId,
      value: params.value,
    };
  }
  return result;
}
