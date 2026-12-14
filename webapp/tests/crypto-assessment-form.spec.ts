/** @jest-environment node */

import {
  changeField,
  fieldsFor,
  fieldVisible,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import { getFillInstruction } from "../src/projects/data-fill-management/views/edit-fill-content/model/formPresentation";

const code = "2010200";
const reportIssued = "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告";
const reportFiled = "将评估报告报密码局备案";
const details = {
  assessmentOrg: "测评机构",
  assessmentResult: "通过",
  assessmentDate: "2026-01",
};
const detailFields = fieldsFor(code).filter((field) => field.name in details);

describe("商用密码应用安全评估", () => {
  it("使用字典单选并在填报说明中保留换行", () => {
    const field = fieldsFor(code).find((item) => item.name === "assessmentDone")!;
    expect(field).toMatchObject({
      label: "开展商用密码应用安全评估情况",
      dictionaryCode: "CRYPTO_ASSESSMENT",
      indicatorCode: "2010202",
      control: "select",
      multilineInstruction: true,
      valueType: "string",
    });
    expect(field.choices).toBeUndefined();
    expect(getFillInstruction(code, "assessmentDone", field)).toBe(
      `选择是否已对该应用开展安全评估；\n选择：${reportIssued} 或者 ${reportFiled} 才需要填写剩余表单项。`,
    );
  });

  it.each([reportIssued, reportFiled])("选择「%s」时明细显示且提交必填", (assessmentDone) => {
    const row = { systemName: "系统", assessmentDone };
    expect(detailFields.every((field) => fieldVisible(code, field, row, {}))).toBe(true);
    expect(validateCategory(code, [row], {}, "save")).toEqual([]);
    expect(validateCategory(code, [row], {}, "submit").map(({ path }) => path)).toEqual(
      detailFields.map(({ name }) => `data[0].${name}`),
    );
    expect(validateCategory(code, [{ ...row, ...details }], {}, "submit")).toEqual([]);
  });

  it.each(["", "其他状态", "测评机构出具针对系统的商用密码应用安全性评估报告"])(
    "评估情况为「%s」时隐藏明细并清理保存数据",
    (assessmentDone) => {
      const row = { systemName: "系统", assessmentDone, ...details };
      expect(detailFields.some((field) => fieldVisible(code, field, row, {}))).toBe(false);
      expect(prepareCategorySaveData(code, [row])[0]).toEqual({
        ...row,
        assessmentOrg: "",
        assessmentResult: "",
        assessmentDate: "",
      });
    },
  );

  it.each([reportFiled, "其他状态", ""])("从已出具报告切换至「%s」时清空本行明细", (status) => {
    const row = { systemName: "系统", assessmentDone: reportIssued, ...details };
    changeField(code, row, "assessmentDone", status);
    expect(row).toEqual({
      systemName: "系统",
      assessmentDone: status,
      assessmentOrg: "",
      assessmentResult: "",
      assessmentDate: "",
    });
  });
});
