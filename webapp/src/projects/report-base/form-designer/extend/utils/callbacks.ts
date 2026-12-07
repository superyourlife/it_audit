import {
  getClosestFormNode,
  getFormModelKey,
} from "./schema";
import { strToObj, parseState } from "./utils";
import { merge } from "lodash-es";
import { DEFAULT_VALUE } from "./defaultValue";

export function dataEnteryOnNodeInitBefore(schema, parent, node, isDragScene) {
  setTimeout(() => {
    const prop = node.props.propsValue.prop || node.id;
    node.props.propsValue.prop = prop;
    const closestFormNode = getClosestFormNode(node);
    const closestFormKey: string = getFormModelKey(closestFormNode!);
    const { [closestFormKey]: rootForm } = parseState(node.document.schema.state);
    const obj = strToObj(
      `${closestFormKey}.${prop}`,
      rootForm[prop] ? rootForm[prop] : DEFAULT_VALUE[node.componentName] ?? DEFAULT_VALUE.default,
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
    delete rootForm[prop];
    node.document.setState(closestFormKey, rootForm, true);
  }
}
