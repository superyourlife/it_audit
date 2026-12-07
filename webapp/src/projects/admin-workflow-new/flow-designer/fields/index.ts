import basic from "./basic";
import strategy from "./strategy";
import global from "./global";
import alias from "./alias";
import expand from "./expand";
import custom from "./custom";

/**
 *  内置表单项，所有表单项预置
 *  不配置group属性的项都归为“扩展属性”这一组
 */
export const propertyItems = [...basic, ...strategy, ...global, ...alias, ...expand, ...custom];

const _propertyItemsMap = new Map();

propertyItems.forEach((item) => {
  if (!_propertyItemsMap.has(item.group)) {
    _propertyItemsMap.set(item.group, []);
  }
  _propertyItemsMap.get(item.group).push(item);
});

export const propertyItemsMap = _propertyItemsMap;
