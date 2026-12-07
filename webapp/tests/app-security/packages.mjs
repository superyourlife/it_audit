import { createRequire } from "node:module";
import { existsSync, readdirSync } from "node:fs";
import { resolve } from "node:path";

const require = createRequire(import.meta.url);

// 正常安装时走顶层依赖；私有仓库不可用时也可用已下载的公开编译工具做局部检查。
export function resolvePackage(name, preferredVersion = "") {
  try {
    return require.resolve(name);
  } catch (error) {
    if (error.code !== "MODULE_NOT_FOUND") throw error;
    const store = resolve("node_modules/.pnpm");
    if (!existsSync(store)) throw error;
    const prefix = `${name.replaceAll("/", "+")}@`;
    const candidates = readdirSync(store).filter((item) => item.startsWith(prefix));
    candidates.sort(
      (a, b) =>
        Number(b.startsWith(prefix + preferredVersion)) -
          Number(a.startsWith(prefix + preferredVersion)) ||
        b.localeCompare(a, undefined, { numeric: true }),
    );
    for (const item of candidates) {
      const path = resolve(store, item, "node_modules", name);
      if (existsSync(resolve(path, "package.json"))) return require.resolve(path);
    }
    throw error;
  }
}

export function requirePackage(name, preferredVersion = "") {
  return require(resolvePackage(name, preferredVersion));
}
