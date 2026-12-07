import {
  parseState,
  getClosestFormNode,
  getFormModelKey,
  strToObj,
  deleteNestedProperty,
} from "../utils";
import { merge } from "lodash-es";
import { DEFAULT_VALUE } from "./defaultValue";

export function dataEnteryOnNodeInitBefore(schema, parent, node, isDragScene) {
  setTimeout(() => {
    const prop = node.props.propsValue.prop || node.id;
    node.props.propsValue.prop = prop;
    const closestFormNode = getClosestFormNode(node);
    const closestFormKey: string = getFormModelKey(closestFormNode!);
    const { [closestFormKey]: rootForm } = parseState(node.document.schema.state);
    const subFieldsStr = node.props.get("subFields")?.getValue() || "[]";
    const subFields = JSON.parse(subFieldsStr);
    const obj = strToObj(
      `${closestFormKey}.${prop}`,
      rootForm[prop] ? rootForm[prop] : DEFAULT_VALUE[node.componentName] ?? DEFAULT_VALUE.default,
      subFields
    );
    const finalObj = merge(rootForm, obj[closestFormKey]);
    node.document.setState(closestFormKey, finalObj, true);
  });
  return schema;
}

export function dataEnteryOnNodeDelete(_, node) {
  const prop = node.props.propsValue.prop;
  const closestFormNode = getClosestFormNode(node);
  const closestFormKey: string = getFormModelKey(closestFormNode!);
  const { [closestFormKey]: rootForm } = parseState(node.document.schema.state);
  if (rootForm) {
    deleteNestedProperty(rootForm, prop);
    node.document.setState(closestFormKey, rootForm, true);
  }
}

// 区块删除事件, 删除区块，同步删除区块内的所有录入控件state
export function SectionOnNodeDelete(_, node) {
  const document = node.document;
  const children = [...node.getChildren().children];
  let item = children.pop();
  while (item) {
    const meta = document.getComponentMeta(item.componentMetaFrom || item.componentName);
    if (meta?.configure?.advanced?.callbacks?.onDelete) {
      meta.configure.advanced.callbacks.onDelete(null, item);
    }
    if (item.getChildren()?.children?.length > 0) {
      children.push(...item.getChildren().children);
    }
    item = children.pop();
  }
}
