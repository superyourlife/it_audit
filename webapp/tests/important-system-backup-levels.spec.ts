/** @jest-environment node */

import {
  fieldsFor,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import { getFillInstruction } from "../src/projects/data-fill-management/views/edit-fill-content/model/formPresentation";

describe("重要信息系统的灾备应对能力分级", () => {
  const code = "1060000";

  it.each([
    ["faultResponseLevel", "1060316", "故障应对能力分级", "backupLevel"],
    ["disasterResponseLevel", "1060317", "灾难应对能力分级", "faultRpo"],
    ["majorDisasterResponseLevel", "1060318", "重大灾难应对能力分级", "disasterRpo"],
  ])("按字典与指定位置填写 %s", (name, indicatorCode, label, previous) => {
    const fields = fieldsFor(code);
    const index = fields.findIndex((field) => field.name === name);
    const field = fields[index];
    expect(field).toMatchObject({
      label,
      indicatorCode,
      dictionaryCode: "SYS_BACKUP_CAP_LEVEL",
      valueType: "string",
      required: true,
      maxLength: 500,
    });
    expect(fields[index - 1].name).toBe(previous);
    expect(getFillInstruction(code, name, field)).toBe(
      `选择系统符合的${label}，具体级别定义参考JR/T 0059-2024《证券期货业信息系统备份能力规范》。`,
    );

    const path = `data[0].${name}`;
    const blank = [{ name: "核心系统" }];
    expect(validateCategory(code, blank, {}, "save")).not.toContainEqual({
      path,
      message: `${label}不能为空`,
    });
    expect(validateCategory(code, blank, {}, "submit")).toContainEqual({
      path,
      message: `${label}不能为空`,
    });
    expect(validateCategory(code, [{ ...blank[0], [name]: "字".repeat(501) }])).toContainEqual({
      path,
      message: `${label}不能超过500字`,
    });
    expect(prepareCategorySaveData(code, [{ ...blank[0], [name]: "二级" }])[0]).toHaveProperty(
      name,
      "二级",
    );
  });
});
