import { useI18n } from "@szkingdom.koca/template/hooks";
import { queryDataSubjectFieldList } from "../../../apis";
import { createDataColumnCustomMetadata } from "../../../sheet/utils";
import { dateFormatOptions } from "/@/projects/report-spreadsheet/constant/setting";

const { t } = useI18n();

export const tabPropertyHelper = {
  text: {
    init(cell, state) {
      state.model = {
        insertType: "text",
        text: cell.v,
        header: cell.custom?.header || false,
        uid: cell.custom?.header,
        formatter: cell.custom?.formatter || { preset: "" },
        tips: cell.custom?.tips,
      };
    },
    save() { },
    typeChange(val) {
      return {
        insertType: val,
        text: "",
      };
    },
  },
  formula: {
    init(cell, state) {
      state.model = {
        insertType: "formula",
        formulaString: cell.f?.slice("1"),
        formatter: cell.custom?.formatter || { preset: "" },
        tips: cell.custom?.tips,
      };
    },
  },
  image: {
    init(cell, state) {
      state.model = {
        insertType: "image",
        tips: cell.custom?.tips,
      };
    },
  },
  slashHeader: {
    typeChange(val) {
      return {
        insertType: val,
        orientation: "tl",
      };
    },
    init(cell, state) {
      const custom = cell.custom;
      state.model = {
        insertType: custom.t,
        text: custom.slashHeader?.text,
        orientation: custom.slashHeader?.orientation || "tl",
        lightFont: custom.slashHeader?.lightFont || "",
        boldFont: custom.slashHeader?.boldFont || "",
        tips: cell.custom?.tips,
      };
    },
    save() { },
  },
  dataColumn: {
    async init(cell, state) {
      const custom = cell.custom;
      const [subjectId, fieldId] = (custom?.v || "").split(".");
      state.model = {
        insertType: custom?.t || "",
        subjectId,
        fieldId,
        fieldName: custom.label,
        dataSetting: custom?.dataSetting?.type || "",
        groupType: custom?.dataSetting?.groupType || "",
        summaryType: custom?.dataSetting?.summaryType || "",
        formatter: custom?.formatter || { preset: "" },
        tips: cell.custom?.tips,
      };
      if (subjectId && state.fieldList?.[0]?.subjectId !== subjectId) {
        const { data } = await queryDataSubjectFieldList({ id: subjectId });
        state.fieldList = data;
      }
    },
    save(model) {
      const { subjectId, fieldId, dataSetting, groupType, summaryType, fieldName } = model;
      return createDataColumnCustomMetadata(subjectId, fieldId, fieldName, {
        dataSetting: {
          type: dataSetting,
          groupType,
          summaryType,
        },
      });
    },
  },
};

export const INSERT_TYPES_OPTIONS = [
  { label: t("attr.property.text"), value: "text", iconName: "text" },
  { label: t("attr.property.slashHeader"), value: "slashHeader", iconName: "slash-header" },
  { label: t("attr.property.formula"), value: "formula", iconName: "formula" },
  { label: t("attr.property.image"), value: "image", iconName: "add-image-single" },
  { label: t("attr.property.dataColumn"), value: "dataColumn", iconName: "data-column" },
];

export const DATA_SETTING_OPTIONS = [
  {
    label: t("attr.property.list"),
    value: "list",
  },
  {
    label: t("attr.property.group"),
    value: "group",
  },
  {
    label: t("attr.property.summary"),
    value: "summary",
  },
];

export const GROUP_TYPE_OPTIONS = [
  {
    label: t("attr.property.normal"),
    value: "normal",
  },
  // {
  //   label: "相邻连续",
  //   value: "adjacent-continuous",
  // },
];

export const SUMMARY_TYPE_OPTIONS = [
  {
    label: t("attr.property.sum"),
    value: "sum",
  },
  {
    label: t("attr.property.averagea"),
    value: "averagea",
  },
  {
    label: t("attr.property.max"),
    value: "max",
  },
  {
    label: t("attr.property.min"),
    value: "min",
  },
  {
    label: t("attr.property.count"),
    value: "count",
  },
];

export const PRESET_FORMATTER = [
  {
    label: t("attr.property.number"),
    options: [
      {
        label: "1234",
        preset: "no1",
        type: "number",
      },
      {
        label: "1234.00",
        preset: "no2",
        type: "number",
        precision: 2,
      },
      {
        label: "1,234",
        preset: "no3",
        type: "number",
        thousandth: true,
      },
      {
        label: "1,234.00",
        preset: "no4",
        type: "number",
        precision: 2,
        thousandth: true,
      },
      {
        label: "￥1,234.00",
        preset: "no5",
        type: "number",
        precision: 2,
        thousandth: true,
        prefix: "￥",
      },
    ],
  },
  {
    label: t("attr.property.date"),
    options: dateFormatOptions.map((f, index) => {
      return {
        label: f.label,
        preset: `date${index}`,
        pattern: f.value,
        type: "date",
      };
    }),
  },
];