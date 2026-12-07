import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType } from "@univerjs/core";

export const DataSubjectParamMutation: ICommand = {
  id: "report-attr.mutation.dataSubject-param",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor) => {
    return true;
  },
};
