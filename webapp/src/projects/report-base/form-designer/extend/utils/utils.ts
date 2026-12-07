import { isJSExpression, Node, NodeSchema, Utils } from "@szkingdom.koca/lowcode-engine";
import { isObject } from "lodash-es";
import * as Vue from "vue";

import {
  COMP_NAME_FORM,
  COMP_NAME_FORM_ITEM,
  WF_FORM_WRAPPER,
} from "../config";

/**
 * 递归解析树，对树的每个节点通过process函数进行处理
 * @param tree
 * @param process
 * @returns
 */
export function processNTree(tree, process = (node) => ({ ...node, children: [] })) {
  const r = process(tree);

  if (!r) return;

  r.children = (tree.children || []).reduce((arr, node) => {
    const childR = processNTree(node, process);
    if (childR) {
      arr.push(childR);
    }
    return arr;
  }, []);

  return r;
}

// obj "a.b.c" => obj.a.b.c
export function getValByStr(obj, str) {
  const propList = str.split(".");
  let head = obj;
  for (let i = 0; i < propList.length; i++) {
    head = head[propList[i]];
    if (i !== propList.length - 1 && Utils.detectType(head) !== "object") {
      return null;
    }
  }
  return head;
}

// a.b.c => { a: { b: { c: defaultValue } } }
export function strToObj(str, defaultValue) {
  const result = {};
  const propList = str.split(".");
  let head = result;
  for (let i = 0; i < propList.length - 1; i++) {
    head[propList[i]] = {};
    head = head[propList[i]];
  }
  head[propList[propList.length - 1]] = defaultValue;
  return result;
}

// Lowcode/packages/designer/src/utils/data-source/state，替代state2obj
export function parseState(state: Record<string, any>) {
  if (!state || !isObject(state)) {
    return state;
  }
  const ret = {};
  Object.keys(state).forEach((key) => {
    const val = state[key];
    if (val.type == "object") {
      ret[key] = parseState(val.value);
    } else if (val.type === "array") {
      ret[key] = typeof val.value === 'string' ? JSON.parse(val.value): val.value;
    } else {
      ret[key] = val.value;
    }
  });
  return ret;
}

export function setState(obj: Record<string, any>) {
  const result = {};
  Object.keys(obj).forEach((key) => {
    const val = obj[key];
    if (Utils.detectType(val) === "object") {
      result[key] = {
        type: "object",
        value: setState(val),
      };
    } else if (Utils.detectType(val) === "array") {
      result[key] = {
        type: "array",
        value: JSON.stringify(val),
      };
    } else {
      result[key] = {
        type: "",
        value: val,
      };
    }
  });

  return result;
}

// Lowcode/packages/web-material/src/utils
const _getFormItemLabel = (meta) => {
  return meta?.fieldData?.fieldDesc || meta?.fieldData?.fieldName;
};

export function onFromNodeAddPreProcessor(
  schema: NodeSchema,
  parentNode: Node | null,
  node?: Node,
  isDragScene?: boolean,
): NodeSchema {
  let parent: Node | null = parentNode;
  let formNode: Node | undefined;
  let formRowNode: Node | undefined;
  const { fieldCode: prop, defaultVal, notNull, dataDictCode } = schema.fieldData || {};
  while (parent?.componentName) {
    if (!formRowNode && parent.componentName === "FormRow") {
      formRowNode = parent;
    }
    if ([COMP_NAME_FORM, WF_FORM_WRAPPER].includes(parent.componentName)) {
      formNode = parent;
      break;
    }
    if (parent.componentName === COMP_NAME_FORM_ITEM) {
      break;
    }
    parent = parent.parent;
  }
  let dealSchema = schema;

  const fieldProcessor = () => {
    // 存在字段id且没有更改过的情况
    if (dealSchema?.fieldData?.dataId && dealSchema.props?.__fieldMetaModified !== true) {
      try {
        const fieldMeta = node?.document?.project?.fieldMetaCache.get(
          dealSchema?.fieldData?.dataId,
        );

        let fieldMetaObj;
        let tmpFieldData;

        if (fieldMeta) {
          fieldMetaObj = JSON.parse(fieldMeta);
          tmpFieldData = dealSchema.fieldData;
        }

        if (fieldMetaObj) {
          dealSchema = fieldMetaObj || {};
          dealSchema.fieldData = {
            ...(fieldMetaObj?.fieldData || {}),
            // todo 后面可删掉
            dataId: tmpFieldData?.dataId,
          };
        }

        if (!dealSchema.props) {
          dealSchema.props = {};
        }

        dealSchema.props!.__fieldId = dealSchema?.fieldData?.dataId || tmpFieldData?.dataId;
        dealSchema.props!.__fieldMetaModified = false;
      } catch (error) {
        console.log("[onFromNodeAddPreProcessor error]: ", error);
      }
    }
  };

  fieldProcessor();

  const onlyDragSceneProcessor = () => {
    //字段转入 元数据
    if (!dealSchema.props) {
      dealSchema.props = {};
    }
    //字典
    if (dataDictCode) {
      dealSchema.props.dict = dataDictCode;
    }

    if (prop && parentNode?.document) {
      let key: string;
      const formBindVal = (formNode?.props.propsValue as any)?.model;
      const formModelVal = formBindVal?.value;
      if (formModelVal && isJSExpression(formBindVal)) {
        //变量在页面中，创建并绑定，否则直接绑定
        if (formModelVal.indexOf("$page.state.") === 0) {
          key = parentNode.document.setState(
            `${formModelVal.substring(12)}.${prop}`,
            defaultVal || "",
          );
        } else {
          key = `${formModelVal}.${prop}`;
          dealSchema["v-model"] = Utils.createModelPageStateRelatObj(key, defaultVal || "");
        }
      } else {
        key = parentNode.document.setState(prop, defaultVal || "");
      }
      if (!dealSchema["v-model"]) {
        dealSchema["v-model"] = Utils.createModelPageStateRelatObj(key);
      }
    }
  };

  if (isDragScene) onlyDragSceneProcessor();

  if (formNode) {
    // if (!formRowNode) {
    //   return {
    //     componentName: "FormRow",
    //     props: {},
    //     children: [
    //       {
    //         componentName: COMP_NAME_FORM_ITEM,
    //         props: {
    //           label: _getFormItemLabel(dealSchema) || "表单项",
    //           prop,
    //           required: notNull,
    //           itemWidth: schema.componentName === "KuiRange" ? "600" : "100%",
    //         },
    //         children: [dealSchema],
    //       },
    //     ],
    //   };
    // }
    return {
      componentName: COMP_NAME_FORM_ITEM,
      props: {
        label: _getFormItemLabel(dealSchema) || "表单项",
        prop,
        required: notNull,
        itemWidth: schema.componentName === "KuiRange" ? "600" : "100%",
      },
      children: [dealSchema],
    };
  } else {
    return dealSchema;
  }
}

// get-element-by-id => getElementById
export function kebabToCamel(str) {
  return str.replace(/-([a-z])/g, function (_, i) {
    return i.toUpperCase();
  });
}

export function kebabToBigCamel(str) {
  const camelStr = kebabToCamel(str);
  return `${camelStr.slice(0, 1).toUpperCase()}${camelStr.slice(1)}`;
}

export function isEmpty(val) {
  return val === "" || val === "undefined" || val === "null" || val === undefined || val === null;
}

export function toComponent(componentFactory, components) {
  return componentFactory(
    Vue,
    components ||
      new Proxy(
        {},
        {
          get: function (_, p) {
            return Vue.resolveComponent(p);
          },
        },
      ),
  );
}
