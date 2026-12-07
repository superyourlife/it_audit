/** @jest-environment node */

import { formFields } from "../src/projects/data-fill-management/views/edit-fill-content/model/fields";
import {
  changeField,
  fieldRequired,
  fieldVisible,
  type FormRecord,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";

const systemCategoriesField = formFields["1060000"].find(
  (field) => field.name === "systemCategories",
);

if (!systemCategoriesField) {
  throw new Error("systemCategories field is missing");
}

describe("important system trading settlement linkage", () => {
  test("hides system categories until trading settlement is yes", () => {
    const record: FormRecord = { tradingSettlement: "", systemCategories: [] };
    expect(fieldVisible("1060000", systemCategoriesField, record, {})).toBe(false);

    record.tradingSettlement = "否";
    expect(fieldVisible("1060000", systemCategoriesField, record, {})).toBe(false);

    record.tradingSettlement = "是";
    expect(fieldVisible("1060000", systemCategoriesField, record, {})).toBe(true);
    expect(fieldRequired("1060000", systemCategoriesField, record, {})).toBe(true);
  });

  test("clears selected categories when trading settlement changes away from yes", () => {
    const record: FormRecord = {
      tradingSettlement: "是",
      systemCategories: ["交易系统", "结算系统"],
      peakOrderRateMax: "1000",
    };

    changeField("1060000", record, "tradingSettlement", "否");
    expect(record.systemCategories).toEqual([]);
    expect(record.peakOrderRateMax).toBe("");

    changeField("1060000", record, "tradingSettlement", "是");
    expect(record.systemCategories).toEqual([]);
  });
});
