import type { IFunctionInfo } from "@univerjs/engine-formula";
import { FunctionType } from "@univerjs/engine-formula";
import { functionName } from "./constant";

/**
 * description
 */
export const FUNCTION_LIST_USER: IFunctionInfo[] = [
  {
    functionName: functionName.CNMONEY,
    aliasFunctionName: "formulaCustom.CNMONEY.aliasFunctionName",
    functionType: FunctionType.User,
    description: "formulaCustom.CNMONEY.description",
    abstract: "formulaCustom.CNMONEY.abstract",
    functionParameter: [
      {
        name: "formulaCustom.CNMONEY.functionParameter.number.name",
        detail: "formulaCustom.CNMONEY.functionParameter.number.detail",
        example: "1234",
        require: 1,
        repeat: 0,
      },
      {
        name: "formulaCustom.CNMONEY.functionParameter.unit.name",
        detail: "formulaCustom.CNMONEY.functionParameter.unit.detail",
        example: '"w"',
        require: 0,
        repeat: 0,
      },
    ],
  },
];
