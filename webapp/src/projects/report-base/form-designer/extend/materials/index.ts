import { kebabToBigCamel } from "../utils";
import pluginCenter from "../plugin-center";

// 加载默认材料
const modules = import.meta.glob("./**/*.ts", { eager: true });
const defaultMaterials = Object.keys(modules).reduce((obj, key) => {
  // const ret = key.match(/\/(.*)\/) as RegExpMatchArray;
  const [_, dirname] = key.match(/\/([^/.]+)\./) as RegExpMatchArray;
  const registerName = kebabToBigCamel(dirname);
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

// 注册默认材料到插件中心
pluginCenter.registerMaterials(defaultMaterials);

// 导出所有注册的材料（包括默认材料和通过插件注册的材料）
export default pluginCenter.getMaterials();
