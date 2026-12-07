/*
 * @Author: luoguo
 * @Date: 2025-06-25 14:08:13
 * @LastEditTime: 2025-06-25 14:56:10
 * @LastEditors: luoguo
 * @Description:
 */
import { kebabToBigCamel } from "../../utils";

const modules = import.meta.glob("./custom/*.ts", { eager: true });
const materialMap = Object.keys(modules).reduce((obj, key) => {
  // const ret = key.match(/\/(.*)\./) as RegExpMatchArray;
  const [_, dirname] = key.match(/\/([^/.]+)\./) as RegExpMatchArray;
  const registerName = kebabToBigCamel(dirname);
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

export default materialMap;
