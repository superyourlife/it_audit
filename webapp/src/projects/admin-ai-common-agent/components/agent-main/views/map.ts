const modules: any = import.meta.glob("./**/index.tsx", { eager: true });

let viewsMap: any = {};

for (const path in modules) {
  const match = path.match(/([^\/]+)\/index\.tsx$/);
  if (match) {
    viewsMap[match[1]] = modules[path].default;
  }
}

export default viewsMap;
