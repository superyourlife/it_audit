import type { AppSecurityKind } from "../types";

const baseUrl = "it-situation/api/safe-manage";

// 资讯三个文件接口目前使用中文路径，与当前后端 Controller 保持一致。
export function apiUrl(kind: AppSecurityKind, action: string): string {
  const newsActions: Record<string, string> = {
    import: "导入",
    export: "导出",
    "import-template": "下载导入模板",
  };
  return `${baseUrl}/${kind}/${kind === "news" ? newsActions[action] || action : action}`;
}

export const dictUrl = `${baseUrl}/dict`;
export const permissionsUrl = `${baseUrl}/permissions`;
export const departmentUrl = "it-situation/api/user-department";
