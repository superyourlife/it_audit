import { readFileSync, readdirSync, statSync, writeFileSync } from "node:fs";
import { join, resolve } from "node:path";
import type { Plugin } from "vite";

const OUTPUT_DIR = "dist";
const TARGET_DIR = "echarts-map-offline";
const LOG_PREFIX = "[minify-public-json]";

function collectJsonFiles(dir: string, files: string[] = []): string[] {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const fullPath = join(dir, entry.name);
    if (entry.isDirectory()) {
      collectJsonFiles(fullPath, files);
    } else if (entry.isFile() && entry.name.endsWith(".json")) {
      files.push(fullPath);
    }
  }
  return files;
}

function toMB(bytes: number): string {
  return `${(bytes / 1024 / 1024).toFixed(2)}MB`;
}

/**
 * 构建后将 public/echarts-map-offline 下的地图 JSON 压缩为紧凑格式。
 * 源文件保持缩进格式，避免 3000+ 文件的大 diff；仅作用于构建产物。
 * 可通过环境变量 SKIP_PUBLIC_JSON_MINIFY=1 关闭。
 */
export default function minifyPublicJson(): Plugin {
  return {
    name: "koca:minify-public-json",
    apply: "build",
    closeBundle() {
      if (process.env.SKIP_PUBLIC_JSON_MINIFY === "1") {
        console.log(`${LOG_PREFIX} skipped by SKIP_PUBLIC_JSON_MINIFY=1`);
        return;
      }

      const targetDir = resolve(process.cwd(), OUTPUT_DIR, TARGET_DIR);
      let files: string[] = [];
      try {
        if (!statSync(targetDir).isDirectory()) return;
        files = collectJsonFiles(targetDir);
      } catch {
        console.warn(`${LOG_PREFIX} target dir not found: ${targetDir}`);
        return;
      }

      const startTime = Date.now();
      let before = 0;
      let after = 0;
      let skipped = 0;

      for (const file of files) {
        try {
          const raw = readFileSync(file, "utf8").replace(/^\uFEFF/, "");
          const compact = JSON.stringify(JSON.parse(raw));
          before += Buffer.byteLength(raw);
          after += Buffer.byteLength(compact);
          if (compact.length < raw.length) {
            writeFileSync(file, compact);
          }
        } catch {
          skipped += 1;
          console.warn(`${LOG_PREFIX} skip invalid json: ${file}`);
        }
      }

      const ratio = before > 0 ? ((after / before) * 100).toFixed(1) : "0.0";
      console.log(
        `${LOG_PREFIX} ${files.length} files, ${toMB(before)} -> ${toMB(after)} (${ratio}%), ` +
          `${skipped} skipped, ${Date.now() - startTime}ms`,
      );
    },
  };
}
