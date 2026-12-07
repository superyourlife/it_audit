/** @jest-environment node */

import {
  changeField,
  dataInteractionError,
  fieldRequired,
  fieldVisible,
  fieldsFor,
  validateCategory,
  type FormRecord,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";

const code = "1100000";
const field = fieldsFor(code)
  .find(({ name }) => name === "interactionDetails")!
  .children!.find(({ name }) => name === "otherDataProcessor")!;
const detail = (interaction: string, otherDataProcessor = ""): FormRecord => ({
  interaction,
  otherDataProcessor,
});

describe("重要及核心数据交互明细", () => {
  it("仅在有交互时显示必填的处理者，并在切换时清空", () => {
    const row = detail("委托处理", "机构甲");
    expect(fieldVisible(code, field, row, {})).toBe(true);
    expect(fieldRequired(code, field, row, {})).toBe(true);
    changeField(code, row, "interaction", "委托处理");
    expect(row.otherDataProcessor).toBe("机构甲");
    changeField(code, row, "interaction", "共同处理");
    expect(row.otherDataProcessor).toBe("");
    changeField(code, row, "interaction", "无交互");
    expect(fieldVisible(code, field, row, {})).toBe(false);
    expect(fieldRequired(code, field, row, {})).toBe(false);
  });

  it("按单条数据去重，并校验无交互互斥", () => {
    expect(dataInteractionError("无交互", ["", "委托处理"])).toContain("不能");
    expect(dataInteractionError("委托处理", ["无交互"])).toContain("不能");
    expect(dataInteractionError("委托处理", ["共同处理"])).toBe("");
    const data = [{ interactionDetails: [detail("委托处理"), detail("委托处理")] }];
    expect(validateCategory(code, data, {}, "submit")).toContainEqual({
      path: "data[0].interactionDetails[1].interaction",
      message: "每种交互情况只能填写一次",
    });
    const separate = { interactionDetails: [detail("委托处理", "甲")] };
    expect(
      validateCategory(code, [separate, separate], {}, "submit").filter(({ path }) =>
        path.includes(".interactionDetails"),
      ),
    ).toEqual([]);
  });

  it("当前保存页面使用的完整性校验要求填写处理者", () => {
    const data = [{ interactionDetails: [detail("共同处理")] }];
    expect(validateCategory(code, data, {}, "submit")).toContainEqual({
      path: "data[0].interactionDetails[0].otherDataProcessor",
      message: "其他数据处理者不能为空",
    });
    expect(
      validateCategory(code, [{ interactionDetails: [detail("无交互")] }], {}, "submit").filter(
        ({ path }) => path.includes(".interactionDetails"),
      ),
    ).toEqual([]);
  });
});
