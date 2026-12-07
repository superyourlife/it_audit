import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType } from "@univerjs/core";

export const QueryFormMutation: ICommand = {
  id: "report-menu.mutation.query-form",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor) => {
    return true;
  },
};
