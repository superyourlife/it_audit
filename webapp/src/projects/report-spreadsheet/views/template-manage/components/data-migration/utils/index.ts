import { NodeType } from "../types";

function dfs(tree, cb) {
  cb(tree);
  for (const child of tree.children || []) {
    dfs(child, cb);
  }
}

function parseImportData(input) {
  const { data = [], group = [] } = input[0] || {};

  const groupMap = new Map();

  group.forEach((groupItem) => {
    const set = (item) => {
      item.nodeType = NodeType.GROUP;
      groupMap.set(item.id, item);
    };

    set(groupItem);
    dfs(groupItem, set);
  });

  data.forEach((dataItem) => {
    dataItem.nodeType = NodeType.PAGE;
    dataItem.__isImport = true;

    const parentItem = groupMap.get(dataItem.groupId);
    if (parentItem) {
      parentItem.children = parentItem.children || [];
      parentItem.children.push(dataItem);
    } else {
      group.push(dataItem);
    }
  });

  if (group.length) {
    return group;
  } else {
    return data;
  }
}

export { parseImportData };
