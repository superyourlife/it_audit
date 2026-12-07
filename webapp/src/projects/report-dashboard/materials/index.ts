// Materials机制
// 1.从/report-dashboard/materials目录下收集物料
// 2.从/report-dashboard/extend/materials目录下收集物料
// 3.文件名称作为Key值
const modules: Record<string, any> = import.meta.glob(
  ["./*.ts", "!./index.ts", "../extend/materials/*.ts"],
  {
    eager: true,
  },
);

const materialMap = Object.keys(modules).reduce((obj, key) => {
  const [_, dirname] = key.match(/([^/]+)\.ts/) as RegExpMatchArray;
  obj[dirname] = modules[key].default;
  return obj;
}, {});

export default materialMap;
