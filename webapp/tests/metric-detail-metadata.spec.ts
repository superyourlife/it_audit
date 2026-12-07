/** @jest-environment node */

import {
  parseEnumOptions,
  serializeEnumOptions,
  toMetadataForm,
  toMetadataPayload,
  validateMetadataForm,
} from "../src/projects/audit/views/technology-risk-management/domain-management/metric-detail-metadata";

describe("metric detail metadata", () => {
  test("round-trips enum options between JSON and one-per-line text", () => {
    expect(parseEnumOptions('["每日","每周"]')).toEqual(["每日", "每周"]);
    expect(parseEnumOptions("每日,每周")).toEqual(["每日", "每周"]);
    expect(serializeEnumOptions("每日\n每周\n\n每日")).toBe('["每日","每周"]');
    expect(serializeEnumOptions("  ")).toBe("");
  });

  test("defaults to visible and keeps empty strings so the server clears fields", () => {
    const form = toMetadataForm();
    expect(form.detailVisible).toBe("1");
    expect(toMetadataPayload(form)).toEqual({
      calcDesc: "",
      complianceRequirement: "",
      complianceValue: "",
      displayUnit: "",
      resultType: "",
      enumOptions: "",
      detailVisible: "1",
    });
  });

  test("drops enum options unless the result type is enum", () => {
    const form = toMetadataForm({ resultType: "NUMBER", enumOptions: '["是"]', detailVisible: "0" });
    expect(toMetadataPayload(form).enumOptions).toBe("");
    expect(toMetadataPayload({ ...form, resultType: "ENUM" }).enumOptions).toBe('["是"]');
    expect(toMetadataPayload(form).detailVisible).toBe("0");
  });

  test("requires at least one enum option", () => {
    expect(validateMetadataForm({ ...toMetadataForm(), resultType: "ENUM" })).toBeTruthy();
    expect(validateMetadataForm({ ...toMetadataForm(), resultType: "NUMBER" })).toBeUndefined();
  });
});
