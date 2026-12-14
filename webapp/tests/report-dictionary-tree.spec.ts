/** @jest-environment node */
import {
  buildDictionaryTree,
  resolveDictionarySelection,
  updateDictionarySelection,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/dictionaryTree";
import {
  changeField,
  emptyRecord,
  fieldsFor,
  fieldRequired,
  fieldVisible,
  normalizeDictionaries,
  prepareCategorySaveData,
  validateCategory,
  type DictionaryItem,
  type FormRecord,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/formData";
import {
  formContextKey,
  type FormContext,
} from "../src/projects/data-fill-management/views/edit-fill-content/model/categories";
import { createReportOptions } from "../src/projects/data-fill-management/views/edit-fill-content/model/reportOptions";

const rooms: DictionaryItem[] = [
  { itemCode: "GB", itemName: "数据中心设计规范标准" },
  { itemCode: "TIER", itemName: "UptimeTier 认证标准" },
  { itemCode: "STAR", itemName: "运营商机房星级标准" },
  { itemCode: "A", itemName: "A级", parentItemCode: "GB" },
  { itemCode: "B", itemName: "B级", parentItemCode: "GB" },
  { itemCode: "I", itemName: "Tier I", parentItemCode: "TIER" },
  { itemCode: "S1", itemName: "一星级", parentItemCode: "STAR" },
];
const levelA = { itemName: "A级", parentItemName: "数据中心设计规范标准" };
const levelB = { itemName: "B级", parentItemName: "数据中心设计规范标准" };
const levelI = { itemName: "Tier I", parentItemName: "UptimeTier 认证标准" };
const businessTypes: DictionaryItem[] = [
  { itemCode: "FUND", itemName: "基金公司" },
  { itemCode: "ASSOC", itemName: "会管单位" },
  { itemCode: "EMPTY", itemName: "证券公司" },
  { itemCode: "FUND_BIZ", itemName: "业务管理", parentItemCode: "FUND" },
  { itemCode: "ASSOC_BIZ", itemName: "业务管理", parentItemCode: "ASSOC" },
  { itemCode: "CLEARING", itemName: "资金清算", parentItemCode: "FUND" },
];
const auditScope: DictionaryItem[] = [
  { itemCode: "ALL", itemName: "全面审计" },
  { itemCode: "SPECIAL", itemName: "专项审计" },
  { itemCode: "GOV", itemName: "信息技术治理", parentItemCode: "SPECIAL" },
  { itemCode: "OTHER", itemName: "其他", parentItemCode: "SPECIAL" },
];

describe("父子字典选项", () => {
  it("子项早于父项返回时仍按编码挂接，并保持各层接口顺序", () => {
    const tree = buildDictionaryTree(
      [rooms[4], rooms[0], rooms[3], rooms[1], rooms[5]],
      "room-levels",
    );
    expect(tree.options.map((option) => option.value)).toEqual(["code:GB", "code:TIER"]);
    expect(tree.options[0].disabled).toBe(true);
    expect(tree.options[0].children?.map((option) => option.label)).toEqual(["B级", "A级"]);
    expect(tree.choices.has("code:GB")).toBe(false);
    expect(tree.choices.get("code:A")?.storedValue).toEqual(levelA);
  });

  it("业务同名子项保留不同编码，无子项父类别不可选", () => {
    const tree = buildDictionaryTree(businessTypes, "children");
    expect([...tree.choices.keys()]).toEqual(["code:FUND_BIZ", "code:CLEARING", "code:ASSOC_BIZ"]);
    expect(tree.options.map((option) => option.label)).toEqual(["基金公司", "会管单位"]);
    expect(tree.choices.get("code:FUND_BIZ")?.text).toBe("基金公司 / 业务管理");
    expect(tree.choices.get("code:ASSOC_BIZ")?.text).toBe("会管单位 / 业务管理");
  });

  it("审计范围允许全面审计独立选择，专项审计仅作分组", () => {
    const tree = buildDictionaryTree(auditScope, "leaves");
    expect(tree.options[0]).toEqual({ value: "code:ALL", label: "全面审计", disabled: false });
    expect(tree.options[1].disabled).toBe(true);
    expect(tree.choices.has("code:SPECIAL")).toBe(false);
    expect(tree.choices.get("code:OTHER")?.text).toBe("专项审计 / 其他");
  });

  it("无编码的旧字典按唯一父名称挂接，节点值不按逗号拆分", () => {
    const tree = buildDictionaryTree(
      [{ itemName: "通用" }, { itemName: "邮件系统", parentItemName: "通用" }],
      "children",
    );
    const selection = resolveDictionarySelection(tree, "", "children");
    const key = [...tree.choices.keys()][0];
    expect(tree.options[0].children?.[0].label).toBe("邮件系统");
    expect(updateDictionarySelection(selection, key, "children").value).toBe("邮件系统");
  });

  it("父项未返回时根据父编码及名称恢复分组，重复返回的编码不重复列出", () => {
    const item = { itemCode: "A", itemName: "A级", parentItemCode: "GB", parentItemName: "国标" };
    const tree = buildDictionaryTree([item, item], "room-levels");
    expect(tree.options[0].label).toBe("国标");
    expect(tree.options[0].children).toHaveLength(1);
    expect(tree.choices.size).toBe(1);
  });
});

describe("历史回显和保存格式", () => {
  it("唯一名称显示完整路径；同名历史值只保留原文", () => {
    const tree = buildDictionaryTree(businessTypes, "children");
    expect(resolveDictionarySelection(tree, "资金清算", "children").text).toBe(
      "基金公司 / 资金清算",
    );
    const legacy = resolveDictionarySelection(tree, "业务管理", "children");
    expect(legacy.text).toBe("业务管理");
    expect(legacy.values[0]).toMatch(/^legacy:/);
    expect(updateDictionarySelection(legacy, legacy.values[0], "children").value).toBe("业务管理");
  });

  it("用户明确选择同名子项后保留其路径，仍只保存一个子项名称", () => {
    const tree = buildDictionaryTree(businessTypes, "children");
    const current = resolveDictionarySelection(tree, "业务管理", "children");
    const next = updateDictionarySelection(current, "code:ASSOC_BIZ", "children");
    expect(next.value).toBe("业务管理");
    expect(resolveDictionarySelection(tree, next.value, "children", next.values).text).toBe(
      "会管单位 / 业务管理",
    );
    expect(updateDictionarySelection(current, "code:FUND", "children").value).toBe("");
    expect(updateDictionarySelection(current, null, "children").value).toBe("");
  });

  it("审计范围保留失效值，新增、移除及清空均保存逗号分隔名称", () => {
    const tree = buildDictionaryTree(auditScope, "leaves");
    const current = resolveDictionarySelection(tree, "历史范围,其他", "leaves");
    expect(current.text).toBe("历史范围、专项审计 / 其他");
    expect(
      updateDictionarySelection(current, [...current.values, "code:ALL"], "leaves").value,
    ).toBe("历史范围,其他,全面审计");
    expect(updateDictionarySelection(current, ["code:OTHER"], "leaves").value).toBe("其他");
    expect(updateDictionarySelection(current, [], "leaves").value).toBe("");
  });

  it("机房新等级只替换同一标准，保存父子名称对象且不修改原记录", () => {
    const tree = buildDictionaryTree(rooms, "room-levels");
    const raw = [levelA, levelI];
    const current = resolveDictionarySelection(tree, raw, "room-levels");
    const next = updateDictionarySelection(current, ["code:A", "code:I", "code:B"], "room-levels");
    expect(next.value).toEqual([levelI, levelB]);
    expect(next.values).toEqual(["code:I", "code:B"]);
    expect(raw).toEqual([levelA, levelI]);
    expect(updateDictionarySelection(current, ["code:I"], "room-levels").value).toEqual([levelI]);
    expect(updateDictionarySelection(current, [], "room-levels").value).toEqual([]);
  });

  it("加载时完整保留冲突、重复和失效等级，用户新增同标准等级时才替换", () => {
    const tree = buildDictionaryTree(rooms, "room-levels");
    const old = { itemName: "旧等级", parentItemName: "旧标准" };
    const current = resolveDictionarySelection(tree, [levelA, levelA, levelB, old], "room-levels");
    expect(new Set(current.values).size).toBe(4);
    expect(current.text).toBe(
      "数据中心设计规范标准 / A级、数据中心设计规范标准 / A级、数据中心设计规范标准 / B级、旧标准 / 旧等级",
    );
    expect(updateDictionarySelection(current, current.values, "room-levels").value).toEqual([
      levelA,
      levelA,
      levelB,
      old,
    ]);
    const conflicting = resolveDictionarySelection(tree, [levelA, levelB, old], "room-levels");
    expect(
      updateDictionarySelection(conflicting, [...conflicting.values, "code:I"], "room-levels")
        .value,
    ).toEqual([levelA, levelB, old, levelI]);
  });

  it("三个字段继续使用原 DTO，不把节点编码或路径写入保存数据", () => {
    const room = { ...emptyRecord(fieldsFor("1120100")), roomLevels: [levelA, levelI] };
    expect(prepareCategorySaveData("1120100", [room])[0].roomLevels).toEqual([levelA, levelI]);
    const system = { ...emptyRecord(fieldsFor("1060000")), businessType: "资金清算" };
    expect(prepareCategorySaveData("1060000", [system])[0].businessType).toBe("资金清算");
    const audit = {
      ...emptyRecord(fieldsFor("2010500")),
      type: "内部审计",
      scope: "全面审计,其他",
    };
    expect(prepareCategorySaveData("2010500", [audit])[0].scope).toBe("全面审计,其他");
  });
});

describe("机房等级校验", () => {
  const room = (levels: FormRecord[]): FormRecord => ({
    ...emptyRecord(fieldsFor("1120100")),
    roomName: "测试机房",
    roomLevels: levels,
    operateMode: "自建",
    address: "北京市海淀区测试路1号",
    cabinetCount: "1",
  });

  test.each(["save", "submit"] as const)(
    "%s 阶段均阻止同标准多个等级，并定位到对应机房",
    (phase) => {
      const data = [room([levelA]), room([levelA, levelB])];
      const issues = validateCategory("1120100", data, {}, phase);
      expect(issues).toEqual([
        {
          path: "data[1].roomLevels",
          message: "同一等级标准只能选择一个等级：数据中心设计规范标准",
        },
      ]);
      expect(data[1].roomLevels).toEqual([levelA, levelB]);
    },
  );

  it("允许跨标准多选和不同机房使用同一标准", () => {
    expect(
      validateCategory("1120100", [room([levelA, levelI]), room([levelA])], {}, "submit"),
    ).toEqual([]);
  });

  it("历史值只有标准名称而没有父子关系时阻止保存", () => {
    expect(
      validateCategory("1120100", [
        room([{ itemName: "数据中心设计规范标准", parentItemName: "" }]),
      ]),
    ).toEqual([
      {
        path: "data[0].roomLevels",
        message: "请选择具体机房等级及其所属标准",
      },
    ]);
  });
});

describe("审计范围联动", () => {
  it("其他触发自定义值必填，取消后清空，未开展隐藏并清理范围与时间", () => {
    const record = emptyRecord(fieldsFor("2010500"));
    const custom = fieldsFor("2010500").find((field) => field.name === "scopeValue")!;
    const scope = fieldsFor("2010500").find((field) => field.name === "scope")!;
    record.type = "内部审计";
    changeField("2010500", record, "scope", "信息技术治理,其他");
    expect(fieldVisible("2010500", custom, record, {})).toBe(true);
    expect(fieldRequired("2010500", custom, record, {})).toBe(true);
    record.scopeValue = "自定义内容";
    changeField("2010500", record, "scope", "信息技术治理");
    expect(record.scopeValue).toBe("");
    expect(fieldVisible("2010500", custom, record, {})).toBe(false);
    changeField("2010500", record, "type", "未开展");
    expect(record.scope).toBe("");
    expect(record.period).toBe("");
    expect(fieldVisible("2010500", scope, record, {})).toBe(false);
    const prepared = prepareCategorySaveData("2010500", [
      { ...record, scope: "其他", scopeValue: "旧值", period: "2026-01—2026-02" },
    ]);
    expect(prepared[0]).toEqual({ type: "未开展", scope: "", scopeValue: "", period: "" });
  });
});

describe("字典加载失败与重试", () => {
  it("直接进入详情时只加载字典，切回编辑后再加载关联候选", async () => {
    const context: FormContext = {
      categoryCode: "1060000",
      queryType: "save",
      orgCode: "ORG",
      noticeId: null,
      version: "",
      reportYear: "2026",
    };
    const association = jest.fn(async () => []);
    const options = createReportOptions(
      {
        dictionary: async () => ({ body: { SYS_BUSINESS_TYPE: businessTypes } }),
        organizations: async () => [],
        association,
      },
      () => formContextKey(context),
    );
    await options.update(context, true, false);
    expect(options.optionsError.value).toBe("");
    expect(options.dictionaries.value.SYS_BUSINESS_TYPE).toHaveLength(businessTypes.length);
    expect(association).not.toHaveBeenCalled();
    await options.update(context, true);
    expect(association).toHaveBeenCalled();
    expect(association).toHaveBeenCalledWith(
      expect.objectContaining({ categoryCode: "1060000", queryType: "CERNO" }),
    );
    expect(options.dictionaries.value["association:CERNO"]).toEqual([]);
    expect(options.associationWarning.value).toBe("");
    options.dispose();
  });

  test.each([
    ["1120100", "COMPUTER_ROOM_LEVEL", rooms],
    ["1060000", "SYS_BUSINESS_TYPE", businessTypes],
    ["2010500", "IT_AUDIT_SCOPE", auditScope],
  ] as const)(
    "%s 字典缺失时显示错误，补齐后重试恢复",
    async (categoryCode, dictionaryCode, items) => {
      const context: FormContext = {
        categoryCode,
        queryType: "save",
        orgCode: "ORG",
        noticeId: null,
        version: "",
        reportYear: "2026",
      };
      const dictionary = jest.fn().mockResolvedValue({ body: {} });
      const options = createReportOptions(
        { dictionary, organizations: async () => [], association: async () => [] },
        () => formContextKey(context),
      );
      await options.update(context, true);
      expect(options.optionsError.value).toContain("字典暂无可用选项");
      dictionary.mockResolvedValue({ body: { [dictionaryCode]: items } });
      await options.retryDictionary();
      expect(options.optionsError.value).toBe("");
      expect(options.dictionaries.value[dictionaryCode]).toHaveLength(items.length);
      options.dispose();
    },
  );

  it("字典响应按中文名分组时仍可按 dictCode 找到层级数据", () => {
    const normalized = normalizeDictionaries({
      机房等级: rooms.map((item) => ({ ...item, dictCode: "COMPUTER_ROOM_LEVEL" })),
    });
    expect(buildDictionaryTree(normalized.COMPUTER_ROOM_LEVEL, "room-levels").choices.size).toBe(4);
  });
});
