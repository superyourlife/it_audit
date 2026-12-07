import { CommonDataEntryPropsSetter, CommonSubFieldsPropsSetter, dataEnteryOnNodeDelete, dataEnteryOnNodeInitBefore } from "@/projects/admin-workflow-new/form-designer/packages/form-lib/config";
import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "CpsInternalAudit",
  label: "内核内部审核",
  icon: Menu,
  groupCode: "claim",
  groupName: "债权",
  groupIndex: 1, // 分组顺序
  describe: "",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      ref: true,
    },
    advanced: {
      callbacks: {
        onNodeInitBefore: dataEnteryOnNodeInitBefore,
        onDelete: dataEnteryOnNodeDelete,
      },
    },
  },
  props: [
    ...CommonDataEntryPropsSetter,
    CommonSubFieldsPropsSetter,
  ],
  schema: {
    componentName: "KuiWfSectionContainer",
    props: {
      label: "内核信息",
      prop: "internalAuditInfoBlock",
      closable: true,
    },
    children: [
      {
        componentName: "CpsInternalAudit",
        props: {
          subFields: JSON.stringify([
            {
              "label": "内核形式",
              "prop": "internalAuditForm",
            },
            {
              "label": "申请描述",
              "prop": "applyDescription",
            },
            {
              "label": "内核主持人",
              "prop": "host",
            },
            {
              "label": "内核成员",
              "prop": "committeeMembers",
              "defaultValue": [],
            },
            {
              "label": "内核会议日期",
              "prop": "auditDate",
            },
            {
              "label": "内核会议结果",
              "prop": "auditResult",
            },
          ]),
          prop: "internalAuditInfo",
        },

      }
    ],

  },
} as unknown as ComponentMetadata;
