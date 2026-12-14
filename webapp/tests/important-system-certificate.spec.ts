/** @jest-environment node */

import {
  changeField,
  fieldRequired,
  fieldsFor,
  fieldVisible,
  importantSystemCertificateReadOnly,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";

describe("重要信息系统备案证书编号", () => {
  const category = "1060000";
  const certificate = fieldsFor(category).find((field) => field.name === "certificateNo")!;
  const certificateIssues = (protectionLevel: string, certificateNo: string) =>
    validateCategory(category, [{ protectionLevel, certificateNo }], {}, "submit").filter(
      (issue) => issue.path === "data[0].certificateNo",
    );

  it.each(["一级", "未定级"])("%s 展示只读值“无”，切回二级时清空", (level) => {
    const record = { protectionLevel: "二级", certificateNo: "CERT-01" };
    expect(certificate).toMatchObject({ association: "CERNO", control: "select", valueType: "string" });
    changeField(category, record, "protectionLevel", level);
    expect(record.certificateNo).toBe("无");
    expect(fieldVisible(category, certificate, record, {})).toBe(true);
    expect(fieldRequired(category, certificate, record, {})).toBe(false);
    expect(importantSystemCertificateReadOnly(record.protectionLevel)).toBe(true);
    expect(prepareCategorySaveData(category, [{ protectionLevel: level }])[0].certificateNo).toBe("无");
    changeField(category, record, "protectionLevel", "二级");
    expect(record.certificateNo).toBe("");
    expect(fieldRequired(category, certificate, record, {})).toBe(true);
  });

  it.each(["二级", "三级", "四级", "五级"])("%s 拒绝空值和“无”", (level) => {
    expect(certificateIssues(level, "")).toHaveLength(1);
    expect(certificateIssues(level, "无")).toHaveLength(1);
    expect(certificateIssues(level, "CERT-01")).toHaveLength(0);
  });
});
