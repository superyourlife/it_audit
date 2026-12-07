export function findNodeByProp(tree, key, value) {
  for (const item of tree) {
    if (item[key] == value) {
      return item;
    }
    const res = findNodeByProp(item.children || [], key, value);
    if (res) {
      return res;
    }
  }
}
