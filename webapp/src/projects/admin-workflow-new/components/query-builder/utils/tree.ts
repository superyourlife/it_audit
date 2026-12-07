/**
 * 根据属性值查找树节点
 */
export function getNodeByProp(tree: any[], prop: string, value: any, childrenKey = "children"): any | null {
  for (const node of tree) {
    if (node[prop] === value) {
      return node;
    }
    if (node[childrenKey] && node[childrenKey].length > 0) {
      const found = getNodeByProp(node[childrenKey], prop, value, childrenKey);
      if (found) {
        return found;
      }
    }
  }
  return null;
}

/**
 * 遍历树节点
 */
export function traverseTree(tree: any[], callback: (node: any, parent?: any) => boolean | void, childrenKey = "children") {
  for (const node of tree) {
    const result = callback(node);
    if (result === false) {
      return;
    }
    if (node[childrenKey] && node[childrenKey].length > 0) {
      traverseTree(node[childrenKey], callback, childrenKey);
    }
  }
}
