const extendComp: any = import.meta.glob("./**/index.tsx", { eager: true });

const compMap = Object.keys(extendComp).reduce((m: any, path: any) => {
  const name = path.match(/\.\/([^/]+)\//)[1];
  m[name] = extendComp[path].default;
  return m;
}, {});
export const extendCompMap = {
  ...compMap,
  Pivot: compMap.BiFrame,
  AdHoc: compMap.BiFrame,
  Dashboard: compMap.BiFrame,
  Spreadsheet: compMap.BiFrame,
};
