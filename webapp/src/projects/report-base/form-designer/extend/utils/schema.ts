import { isJSExpression, Node, Utils } from "@szkingdom.koca/lowcode-engine";
import { merge } from "lodash-es";

import {
  COMP_NAME_FORM,
  COMP_NAME_FORM_ITEM,
  COMP_NAME_PAGE,
  COMP_NAME_SUB_FORM,
  WORKFLOW_DATA_TYPE,
  WORKFLOW_LABEL_PROP,
  WORKFLOW_PROP,
  WfDataEntryComSet,
  WF_FORM_WRAPPER,
} from "../config";

import {
  getValByStr,
  onFromNodeAddPreProcessor,
  parseState,
  processNTree,
  strToObj,
} from "./utils";

interface IWorkflowNode {
  id: string;
  compName: string;
  configEnable: {
    display: boolean;
    editable: boolean;
    required: boolean;
  };
  children: IWorkflowNode[];
}

export function collectPermissionTree(schema: any) {
  const result: IWorkflowNode[] = [];
  const dfs = (item, parent) => {
    let passNode: any = null;
    // 控件的props.WORKFLOW_PROP（_p） 属性为true，表示开启可授权
    if (item.props?.[WORKFLOW_PROP]) {
      passNode = {
        id: item.id,
        prop: item.props.prop,
        compName: item.props[WORKFLOW_LABEL_PROP] || item.props.label || item.id,
        configEnable: {
          // 所有节点都能控制显示/隐藏
          display: true,
          // 节点是否可编辑：所有有disabled属性的组件
          // editable: canEditableCompSet.has(item.componentName),
          editable: true,
          // 是否必填：所有有required属性的组件
          // required: canSetRequiredCompSet.has(item.componentName),
          required: false,
        },
        children: [],
      };
      if (item.componentName === "KuiTableEdit") {
        // tableEdit组件的items需要单独处理，设置权限
        item.props.items.map((it) => {
          passNode.children.push({
            id: `${item.id}_${it.prop}`,
            pid: item.id,
            prop: it.prop,
            compName: `${item.props[WORKFLOW_LABEL_PROP] || item.id}_${it.label || it.prop}`,
            configEnable: {
              display: it.itemVisible !== false,
              editable: !item.props.disabled && !it.props.readonly,
              required: !!it.required,
            },
            children: [],
          });
        });
      }
      parent.children.push(passNode);
    } else {
      passNode = parent;
    }
    if (Array.isArray(item.children)) {
      item.children.forEach((child) => dfs(child, passNode));
    }
  };
  dfs(schema, { children: result });
  return result;
}

// 设计器：保存时收集所有表单项
interface IWorkflowFormItem {
  id: string;
  itemName: string;
  itemDataType: string;
  children?: IWorkflowFormItem[];
}

export async function collectFormItems(schema: any): IWorkflowFormItem[] {
  const result: IWorkflowFormItem[] = [];
  let dataEntryCompSet = new Set([]);
  const dfs = (node, parent, parentCompName) => {
    if (node.componentName === COMP_NAME_FORM) {
      if (parentCompName === COMP_NAME_FORM_ITEM) {
        parent.itemDataType = "map";
      }
    } else if (
      node.componentName === COMP_NAME_FORM_ITEM ||
      WfDataEntryComSet.has(node.componentName) ||
      dataEntryCompSet?.has(node.componentName)
    ) {
      const formItem = {
        id: node.props.prop,
        itemName: node.props.label,
        itemDataType: node.props[WORKFLOW_DATA_TYPE] || "string",
        children: [],
      };
      parent.children.push(formItem);
      parent = formItem;
    }
    if (Array.isArray(node.children)) {
      node.children.forEach((child) => dfs(child, parent, node.componentName));
    }
  };
  dfs(schema, { children: result }, "");
  return result;
}

// 渲染器：调整schema，进行节点的过滤、editable、required属性配置
export interface IWorkflowNodeSetting {
  id: string;
  pid?: string;
  display?: boolean; // 是否可见，不可见节点及其子节点均会被移除
  editable?: boolean; // 是否可编辑，editable为false，将节点的disabled属性设置为true，如果该节点是FormItem，派发到子节点
  required?: boolean; // 是否必填，将节点的required属性设置为对应值
}

export function adjustSchema(schema: any, authorizedNodeIdList: IWorkflowNodeSetting[]) {
  const tableEditAuthMap = new Map();
  const nodeMap = (authorizedNodeIdList || []).reduce((o, item) => {
    // 如果权限的item是kuiTableEdit的子项，需要单独的设置
    if (item.hasOwnProperty("pid")) {
      const { id, pid } = item;
      if (!tableEditAuthMap.has(pid)) {
        tableEditAuthMap.set(pid, {});
      }
      tableEditAuthMap.get(pid)[id] = item.configEnable;
      return o;
    }
    o[item.id] = Object.assign({}, item, item.configEnable);
    return o;
  }, {});

  return processNTree(schema, (node) => {
    // 没在nodeMap中的节点不处理
    if (!(node.id in nodeMap)) {
      return node;
    }
    // 被移除的节点
    if (nodeMap[node.id].display === false) {
      return false;
    }
    // 不可编辑节点
    if (nodeMap[node.id].editable === false) {
      if (node.componentName === COMP_NAME_FORM_ITEM) {
        if (node.children?.length) {
          node.children[0].props.disabled = true;
        }
      } else {
        node.props.disabled = true;
      }
    }
    // 必填节点
    if (nodeMap[node.id].required === true) {
      node.props.required = true;
    }
    // tableEdit的子项权限设置
    const tableEditNodeItemsAuth = tableEditAuthMap.get(node.id);
    if (tableEditNodeItemsAuth) {
      node.props?.items?.forEach((item) => {
        const itemKey = `${node.id}_${item.prop}`;
        item.props.readonly = !tableEditNodeItemsAuth[itemKey]?.editable;
        item.props.disabled = !tableEditNodeItemsAuth[itemKey]?.editable;
        item.itemVisible = tableEditNodeItemsAuth[itemKey]?.display;
        item.required = tableEditNodeItemsAuth[itemKey]?.required;
      });
    }
    return node;
  });
}

const FORM_NODES = [COMP_NAME_FORM, WF_FORM_WRAPPER, "KuiWfDialog"];
function isFormNode(node: Node): boolean {
  return FORM_NODES.includes(node.componentName);
}

// 找到最近的Form节点
export function getClosestFormNode(node: Node | null): Node | null {
  let current: Node | null = node;
  while (current) {
    if (isFormNode(current)) {
      return current;
    }
    current = current.parent;
  }
  return null;
}

// 找到最远的Form节点
export function getFarthestFormNode(node: Node | null): Node | null {
  let formNode: Node | null = null;
  let current: Node | null = node;

  while (current) {
    if (isFormNode(current)) {
      formNode = current;
    }
    current = current.parent;
  }

  return formNode;
}

const defaultValueMap = {
  [COMP_NAME_FORM]: {},
  [COMP_NAME_SUB_FORM]: [],
  KuiCheckboxGroup: [],
  KuiCheckbox: [],
  FileUpload: [],
  WfTable: [],
  KuiSwitch: false,
  default: "",
};
// 自动创建策略：
// 表单：创建model绑定
// 子表单：创建data绑定
// 表单元素：创建v-mode绑定
const bindStrategy = {
  [COMP_NAME_FORM]: {
    exec: (node, bindObj) => {
      node.mergeProps({ model: bindObj });
    },
    path: "props.propsValue.model",
  },
  [COMP_NAME_SUB_FORM]: {
    exec: (node, bindObj) => {
      node.mergeProps({ data: bindObj });
    },
    path: "props.propsValue.data",
  },
  default: {
    exec: (node, bindObj) => {
      node.extras["v-model"] = bindObj;
    },
    path: "extras.v-model",
  },
};

export function getFormModelKey(node: Node): string {
  return node.props.propsValue.model?.value?.replace(/^(\$page\.)?state\./, "");
}

function getFormModelKeyOld(node: Node): string {
  return node.props.propsValue.model?.value?.replace("$page.state.", "");
}

export function setupStateAndBindModel(node: Node, childNode?: Node) {
  const insideNode = childNode || node.children.children[0];
  const prop = node.props.propsValue.prop;
  const currentStrategy =
    insideNode.componentName in bindStrategy
      ? bindStrategy[insideNode.componentName]
      : bindStrategy.default;
  const defaultValue =
    insideNode.componentName in defaultValueMap
      ? defaultValueMap[insideNode.componentName]
      : defaultValueMap.default;

  // 找到最远的KuiForm，获取其绑定值
  const farthestFormNode = getFarthestFormNode(node);
  const farthestFormKey = getFormModelKeyOld(farthestFormNode as Node);
  // 找到最近的KuiForm，获取其绑定值
  const closestFormNode = getClosestFormNode(node);
  const closestFormKey = getFormModelKeyOld(closestFormNode as Node);
  // 维护state结构：merge两者
  const { [farthestFormKey]: rootForm } = parseState(node.document.schema.state) as any;
  const obj = strToObj(`${closestFormKey}.${prop}`, defaultValue) as any;
  const finalObj = merge(rootForm, obj[farthestFormKey]);
  node.document.setState(farthestFormKey, finalObj, true);

  const bindObj = Utils.createModelPageStateRelatObj(`${closestFormKey}.${prop}`);
  currentStrategy.exec(insideNode, bindObj);
}

// 移除节点时，移除 state 中由 bindStrategy 创建的 key 值
export function destroyState(node: Node) {
  const getPath = (node) => (bindStrategy[node.componentName] || bindStrategy.default).path;

  // bindStr只会出现在node或者insideNode中
  const detectNodeBindStr = getValByStr(node, getPath(node));
  let bindStr = isJSExpression(detectNodeBindStr) ? detectNodeBindStr : null;
  if (!bindStr) {
    const insideNode: Node | null = node?.children?.children?.[0];
    if (insideNode) {
      const detectChildNodeBindStr = getValByStr(insideNode, getPath(insideNode));
      bindStr = isJSExpression(detectChildNodeBindStr) ? detectChildNodeBindStr : null;
    }
  }

  if (!bindStr) return;

  const propList = bindStr.value.replace("$page.state.", "").split("."); // eg: form.prop_xxx
  // 维护state结构
  let head = { value: node.document.schema.state };
  for (let i = 0; i < propList.length - 1; i++) {
    head = head.value[propList[i]];
  }
  delete head.value[propList[propList.length - 1]];
}

export function processOutlinesTree(node) {
  let result = node;
  // 不显示页面
  if (result.componentName === COMP_NAME_PAGE) {
    result = result?.children?.[0];
  }
  // 去除表单子项
  // const dfs = (node, parent) => {
  //   const isFormItem = node?.componentName === COMP_NAME_FORM_ITEM;
  //   const parentNode = isFormItem ? parent : node;
  //   if (isFormItem && parent?.children) {
  //     const indexInParent = parent.children.findIndex((candidate) => candidate === node);
  //     if (indexInParent > -1) {
  //       parent.children[indexInParent] = node.children?.[0];
  //     }
  //   }
  //   if (Array.isArray(node?.children)) {
  //     node.children.forEach((subNode) => dfs(subNode, parentNode));
  //   }
  // };
  // dfs(result, null);
  return result;
}

// 删除节点
export function deleteNode(node: Node): void {
  if (!node || !node.parent || isRootFormNode(node)) return;
  const realDeleteNode = node.parent?.componentName === COMP_NAME_FORM_ITEM ? node.parent : node;
  const metadata = realDeleteNode?.componentMeta;
  if (
    metadata.configure?.advanced?.callbacks &&
    typeof metadata.configure.advanced.callbacks.onDelete === "function"
  ) {
    metadata.configure.advanced.callbacks.onDelete(
      realDeleteNode.prevSibling,
      realDeleteNode,
      realDeleteNode.nextSibling,
    );
  }
  realDeleteNode.remove();
  node.document.selection.clear();
}

// 是否是根表单节点
export function isRootFormNode(node: Node): boolean {
  return node?.parent?.componentName === COMP_NAME_PAGE;
}

// 是否是FormItem下的一个节点
export function isFormItemChild(node: Node): boolean {
  return node?.parent?.componentName === COMP_NAME_FORM_ITEM;
}

// 复制节点
export function copyNode(node: Node): void {
  if (!node || !node.parent || isRootFormNode(node)) return;
  const insertedNode = node;
  const insertedIndex = node.index + 1;
  const newNode = node.document.insertNode(node.parent, insertedNode, insertedIndex, true);

  const dfs = (node) => {
    if (node?.componentName === COMP_NAME_FORM_ITEM) {
      node.props.propsValue.prop = node.id;
      setupStateAndBindModel(node);
    }
    const children = node.getChildren()?.children || [];
    if (Array.isArray(children)) {
      children.forEach((subNode) => dfs(subNode));
    }
  };

  dfs(newNode);
}

export function onNodeInitBefore(schema, parent, node: any, isDragScene) {
  let newSchema = onFromNodeAddPreProcessor.apply(null, [schema, parent, node, isDragScene]);
  if (isDragScene) {
    if (newSchema.componentName === COMP_NAME_FORM_ITEM) {
      newSchema!.props!.label = node.componentMeta.label;
      // 包装FormRow
      let formRowNode = null;
      let tempP = parent;
      while (tempP?.componentName) {
        if (tempP?.componentName === "FormRow") {
          formRowNode = tempP;
          break;
        }
        tempP = tempP.parent;
      }
      setTimeout(() => {
        if (node.componentName === "FormRow") {
          node = node._children?.children[0];
        }
        node.props.propsValue.prop = node.id;
        setupStateAndBindModel(node);
      });
      if (!formRowNode) {
        return {
          componentName: "FormRow",
          props: {},
          children: [newSchema],
        };
      }
    }
  } else if (node.componentName === COMP_NAME_FORM) {
    setTimeout(() => {
      // formItem > form
      if (node.parent.componentName === COMP_NAME_FORM_ITEM) {
        node.callbacks?.onNodeInitEnd?.call(node, true);
      } else {
        // 初始化表单调用
        node.callbacks?.onNodeInitEnd?.call(node, false);
      }
    });
  }

  return newSchema;
}

export function onNodeDelete(_, node: Node) {
  if (node?.parent?.componentName === COMP_NAME_FORM_ITEM) {
    node.parent.remove();
  }
  destroyState(node);
}

export function onFormNodeInitEnd(this: any, isNest: boolean) {
  if (!isNest && !this.children.length) {
    const name = this.document.setState("form", {}, true);
    this.mergeProps({
      model: Utils.createModelPageStateRelatObj(name),
    });
  }
  if (!this.extras.ref) {
    this.extras.ref = Utils.uniqueId("ref_");
  }
}

// 拍平嵌套表单
export function flatFormData(
  formData: Record<string, any>,
  initialValue = {},
): Record<string, any> {
  return Object.keys(formData).reduce((o, key) => {
    if (key.startsWith("node_")) {
      if (Utils.detectType(formData[key]) === "object") {
        flatFormData(formData[key], o);
      } else {
        o[key] = formData[key];
      }
    } else {
      o[key] = formData[key];
    }
    return o;
  }, initialValue);
}

// 还原完整表单数据结构
export function rebuildForm(
  formData: Record<string, any>,
  schema: Record<string, any>,
): Record<string, any> {
  const nestFormData = {};
  const dfs = (node, parent, initValue) => {
    let nextInitValue = initValue;
    if (node.componentName === COMP_NAME_FORM_ITEM) {
      nextInitValue[node.props.prop] = node.props.prop in formData ? formData[node.props.prop] : "";
    } else if (
      node.componentName === COMP_NAME_FORM &&
      parent?.componentName === COMP_NAME_FORM_ITEM
    ) {
      nextInitValue = initValue[parent.props.prop] = {};
    }
    if (Array.isArray(node.children)) {
      node.children.forEach((subNode) => dfs(subNode, node, nextInitValue));
    }
  };
  dfs(schema, null, nestFormData);
  return nestFormData;
}
