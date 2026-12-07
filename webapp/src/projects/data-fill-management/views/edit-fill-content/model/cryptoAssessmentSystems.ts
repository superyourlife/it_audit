import { normalizeCategoryData, responseBody } from "./formData";
import type { CryptoAssessmentDTO } from "./types";

const emptyAssessment = (systemName: string): CryptoAssessmentDTO => ({
  systemName,
  assessmentDone: "",
  assessmentOrg: "",
  assessmentResult: "",
  assessmentDate: "",
});

/** 名单为唯一来源；同名历史记录仅沿用首条评估信息，不修改原始数据。 */
export function syncCryptoAssessmentSystems(
  data: unknown,
  response: unknown,
): CryptoAssessmentDTO[] {
  const body = responseBody(response);
  if (!Array.isArray(body) || body.some((name) => typeof name !== "string")) {
    throw new Error("等保三级及以上系统名单返回的数据结构不正确");
  }
  const names = [...new Set(body.map((name: string) => name.trim()).filter(Boolean))];
  const savedByName = new Map<string, CryptoAssessmentDTO>();
  for (const record of normalizeCategoryData("2010200", data)) {
    const name = record.systemName.trim();
    if (!savedByName.has(name)) savedByName.set(name, record);
  }
  return names.map((systemName) => {
    const saved = savedByName.get(systemName);
    return saved ? { ...saved, systemName } : emptyAssessment(systemName);
  });
}

/** 置空仅清除评估信息，保留已获取的系统名单及其顺序。 */
export function clearCryptoAssessmentSystems(data: unknown): CryptoAssessmentDTO[] {
  return normalizeCategoryData("2010200", data).map(({ systemName }) =>
    emptyAssessment(systemName),
  );
}
