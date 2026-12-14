/** @jest-environment node */

import {
  changeField,
  fieldsFor,
  fieldRequired,
  fieldVisible,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import { getFillInstruction } from "../src/projects/data-fill-management/views/edit-fill-content/model/formPresentation";

const code = "2010100";
const fields = fieldsFor(code);
const systemName = fields.find((field) => field.name === "systemNameLv0")!;
const filingDetails = {
  filingCertificateNo: "CERT-001",
  classificationDate: "2026-01",
  assessmentReportDate: "无",
};
const filingFields = fields
  .find((field) => field.name === "levelProtectionSystems")!
  .children!.filter((field) => field.name in filingDetails);
const system = { filedSystemName: "交易系统", classificationLevel: "未定级" };

describe("网络安全等级保护", () => {
  it("仅在未覆盖全部系统时显示并要求填写 2010107", () => {
    const form = { coversAllInformationSystems: "否", levelProtectionSystems: [system] };
    expect(systemName).toMatchObject({ indicatorCode: "2010107", control: "input" });
    expect(getFillInstruction(code, "systemNameLv0", systemName)).toBe("填写没有定级的系统名称。");
    expect(fieldVisible(code, systemName, form, {})).toBe(true);
    expect(fieldRequired(code, systemName, form, {})).toBe(true);
    expect(validateCategory(code, form, {}, "submit").map(({ path }) => path)).toEqual([
      "data.systemNameLv0",
    ]);

    const covered = { ...form, systemNameLv0: "历史系统名称" };
    changeField(code, covered, "coversAllInformationSystems", "是");
    expect(covered.systemNameLv0).toBe("");
    expect(fieldVisible(code, systemName, covered, {})).toBe(false);
    expect(validateCategory(code, covered, {}, "submit")).toEqual([]);
  });

  it.each(["", "未定级"])("定级级别为「%s」时隐藏并清除历史备案字段", (classificationLevel) => {
    const detail = { ...system, ...filingDetails, classificationLevel };
    const form = { coversAllInformationSystems: "是", levelProtectionSystems: [detail] };
    expect(filingFields.some((field) => fieldVisible(code, field, detail, {}))).toBe(false);
    expect(prepareCategorySaveData(code, form).levelProtectionSystems[0]).toMatchObject({
      filingCertificateNo: "",
      classificationDate: "",
      assessmentReportDate: "",
    });
  });

  it.each(["", "未定级", "三级"])("从二级切换至「%s」时清空备案字段", (classificationLevel) => {
    const detail = { ...system, ...filingDetails, classificationLevel: "二级" };
    changeField(code, detail, "classificationLevel", "二级");
    expect(detail).toMatchObject(filingDetails);
    changeField(code, detail, "classificationLevel", classificationLevel);
    expect(detail).toMatchObject({
      classificationLevel,
      filingCertificateNo: "",
      classificationDate: "",
      assessmentReportDate: "",
    });
    const form = { coversAllInformationSystems: "是", levelProtectionSystems: [detail] };
    expect(validateCategory(code, form, {}, "submit").map(({ path }) => path)).toEqual(
      classificationLevel === "三级"
        ? filingFields.map(({ name }) => `data.levelProtectionSystems[0].${name}`)
        : classificationLevel === ""
          ? ["data.levelProtectionSystems[0].classificationLevel"]
          : [],
    );
  });
});
