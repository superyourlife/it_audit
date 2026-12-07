const internalModules: any = import.meta.glob("./**/index.tsx", { eager: true });
const outerModules: any = import.meta.glob(
  "@/projects/**/ai-common-agent-extends/message-list-footer/**/index.tsx",
  {
    eager: true,
  },
);
const allModules = Object.assign({}, internalModules, outerModules);

let rendersMap: any = {};

for (const path in allModules) {
  const match = path.match(/([^\/]+)\/index\.tsx$/);
  if (match) {
    rendersMap[match[1]] = allModules[path].default;
  }
}

export default rendersMap;
