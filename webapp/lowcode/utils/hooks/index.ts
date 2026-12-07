const hooks = {
  /**
   * 在元数据中寻找所有匹配的组件
   * @param {*} schema 元数据
   * @param {*} targetComponents  匹配的组件，默认是"KuiForm", "KuiTable"
   **/
  findAllMatchingComponents: (schema, targetComponents: string[] = ["KuiForm", "KuiTable"]) => {
    const result: { [key: string]: any[] } = {};
    targetComponents.forEach((component) => {
      result[component] = [];
    });
    function recursiveCheck(node) {
      // 检查当前节点是否是目标组件
      const isTargetComponent = targetComponents.includes(node.componentName);
      if (isTargetComponent) {
        result[node.componentName].push(node);
      }

      if (node.children && node.children.length > 0) {
        for (const child of node.children) {
          recursiveCheck(child);
        }
      }
    }
    recursiveCheck(schema);
    return result;
  },

  /**
   * 按照id修改元数据中对应组件的属性
   * @param {*} schema  元数据
   * @param {*} targetComponents  处理后的组件数组
   **/
  replaceComponents: (schema, components) => {
    // 递归函数，用于遍历schema的子节点
    function traverse(node) {
      if (!node.children || node.children.length === 0) {
        return;
      }
      for (let i = 0; i < node.children.length; i++) {
        const child = node.children[i];
        // 查找components中是否有与当前child id相同的元素
        const replacement = components.find((component) => component.id === child.id);
        if (replacement) {
          node.children[i] = replacement;
        }
        traverse(child);
      }
    }

    traverse(schema);
    return schema;
  },

  transformKeys: (items, map) => {
    const transformObject = (obj, map) => {
      const transformedObj = {};

      // 首先复制所有不在map中的键
      for (const key in obj) {
        if (obj.hasOwnProperty(key) && !Object.values(map).includes(key)) {
          transformedObj[key] = obj[key];
        }
      }

      // 然后处理map中的映射
      for (const newKey in map) {
        if (map.hasOwnProperty(newKey)) {
          const oldKey = map[newKey];

          // 支持一级子元素
          if (typeof oldKey === "string" && oldKey.includes(".")) {
            // 如果map中有配置为[parentKey].[childKey]的，则在对应obj中寻找子元素转化
            const keys = oldKey.split("."); // 分割为父子键
            const parentKey = keys[0];
            const childKey = keys[1];

            // 检查父键是否存在，并且是对象
            if (obj.hasOwnProperty(parentKey) && typeof obj[parentKey] === "object") {
              const childObj = obj[parentKey];

              // 如果子对象存在并且有子键
              if (childObj.hasOwnProperty(childKey)) {
                transformedObj[newKey] = childObj[childKey];
              }
            }
          } else {
            // 处理原来的逻辑
            if (obj.hasOwnProperty(oldKey)) {
              transformedObj[newKey] = obj[oldKey];
            }
          }
        }
      }

      return transformedObj;
    };

    return items.map((item) => {
      return transformObject(item, map);
    });
  },
};
export default hooks;
