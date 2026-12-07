// 批量导入某个文件夹下的所有组件
const components = {};
// console.log(3333);
// const componentFiles: any = import.meta.glob("../../src/cards/*/index.(tsx|vue|ts)");
// console.log(222, componentFiles);
// // 遍历文件路径
// for (const path in componentFiles) {
//   // 使用正则表达式提取 ** 部分的路径
//   const match = path.match(/\/cards\/(.*?)\/[^/]+\.(tsx|vue|ts)$/);
//   if (match && componentFiles[path].default) {
//     const componentName = match[1]; // 这里是 ** 部分的路径
//     components[componentName] = componentFiles[path].default;
//     console.log(111, componentName, componentFiles[path].default);
//   }
// }

export const loadComponents = async (app, callback) => {
  const componentModules = import.meta.glob("../../src/cards/*/index.(tsx|vue|ts)");
  for (const [path, loader] of Object.entries(componentModules)) {
    const module = await loader();
    const componentName = path.split("/").slice(-2, -1)[0]; // 根据路径提取组件名称
    app.component(componentName, module.default);
    components[componentName] = module.default;
    console.log(111, componentName, module.default);
  }
  callback?.();
};

export function getComponents() {
  console.log(123123123, components)
  return components;
}

export { components };
