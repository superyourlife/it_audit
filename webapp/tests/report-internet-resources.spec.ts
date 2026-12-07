/** @jest-environment node */

import { resolveCategory } from "../src/projects/data-fill-management/views/edit-fill-content/model/categories";
import {
  fieldsFor,
  prepareCategorySaveData,
  validateCategory,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import { getFillInstruction } from "../src/projects/data-fill-management/views/edit-fill-content/model/formPresentation";

describe("互联网资源信息", () => {
  const code = "1120300";

  it("将出口地址与主域名分别保存为列表", () => {
    expect(resolveCategory(code).dataKind).toBe("object");
    expect(
      prepareCategorySaveData(code, {
        exitAddresses: [{ addressSegment: "192.0.2.0/28" }],
        mainDomain: ["example.com", "example.net"],
      }),
    ).toEqual({
      exitAddresses: [{ addressSegment: "192.0.2.0/28", addressRemark: "" }],
      mainDomain: ["example.com", "example.net"],
    });
  });

  it("允许不填地址备注并校验 500 字限制", () => {
    const data = {
      exitAddresses: [{ addressSegment: "192.0.2.0/28", addressRemark: "" }],
      mainDomain: [],
    };
    expect(validateCategory(code, data, {}, "submit")).toEqual([]);
    data.exitAddresses[0].addressRemark = "字".repeat(500);
    expect(validateCategory(code, data)).toEqual([]);
    data.exitAddresses[0].addressRemark += "字";
    expect(validateCategory(code, data)).toEqual([
      { path: "data.exitAddresses[0].addressRemark", message: "地址备注不能超过500字" },
    ]);
  });

  it("为明细中的地址备注显示填报说明", () => {
    const addressRemark = fieldsFor(code)[0].children?.find(
      (field) => field.name === "addressRemark",
    );
    expect(addressRemark).toBeDefined();
    expect(getFillInstruction(code, "exitAddresses.addressRemark", addressRemark!)).toBe(
      "如有互联网出口地址备注信息，请填写",
    );
  });
});
