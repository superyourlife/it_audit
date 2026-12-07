import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType } from "@univerjs/core";
import { Expression } from "../../../../components/expression/expression";
import { insertFormula } from "../../../../utils/cell";

export const InsertFormulaCommand: ICommand = {
  id: "report-menu.operation.insert-formula",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor) => {
    const expression = accessor.get(Expression);
    const expr = await expression.show("");

    return insertFormula(accessor, expr);
  },
};
