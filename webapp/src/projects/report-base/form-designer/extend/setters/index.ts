import { kebabToBigCamel } from "../utils";
import pluginCenter from "../plugin-center";

// 加载默认设置器
const modules = import.meta.glob("./**/index.tsx", { eager: true });
const defaultSetters = Object.keys(modules).reduce((obj, key) => {
  const [_, dirname] = key.match(/.*\/([^\/]+)\/[^\/]+$/) as RegExpMatchArray;
  const registerName = kebabToBigCamel(dirname);
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

// 注册默认设置器到插件中心
pluginCenter.registerSetters(defaultSetters);

// 导出所有注册的设置器（包括默认设置器和通过插件注册的设置器）
export default pluginCenter.getSetters();
