import { getCurrentInstance } from "vue";
import { Assets, init, Node, Utils, formRulesSetterConfig } from "@szkingdom.koca/lowcode-engine";
import dayjs from "dayjs";
import { set } from "lodash-es";
import componentsMap from "../../form-lib/components";
import setterComponents from "./setters";
import {
  extendMaterialMap,
  extendComponentsMap,
  extendMobileComponentsMap,
} from "/@/projects/admin-workflow-new/form-extends";
import {
  layoutComSet,
  enterComSet,
  COMP_NAME_FORM_WRAPPER,
  WF_FORM_WRAPPER,
  COMP_NAME_FORM,
  COMP_NAME_FORM_ITEM,
  COMP_NAME_PAGE,
  FORM_COMPONENTS,
  displayComSet,
  WORKFLOW_DATA_TYPE,
  WORKFLOW_LABEL_PROP,
  WORKFLOW_PROP,
  commonCompSet,
  WfDataEntryComSet,
  WfProcessDataFieldComSet,
  WfProComponents,
  deprecatedCompSet,
  COMP_NAME_SECTION,
} from "./config";
import materialMap from "./material";
import {
  copyNode,
  deleteNode,
  isFormItemChild,
  isRootFormNode,
  onFormNodeInitEnd,
  onNodeDelete,
  onNodeInitBefore,
} from "../../form-lib/utils";
import { saveSection } from "../components/save-section";
export * from "../../form-lib/utils";
export * from "./transfer";
export const components = componentsMap;
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import apiList from "../../../url.config";

export const useInitFormDesigner = () => {
  const { $http } = getCurrentInstance()?.proxy!;

  let hasInit = false;

  const { query } = useRoute();

  function initFormDesigner(initFunc: () => ReturnType<typeof init>): ReturnType<typeof init> {
    if (!hasInit) {
      beforeInit();
      hasInit = true;
    }
    const result = initFunc();
    afterInit(result);
    return result;
  }

  function beforeInit() {
    // 重载actionUtils: 快捷键场景
    Utils.actionUtils.delete = deleteNode;
    Utils.actionUtils.paste = copyNode;
    const formItemCompSet = new Set(FORM_COMPONENTS);
    // 注册物料
    Object.keys(materialMap).forEach((name) => {
      Assets.components[name] = materialMap[name];
    });
    Object.keys(extendMaterialMap).forEach((name) => {
      Assets.components[name] = extendMaterialMap[name];
    });

    // 拓展物料
    Object.keys(Assets.components).forEach((compName) => {
      const config = Assets.components[compName];
      // 全局调整
      // 1. 所有组件添加 workflow 相关的属性设置器
      // 2. 所有组件重写操作辅助区域 actions 按钮
      if (WfDataEntryComSet.has(compName)) {
        set(config, "props", [
          //     ...getExtendProp(compName),
          ...getValidateProp(),
          ...(config.props || []),
        ]);
      }
      set(config, "props", [...getExtendProp(compName), ...(config.props || [])]);
      set(config, "configure.component.disableBehaviors", [
        "move",
        "copy",
        "delete",
        "collapsible",
      ]);
      set(config, "configure.component.actions", getActions(compName));

      // 调整 表单元素 组件
      // 1.调整onNodeInitBefore函数：包装 FormItem 组件、绑定model/v-model属性、维护state数据结构
      // 2.增加onDelete函数：维护state数据结构
      if (formItemCompSet.has(compName) || compName === COMP_NAME_FORM_ITEM) {
        if (formItemCompSet.has(compName)) {
          set(config, "configure.advanced.callbacks.onNodeInitBefore", onNodeInitBefore);
        }
        set(config, "configure.advanced.callbacks.onDelete", onNodeDelete);
      }
      if (compName === COMP_NAME_PAGE) {
        // 调整 Page 组件
        // 1.初始化时就创建一个FormWrapper组件
        // 2.禁止元素拖动到Page组件下
        // set(config, "schema.children", [Assets.components[FORM_WRAPPER]!.schema]);
        set(config, "schema.children", [Assets.components[WF_FORM_WRAPPER]!.schema]);
        set(config, "configure.component.nestingRule.customNestFunc", () => false);
      } else if (COMP_NAME_FORM_WRAPPER.includes(compName)) {
        // 调整 Form 组件
        // 1. 调整默认列数为 1
        // 2. 调整模版高度为 100%
        // 3. 调整onNodeInitEnd函数：仅为最外层的表单创建state，其余表单创建一个ref（嵌套表单需要ref校验）
        // 4. 调整自定义投放函数：禁止将formItem内部元素单独拖出
        if (compName === "KuiWfFormWrapper") {
          set(
            config,
            "configure.advanced.callbacks.onNodeInitBefore",
            (schema, parentNode, node) => {
              setTimeout(() => {
                if (!node.children.length) {
                  const name = node.document.setState("form", {}, true);
                  node.mergeProps({
                    model: Utils.createModelPageStateRelatObj(name),
                  });
                }
              });
              return schema;
            },
          );
        } else {
          set(config, "schema.props.col-num", 1);
          set(config, "schema.props.style", { height: "100%" });
          set(config, "configure.advanced.callbacks.onNodeInitEnd", onFormNodeInitEnd);
        }
        set(config, "configure.component.nestingRule.customNestFunc", (p, obj) => {
          // 设置表单组件内部的嵌套规则：
          // 1. 允许放FormGroup
          // 2. 允许放FormItem
          // return obj.parent?.componentName !== COMP_NAME_FORM_ITEM;
          return true;
        });
      } else if (compName === COMP_NAME_FORM_ITEM) {
        // 调整 FormItem 组件
        // 1.FormItem组件只能拥有一个子元素（单选框/多选框例外）
        // 2.FormItem允许拖拽范围调整
        set(config, "configure.component.nestingRule.customNestFunc", (p, obj) => {
          // 支持拖入多个单选框/多选框
          if (
            (obj.componentName === "KuiRadio" || obj.componentName === "KuiCheckbox") &&
            p.children?.children?.every((node) => node?.componentName === obj.componentName)
          ) {
            return true;
          }
          return !p.children?.children?.length;
        });
        set(config, "configure.component.nestingRule.parentWhitelist", [
          "KuiForm",
          "KuiField",
          "FormGroup",
          "KuiWfFormGroup",
        ]);
        // // 2.FormItem 的 prop 禁止修改
        // const propSetter = (config.props || []).find((i) => i.prop === "prop");
        // if (propSetter) {
        //   set(propSetter, "setter.props.disabledBuilder", () => true);
        // }
      } else if (compName === "KuiDate") {
        // 业务组件功能：添加当前时间属性设置器
        set(config, "props", [
          {
            label: "当前时间",
            prop: "currentTime",
            setter: "Switch",
            onChange: (val, props, node) => {
              const stateValue = val ? dayjs().format(props.format) : "";
              node.document.setState(
                node.extras["v-model"].value.replace("$page.state.", ""),
                stateValue,
                true,
              );
            },
          },
          ...(config.props as any[]),
        ]);
      }
    });
  }

  function afterInit({ editor, skeleton }) {
    if (!editor.get("business").components) {
      editor.get("business").components = {};
    }
    Object.entries(componentsMap).forEach(([compName, comp]: [string, any]) => {
      editor.get("business").components[compName] = comp;
    });
    Object.entries(extendComponentsMap).forEach(([compName, comp]: [string, any]) => {
      editor.get("business").components[compName] = comp;
    });
    Object.entries(extendMobileComponentsMap).forEach(([compName, comp]: [string, any]) => {
      editor.get("business").components[compName] = comp;
    });
    adjustBasicComponentGroup(editor);
    // 注册Setters
    const setters = editor.get("setters");
    const settersSet = new Set(setters.components.map((s) => s.name));
    Object.keys(setterComponents).forEach((setterCompName) => {
      if (!settersSet.has(setterCompName)) {
        setters.components.push(setterComponents[setterCompName]);
      }
    });
  }

  // utils
  function getExtendProp(compName: string) {
    return [
      {
        prop: WORKFLOW_PROP,
        label: "可授权",
        tip: "勾选后可在流程引擎中设置该节点的权限",
        defaultValue: false,
        setter: {
          element: "Radio",
          defaultValue: false,
          props: {
            isButton: false,
            options: [
              { label: "是", value: true },
              { label: "否", value: false },
            ],
          },
        },
      },
      {
        prop: WORKFLOW_LABEL_PROP,
        label: "授权描述",
        tip: "作为在流程引擎中该节点的展示文本",
        setter: "Input",
      },
      {
        prop: WORKFLOW_DATA_TYPE,
        label: "数据类型",
        tip: "显示选择表单项的数据类型，便于在工作流中使用",
        defaultValue: "string",
        setter: {
          element: "Select",
          props: {
            options: [
              { label: "字符串", value: "string" },
              { label: "数值", value: "number" },
            ],
          },
        },
      },
      // {
      //   label: "",
      //   setter: "Divider",
      // },
    ].filter(Boolean);
  }

  function getValidateProp() {
    return [
      {
        label: "验证规则",
        prop: "rules",
        tip: '表单验证规则。[{ valid: "numEn[1,8]" }]，{ valid: "ch[1,8]" }。详见：[校验规则](#已有校验规则)',
        setter: formRulesSetterConfig,
        supportVariable: true,
      },
    ];
  }

  function getActions(compName) {
    return [
      {
        important: true,
        content: {
          title: "复制",
          icon: "lc-icon-copy",
          action: (node) => {
            copyNode(node);
          },
        },
        name: "newCopy",
        condition: (node) => {
          return !isRootFormNode(node) && !isFormItemChild(node);
        },
      },
      {
        important: true,
        content: {
          title: "删除",
          icon: "lc-icon-delete",
          action: (node) => {
            deleteNode(node);
          },
        },
        name: "newDelete",
        condition: (node) => {
          return !isRootFormNode(node);
        },
      },
      compName !== COMP_NAME_FORM && {
        important: true,
        content: {
          title: "折叠",
          icon: "lc-icon-hide",
          action: (node: Node) => {
            node.document.designCollapse(node.id);
          },
        },
        name: "newCollapsible",
        condition: (node) => {
          return !!node.componentMeta?.configure?.component?.collapsible;
        },
      },
      query.from !== "component" &&
      compName == COMP_NAME_SECTION && {
        important: true,
        content: {
          title: "存为区块",
          icon: "lc-icon-preserve",
          action: (node) => {
            saveSection().then((data) => {
              handleConfirmSaveSection(node, data);
            });
          },
        },
        name: "newSaveBlock",
      },
    ].filter(Boolean);
  }

  // 对所有组件进行重新分组
  const defaultGroups = [
    {
      groupName: "布局",
      groupCode: "wfLayout",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "布局",
      groupList: [],
    },
    {
      groupName: "工作流数据录入",
      groupCode: "wfDataEntry",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "工作流数据录入",
      groupList: [],
    },
    {
      groupName: "工作流系统数据",
      groupCode: "wfProcessDataField",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "工作流系统数据",
      groupList: [],
    },
    {
      groupName: "高级控件",
      groupCode: "wfProComponents",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "高级控件",
      groupList: [],
    },
    {
      groupName: "数据录入",
      groupCode: "wfEnter",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "常用表单组件",
      groupList: [],
    },
    {
      groupName: "数据展示",
      groupCode: "wfDisplay",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "数据展示",
      groupList: [],
    },
    {
      groupName: "通用组件",
      groupCode: "wfCommon",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "通用组件组件",
      groupList: [],
    },
    {
      groupName: "过期控件",
      groupCode: "wfDeprecated",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "过期的控件, 为了兼容旧表单",
      groupList: [],
    },
  ];
  function adjustBasicComponentGroup(editor) {
    const map = Object.keys(Assets.components).reduce((m, compName) => {
      if (extendComponentsMap[compName]) {
        return m;
      }
      m[compName] = Assets.components[compName];
      m[compName].groupCode = "others";
      return m;
    }, {});

    const updateGroupInfo = (compList: string[], groupCode: string) => {
      compList.forEach((compName, index) => {
        if (map[compName]) {
          map[compName].groupCode = groupCode;
          map[compName].priority = index;
        }
      });
    };

    updateGroupInfo([...layoutComSet], "wfLayout");
    updateGroupInfo([...enterComSet], "wfEnter");
    updateGroupInfo([...displayComSet], "wfDisplay");
    updateGroupInfo([...commonCompSet], "wfCommon");
    updateGroupInfo([...WfDataEntryComSet], "wfDataEntry");
    updateGroupInfo([...WfProcessDataFieldComSet], "wfProcessDataField");
    updateGroupInfo([...WfProComponents], "wfProComponents");
    updateGroupInfo([...deprecatedCompSet], "wfDeprecated");

    editor.get("assets").groups.default = defaultGroups;
    editor.get("assets").groups.biz = getBizGroups();
  }

  // 抽取扩展组件分组
  function getBizGroups() {
    const groupMap = {};
    for (const key in extendMaterialMap) {
      const item = extendMaterialMap[key];
      const { groupCode, groupName, groupIndex } = item;
      if (!groupMap[groupCode]) {
        groupMap[groupCode] = {
          groupCode,
          groupName,
          groupIndex,
          groupIcon: "lc-icon-account-number",
          groupDescribe: groupName,
          groupList: [],
        };
      };

    }
    return Object.values(groupMap).sort((a, b) => a.groupIndex - b.groupIndex);
  }

  async function handleConfirmSaveSection(node: Node, data) {
    if (!node || !node.parent) return;
    const param = {
      ...data,
      sectionMeta: JSON.stringify(node.schema),
    };
    await $http?.post(apiList.saveSection, param);
    ElMessage.success("保存区块成功");
  }

  return {
    initFormDesigner,
  };
};
