import { kebabToBigCamel } from "../../../form-lib/utils";

const modules = import.meta.glob("./**/index.tsx", { eager: true });
const settersMap = Object.keys(modules).reduce((obj, key) => {
  const [_, dirname] = key.match(/.*\/([^\/]+)\/[^\/]+$/) as RegExpMatchArray;
  const registerName = kebabToBigCamel(dirname);
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

export default settersMap;
