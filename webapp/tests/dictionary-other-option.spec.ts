/** @jest-environment node */

import {
  changeField,
  emptyRecord,
  fieldsFor,
  fieldVisible,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";

describe("填报字典的其他选项", () => {
  it.each([
    ["1120400", "type", "其他", "路由器"],
    ["1060000", "backupType", "全量,其他", "全量"],
    ["1060000", "vulnScanFrequency", "其他", "每周"],
    ["1060000", "pentestFrequency", "其它", "每年"],
  ] as const)("按 %s 的 %s 选项显示、校验和清空自定义值", (code, name, other, normal) => {
    const fields = fieldsFor(code);
    const record = emptyRecord(fields);
    const custom = fields[fields.findIndex((field) => field.name === name) + 1];
    expect(custom.name).toBe(`${name}Value`);
    expect(fieldVisible(code, custom, record, {})).toBe(false);

    changeField(code, record, name, other);
    expect(fieldVisible(code, custom, record, {})).toBe(true);
    const issue = { path: `data[0].${custom.name}`, message: `${custom.label}不能为空` };
    expect(validateCategory(code, [record], {}, "save")).not.toContainEqual(issue);
    expect(validateCategory(code, [record], {}, "submit")).toContainEqual(issue);

    changeField(code, record, custom.name, "自定义内容");
    expect(prepareCategorySaveData(code, [record])[0]).toMatchObject({
      [name]: other,
      [custom.name]: "自定义内容",
    });
    changeField(code, record, name, normal);
    expect(fieldVisible(code, custom, record, {})).toBe(false);
    expect(record[custom.name]).toBe("");
  });
});
