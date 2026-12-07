import { set } from "lodash-es";
import { Assets, Utils } from "@szkingdom.koca/lowcode-engine";
import "./setters";
import "./materials";
import "./components";
import pluginCenter from "./plugin-center";
import {
  copyNode,
  deleteNode,
  isFormItemChild,
  isRootFormNode,
  defaultPageMeta as _defaultPageMeta,
} from "./utils";

export const defaultPageMeta = _defaultPageMeta;

// 导出插件中心，供外部使用
export const formInstance = pluginCenter;

export const useInitFormDesigner = () => {
  const componentsMap = pluginCenter.getComponents();
  const materialMap = pluginCenter.getMaterials();
  const setterComponents = pluginCenter.getSetters();
  const FormComps = Object.keys(materialMap).filter((k) => !["KuiWfFormWrapper"].includes(k));

  function initFormDesigner(initFunc: () => any): any {
    if (!Assets.hasInit) {
      beforeInit();
      Assets.hasInit = true;
    }
    const result = initFunc();
    afterInit(result);
    return result;
  }

  const beforeInit = () => {
    // 注册物料
    Object.keys(materialMap).forEach((name) => {
      Assets.components[name] = materialMap[name];
    });
    // 拓展物料
    Object.keys(Assets.components).forEach((compName) => {
      const config = Assets.components[compName];
      // 全局调整
      // 所有组件重写操作辅助区域 actions 按钮
      set(config, "configure.component.disableBehaviors", [
        "move",
        "copy",
        "delete",
        "collapsible",
      ]);
      set(config, "configure.component.actions", getActions(compName));

      if (compName === "kui-b-page") {
        // 调整kui-b-page，只允许KuiWfFormWrapper组件
        set(config, "configure.component.nestingRule.childWhitelist", ["KuiWfFormWrapper"]);
      } else if (compName === "KuiWfFormWrapper") {
        // 调整KuiWfFormWrapper，初始化创建state.form变量
        set(
          config,
          "configure.advanced.callbacks.onNodeInitBefore",
          (schema, _parentNode, node) => {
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
      } else if (FormComps.includes(compName)) {
        // 调整所有表单组件，支持变量绑定
        (config.props || []).forEach((i) => (i.supportVariable = true));
      }
    });
  };

  const afterInit = ({ editor }) => {
    // 注册组件
    if (!editor.get("business").components) {
      editor.get("business").components = {};
    }
    editor.get("business").customDefaultSchema = _defaultPageMeta;
    Object.entries(componentsMap).forEach(([compName, comp]: [string, any]) => {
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
  };

  // utils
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
    ].filter(Boolean);
  }

  // 对所有组件进行重新分组
  const defaultGroups = [
    {
      groupName: "表单控件",
      groupCode: "sheetForm",
      groupIcon: "lc-icon-account-number",
      groupDescribe: "布局",
      groupList: [],
    },
  ];
  function adjustBasicComponentGroup(editor) {
    const map = Object.keys(Assets.components).reduce((m, compName) => {
      m[compName] = Assets.components[compName];
      if (m[compName].groupCode !== "sheetForm") {
        m[compName].groupCode = "others";
      }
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

    updateGroupInfo(
      [
        "KuiWfInput",
        "KuiWfNumber",
        "KuiWfSelect",
        "KuiWfTreeSelect",
        "KuiWfCascader",
        "KuiWfCheckbox",
        "KuiWfDate",
        "KuiWfTime",
        "KuiWfTimeSelect",
        "KuiWfSwitch",
        "KuiWfRadio",
      ],
      "sheetForm",
    );

    editor.get("assets").groups.default = getGroups();
  }
  const extendGroups: any[] = [];
  function getGroups() {
    const newExtendGroups = extendGroups.map((group) => {
      const oldGroup = defaultGroups.find((g) => g.groupCode === group.groupCode) ?? {};
      return {
        ...oldGroup,
        ...group,
      };
    });

    const filterDefaultGroups = defaultGroups.filter((group) => {
      return !extendGroups.some((g) => g.groupCode === group.groupCode);
    });
    return [...newExtendGroups, ...filterDefaultGroups];
  }

  return {
    initFormDesigner,
  };
};
