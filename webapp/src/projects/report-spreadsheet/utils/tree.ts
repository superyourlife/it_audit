import { isArray } from "lodash-es";

export function traverse(tree, cb, parent?) {
  if (!tree) return;

  if (isArray(tree)) {
    for (const node of tree || []) {
      traverse(node, cb, parent);
    }
  } else {
    cb(tree, parent);
    for (const child of tree?.children || []) {
      traverse(child, cb, tree);
    }
  }
}

export function dfsFind(tree, checkFn) {
  if (!tree) return false;

  if (checkFn(tree)) return true;

  return (tree?.children || []).some((child) => dfsFind(child, checkFn));
}

export function dfsMap(tree, cb) {
  if (!tree) return null;

  let ret;
  if (isArray(tree)) {
    ret = [];
    for (const node of tree || []) {
      ret.push(dfsMap(node, cb));
    }
  } else {
    ret = cb(tree);
    ret.children = (tree.children || []).map((child) => dfsMap(child, cb));
  }

  return ret;
}

export function dfsFilter(value, filter) {
  if (!value) return;

  if (isArray(value)) {
    return value.map((item) => dfsFilter(item, filter)).filter(Boolean);
  } else {
    if (!filter(value)) return;
    if (value.children) {
      value.children = dfsFilter(value.children, filter);
    }

    return value;
  }
}

export function dfsCollect(node, filter, transNode = (node) => node) {
  const collects = [] as any[];

  const traverse = (node) => {
    if (!node) return;
    if (filter(node)) {
      collects.push(transNode(node));
    }

    for (const child of node?.children || []) {
      traverse(child);
    }
  };

  traverse(node);

  return collects;
}

export function arrayToTree(arr, idKeyGetter = (item) => "id") {
  const map = {};
  const tree: any[] = [];

  for (const item of arr) {
    map[idKeyGetter(item)] = { ...item, children: [] };
  }

  for (const item of arr) {
    if (map[item.parentId]) {
      map[item.parentId].children.push(map[idKeyGetter(item)]);
    } else {
      tree.push(map[idKeyGetter(item)]);
    }
  }

  return tree;
}
