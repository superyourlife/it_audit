// 物料机制
// 1. 从report-dashboard/setters report-dashboard/extend/setters中收集setter组件
// 2. 组件名称作为Map的key值
const modules: Record<string, any> = import.meta.glob(
  ["./**/index.tsx", "../extend/setters/**/index.tsx"],
  { eager: true },
);

const SetterMap = Object.values(modules).reduce((map: any, item: any) => {
  map[item.default.name] = item.default;
  return map;
}, {});

export default SetterMap;
