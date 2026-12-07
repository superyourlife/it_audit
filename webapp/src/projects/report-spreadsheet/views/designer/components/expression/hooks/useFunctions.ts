import { availableFunctions } from "../../../sheet/init-helper/formula";
export function useFunctions() {
  return availableFunctions.map((f) => {
    return {
      code: f,
      name: f,
    };
  });
}
