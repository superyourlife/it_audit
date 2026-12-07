import { IDescriptionService } from "@univerjs/sheets-formula";
import {
  functionArray,
  functionCompatibility,
  functionCube,
  functionDatabase,
  functionDate,
  functionEngineering,
  functionFinancial,
  functionInformation,
  functionLogical,
  functionLookup,
  functionMath,
  functionMeta,
  functionStatistical,
  functionText,
  functionUniver,
  functionWeb,
  IFunctionNames,
} from "@univerjs/engine-formula";

import { FUNCTION_LIST_USER } from "../extentions/custom-formula/description";

export const remainFunctions = ["SUM", "CONCAT", "MIN", "MAX", "COUNT", "AVERAGEA"];

export const availableFunctions = [
  ...remainFunctions,
  ...FUNCTION_LIST_USER.map((i) => i.functionName),
];

export function unregisterDescriptions(univer) {
  const injector = univer.__getInjector();
  const descriptionService = injector.get(IDescriptionService);
  const functions = [
    ...functionArray,
    ...functionCompatibility,
    ...functionCube,
    ...functionDatabase,
    ...functionDate,
    ...functionEngineering,
    ...functionFinancial,
    ...functionInformation,
    ...functionLogical,
    ...functionLookup,
    ...functionMath,
    ...functionMeta,
    ...functionStatistical,
    ...functionText,
    ...functionUniver,
    ...functionWeb,
  ]
    .map((item) => item[1])
    .filter((name) => {
      return !remainFunctions.includes(name);
    }) as IFunctionNames[];
  descriptionService.unregisterDescriptions(functions);
}
