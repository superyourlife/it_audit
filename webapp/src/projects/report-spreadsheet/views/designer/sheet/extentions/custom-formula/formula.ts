import type { BaseValueObject } from "@univerjs/engine-formula";
import { BaseFunction, StringValueObject } from "@univerjs/engine-formula";
import { functionName } from "./constant";

/**
 * Function algorithm
 */
export class Cnmoney extends BaseFunction {
  override calculate(...variants: BaseValueObject[]) {
    return StringValueObject.create(
      `${functionName.CNMONEY}(${variants.map((vt) => vt.getValue()).join(",")})`,
    );
  }
}

// Mapping of algorithms and names
export const functionUser = [[Cnmoney, functionName.CNMONEY]];
