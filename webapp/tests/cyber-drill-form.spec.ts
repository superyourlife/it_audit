/** @jest-environment node */

import {
  changeField,
  fieldsFor,
  fieldVisible,
  normalizeCategoryData,
  prepareCategorySaveData,
  validateCategory,
  type FormRecord,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import { getFillInstruction } from "../src/projects/data-fill-management/views/edit-fill-content/model/formPresentation";

const code = "2010400";
const [participatedField, detailField] = fieldsFor(code);
const detail = {
  drillLevel: "行业",
  drillPeriod: "2026-09-07-2026-09-11",
  drillResult: "通过",
  issues: "无",
  rectification: "无",
};
const attachment = {
  fileId: "FILE-1",
  fileName: "整改说明.pdf",
  fileType: "pdf",
  fileSize: 1024,
  fileUrl: "",
};
const textDetail = { ...detail, rectificationType: "txt", rectificationAttachment: null };

describe("攻防演练情况", () => {
  it("先展示是或否，并仅在选择是时展示新增明细", () => {
    expect(participatedField).toMatchObject({
      name: "participated",
      indicatorCode: "2010406",
      choices: ["是", "否"],
      required: true,
    });
    expect(getFillInstruction(code, "participated", participatedField)).toBe(
      "选择报告要求年度机构是否参加攻防演习",
    );
    expect(detailField.addDetailLabel).toBe("新增攻防演习明细");
    expect(fieldVisible(code, detailField, { participated: "" }, {})).toBe(false);
    expect(fieldVisible(code, detailField, { participated: "否" }, {})).toBe(false);
    expect(fieldVisible(code, detailField, { participated: "是" }, {})).toBe(true);
  });

  it("选择是时提交至少一条完整明细，允许先保存草稿", () => {
    const form = { participated: "是", drillDetails: [] };
    expect(validateCategory(code, form, {}, "save")).toEqual([]);
    expect(validateCategory(code, form, {}, "submit").map(({ path }) => path)).toEqual([
      "data.drillDetails",
    ]);
    expect(
      validateCategory(code, { ...form, drillDetails: [{}] }, {}, "submit").map(({ path }) => path),
    ).toEqual(Object.keys(detail).map((name) => `data.drillDetails[0].${name}`));
    const complete = { ...form, drillDetails: [detail, { ...detail, drillResult: "良好" }] };
    expect(validateCategory(code, complete, {}, "submit")).toEqual([]);
    expect(prepareCategorySaveData(code, complete)).toEqual({
      participated: "是",
      drillDetails: [textDetail, { ...textDetail, drillResult: "良好" }],
    });
  });

  it("切换到否时清空本年度明细，保存数据也清除已有的无效明细", () => {
    const row = { participated: "是", drillDetails: [detail] };
    changeField(code, row, "participated", "否");
    const expected = { participated: "否", drillDetails: [] };
    expect(row).toEqual(expected);
    expect(prepareCategorySaveData(code, { ...row, drillDetails: [detail] })).toEqual(expected);
    expect(validateCategory(code, row, {}, "submit")).toEqual([]);
  });

  it("切换整改情况填写方式会清空原内容且只影响当前明细", () => {
    const first: FormRecord = { ...textDetail };
    const second: FormRecord = { ...textDetail };
    changeField(code, first, "rectificationType", "file");
    expect(first).toMatchObject({ rectificationType: "file", rectification: "" });
    changeField(code, first, "rectificationAttachment", attachment);
    changeField(code, first, "rectificationType", "file");
    expect(first.rectificationAttachment).toEqual(attachment);
    changeField(code, first, "rectificationType", "txt");
    expect(first).toMatchObject({
      rectificationType: "txt",
      rectification: "",
      rectificationAttachment: null,
    });
    expect(second).toEqual(textDetail);
  });

  it("回显附件并只保存所选填写方式的内容", () => {
    const fileDetail = {
      ...detail,
      rectificationType: "file",
      rectificationAttachment: { ...attachment, fileCode: "FILE-1" },
    };
    const form = {
      participated: "是",
      drillDetails: [fileDetail, { ...detail, rectificationAttachment: attachment }],
    };
    const expected = {
      participated: "是",
      drillDetails: [
        { ...fileDetail, rectification: "", rectificationAttachment: attachment },
        textDetail,
      ],
    };
    expect(normalizeCategoryData(code, JSON.stringify(form))).toEqual(expected);
    expect(prepareCategorySaveData(code, form)).toEqual(expected);
    expect(validateCategory(code, expected, {}, "submit")).toEqual([]);
  });

  it("附件方式允许保存空草稿，提交须有一个有效附件", () => {
    const form = {
      participated: "是",
      drillDetails: [{ ...detail, rectificationType: "file" }],
    };
    expect(validateCategory(code, form, {}, "save")).toEqual([]);
    const missingFile = [{ path: "data.drillDetails[0].rectification", message: "请上传整改情况附件" }];
    expect(validateCategory(code, form, {}, "submit")).toEqual(missingFile);
    const fileDetail = { ...form.drillDetails[0], rectificationAttachment: [attachment, attachment] };
    expect(validateCategory(code, { ...form, drillDetails: [fileDetail] }, {}, "submit")).toEqual(
      missingFile,
    );
  });
});
