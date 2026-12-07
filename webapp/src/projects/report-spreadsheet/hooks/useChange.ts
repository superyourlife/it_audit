import { Md5 } from "ts-md5";

let oldHash = "";
export function useChange() {
  const hasChanged = (schema) => {
    const hashStr = Md5.hashStr(JSON.stringify(schema));
    if (!oldHash) {
      oldHash = hashStr;
      return false;
    } else if (oldHash != hashStr) {
      return true;
    }
    return false;
  };

  const setChange = (schema) => {
    const hashStr = Md5.hashStr(JSON.stringify(schema));
    oldHash = hashStr;
  };

  return {
    hasChanged,
    setChange,
  };
}
