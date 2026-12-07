const modules: any = import.meta.glob("./**/index.tsx", { eager: true });

let rendersMap: any = {};

for (const path in modules) {
  const match = path.match(/([^\/]+)\/index\.tsx$/);
  if (match) {
    rendersMap[match[1]] = modules[path].default;
  }
}

export default rendersMap;
