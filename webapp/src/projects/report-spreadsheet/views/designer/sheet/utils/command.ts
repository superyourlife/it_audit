import { IUniverInstanceService } from "@univerjs/core";
import type { IAccessor } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export function getCommandTarget(accessor: IAccessor) {
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const target = getSheetCommandTarget(univerInstanceService);

  return target;
}
