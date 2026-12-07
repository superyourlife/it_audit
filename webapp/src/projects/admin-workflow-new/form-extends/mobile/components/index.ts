/*
 * @Author: luoguo
 * @Date: 2025-06-25 14:07:45
 * @LastEditTime: 2025-06-25 14:18:32
 * @LastEditors: luoguo
 * @Description:
 */
import { kebabToBigCamel } from "../../utils";

const modules = import.meta.glob("./**/index.tsx", { eager: true });
const componentsMap = Object.keys(modules).reduce((obj, key) => {
  const [_, dirname] = key.match(/.*\/([^\/]+)\/[^\/]+$/) as RegExpMatchArray;
  let registerName = kebabToBigCamel(dirname);
  if (!registerName.endsWith("Mobile")) {
    registerName = registerName + "Mobile";
  }
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

export default componentsMap;
