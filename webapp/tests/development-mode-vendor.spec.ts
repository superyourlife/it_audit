/** @jest-environment node */

import {
  changeField,
  fieldRequired,
  fieldsFor,
  prepareCategorySaveData,
  validateCategory,
  vendorFieldReadOnly,
  type FormRecord,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";

const vendor = { vendorName: "信息技术服务商", vendorCode: "91310115123456789X" };
const noVendor = { vendorName: "无", vendorCode: "无" };
const vendorErrors = (issues: ReturnType<typeof validateCategory>) =>
  issues.filter(({ path }) => /^data\[0\]\.vendor(Name|Code)$/.test(path));

describe("填报模式与服务商联动", () => {
  it.each([
    ["1060000", "1060108", "DEV_MODE"],
    ["1080000", "1080102", "DEV_MODE"],
    ["1090000", "1090102", "BUILD_MODE"],
  ] as const)("%s 的模式下拉取表单字典", (code, indicatorCode, dictionaryCode) => {
    const field = fieldsFor(code).find((item) => item.indicatorCode === indicatorCode);
    expect(field).toMatchObject({ dictionaryCode, control: "select" });
    expect(field?.choices).toBeUndefined();
  });

  it.each(["1060000", "1080000"] as const)("%s 按开发模式联动和校验服务商", (code) => {
    const fields = fieldsFor(code).filter((field) => field.name in vendor);
    expect(fields).toHaveLength(2);
    for (const devMode of ["完全自主开发", "核心自主开发", "引进后自主开发"]) {
      const record: FormRecord = { ...vendor };
      changeField(code, record, "devMode", devMode);
      expect(record).toMatchObject(noVendor);
      expect(prepareCategorySaveData(code, [{ devMode, ...vendor }])[0]).toMatchObject(noVendor);
      expect(vendorErrors(validateCategory(code, [{ devMode }], {}, "submit"))).toEqual([]);
      for (const field of fields) {
        expect(vendorFieldReadOnly(code, field.name, record)).toBe(true);
        expect(fieldRequired(code, field, record, {})).toBe(false);
      }
    }

    for (const devMode of ["联合开发", "外包开发", "外购"]) {
      const record: FormRecord = { devMode: "完全自主开发", ...noVendor };
      changeField(code, record, "devMode", devMode);
      expect(record).toMatchObject({ vendorName: "", vendorCode: "" });
      for (const field of fields) {
        expect(vendorFieldReadOnly(code, field.name, record)).toBe(false);
        expect(fieldRequired(code, field, record, {})).toBe(true);
      }
      expect(vendorErrors(validateCategory(code, [record], {}, "submit"))).toHaveLength(2);
      expect(vendorErrors(validateCategory(code, [{ devMode, ...noVendor }]))).toHaveLength(2);
      expect(
        vendorErrors(validateCategory(code, [{ devMode, ...vendor, vendorCode: "ABC" }])),
      ).toHaveLength(1);
      expect(vendorErrors(validateCategory(code, [{ devMode, ...vendor }]))).toEqual([]);
    }
  });

  it("回存旧门户网站外包记录时保留服务商信息", () => {
    for (const devMode of ["整体外包", "部分外包"]) {
      expect(prepareCategorySaveData("1080000", [{ devMode, ...vendor }])[0]).toMatchObject(vendor);
      expect(vendorErrors(validateCategory("1080000", [{ devMode, ...vendor }]))).toEqual([]);
    }
  });

  it("人工智能自研时填无，切回合作开发时移除占位值", () => {
    const code = "1090000";
    const record: FormRecord = { buildMode: "合作开发", ...vendor };
    changeField(code, record, "buildMode", "自研");
    expect(record).toMatchObject(noVendor);
    expect(prepareCategorySaveData(code, [{ buildMode: "自研" }])[0]).toMatchObject(noVendor);
    expect(vendorErrors(validateCategory(code, [record], {}, "submit"))).toEqual([]);
    changeField(code, record, "buildMode", "合作开发");
    expect(record).toMatchObject({ vendorName: "", vendorCode: "" });
    expect(vendorErrors(validateCategory(code, [record], {}, "submit"))).toHaveLength(2);
  });
});
