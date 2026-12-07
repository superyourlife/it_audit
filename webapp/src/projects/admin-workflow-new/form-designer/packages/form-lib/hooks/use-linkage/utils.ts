/**
 * 根据属性路径（a.b.c）获取对象（obj）的属性值
 * @param obj 目标对象
 * @param path 属性路径，支持点分隔，例如 'a.b.c'
 * @returns 对应路径的属性值，若路径不存在则返回 undefined
 */
export function getValueByPath(obj: Record<string, any>, path: string): any {
  if (!obj || typeof path !== 'string') return undefined;
  const keys = path.split('.');
  let current = obj;
  for (const key of keys) {
    if (current == null || typeof current !== 'object') return undefined;
    current = current[key];
  }
  return current;
}

/**
 * 根据属性路径（a.b.c）设置对象（obj）的属性值
 * @param obj 目标对象
 * @param path 属性路径，支持点分隔，例如 'a.b.c'
 * @param value 要设置的值
 * @returns 设置成功返回 true，否则返回 false
 */
export function setValueByPath(obj: Record<string, any>, path: string, value: any): boolean {
  if (!obj || typeof path !== 'string') return false;
  const keys = path.split('.');
  let current = obj;
  for (let i = 0; i < keys.length - 1; i++) {
    const key = keys[i];
    if (current[key] == null || typeof current[key] !== 'object') {
      current[key] = {};
    }
    current = current[key];
  }
  current[keys[keys.length - 1]] = value;
  return true;
}

/**
 * 通过节点 key(id) 在树（tree）中查找对应节点
 * @param tree 树结构，节点需包含 children 数组
 * @param key 要查找的节点 key(id)
 * @returns 找到的节点，若不存在则返回 undefined
 */
export function findNodeByKey(tree: any[], key: string): any {
  if (!Array.isArray(tree) || !key) return undefined;

  const queue = [...tree];
  while (queue.length) {
    const node = queue.shift();
    if (node && node.id === key) return node;
    if (node && Array.isArray(node.children)) {
      queue.push(...node.children);
    }
  }
  return undefined;
}
