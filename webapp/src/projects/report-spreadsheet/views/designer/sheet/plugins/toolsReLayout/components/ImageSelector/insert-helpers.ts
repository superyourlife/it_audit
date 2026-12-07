import { IUniverInstanceService, UniverInstanceType } from "@univerjs/core";
import type { IAccessor } from "@univerjs/core";

export function getUnitInfo(accessor: IAccessor) {
  const univerInstanceService = accessor.get(IUniverInstanceService);

  const unitId = univerInstanceService
    .getCurrentUnitForType(UniverInstanceType.UNIVER_SHEET)!
    .getUnitId();
  const subUnitId = univerInstanceService
    .getCurrentUnitForType(UniverInstanceType.UNIVER_SHEET)!
    .getActiveSheet()
    .getSheetId();

  return {
    unitId,
    subUnitId,
  };
}
