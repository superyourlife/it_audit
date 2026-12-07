import { kebabToBigCamel } from "../utils";
import pluginCenter from "../plugin-center";

// 加载默认组件
const modules = import.meta.glob("./**/index.tsx", { eager: true });
const defaultComponents = Object.keys(modules).reduce((obj, key) => {
  const [_, dirname] = key.match(/.*\/([^\/]+)\/[^\/]+$/) as RegExpMatchArray;
  const registerName = kebabToBigCamel(dirname);
  // eslint-disable-next-line @typescript-eslint/ban-ts-comment
  // @ts-ignore
  obj[registerName] = modules[key].default;
  return obj;
}, {});

// 注册默认组件到插件中心
pluginCenter.registerComponents(defaultComponents);

// 导出所有注册的组件（包括默认组件和通过插件注册的组件）
export default pluginCenter.getComponents();
