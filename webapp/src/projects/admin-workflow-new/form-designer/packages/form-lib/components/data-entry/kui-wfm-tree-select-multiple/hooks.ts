/*
 * @Author: luoguo
 * @Date: 2024-10-18 15:42:38
 * @LastEditTime: 2024-10-22 16:19:42
 * @LastEditors: luoguo
 * @Description:
 */
import { ref, computed, onBeforeUnmount } from "vue";
import { isString } from "lodash-es";

export const useTreeSelect = (instance, props) => {
  const allOptions = computed(() => {
    const options = [...(props.data || [])];
    markLeafNodes(options);
    return options;
  });

  const data = ref<Record<string, any>[]>(allOptions.value);

  const model = computed(() => {
    return props.model[props.prop];
  });

  const initRecords = model.value
    ? isString(model.value)
      ? JSON.parse(model.value)
      : model.value
    : [];
  const selectRecords = ref<any[]>(initRecords);

  const selectRecordsLabel = computed(() => {
    const nodes = getNodesFromValues(selectRecords.value);
    return nodes.map((node) => node[props.labelKey]).join(", ");
  });

  const levelRecords = ref<any[]>([]);

  const recordLevel = (value) => {
    // 检测是否为叶子节点，如果是则不记录
    const node = getNode(data.value, value);
    if (!isLeafNode(node)) {
      levelRecords.value.push(value);
    }
  };

  const backLevel = () => {
    levelRecords.value.pop();
  };

  const currentLevel = computed(() => {
    if (levelRecords.value.length < 1) return "";
    return levelRecords.value[levelRecords.value.length - 1];
  });

  const clearLevelRecords = () => {
    levelRecords.value = [];
  };

  const getNode = (tree, value) => {
    if (!value) {
      return {
        [props.labelKey]: "",
        [props.valueKey]: "",
        children: tree,
      };
    }
    for (const node of tree) {
      if (node[props.valueKey] === value) {
        return node; // 找到节点，返回路径
      } else if (node.children) {
        const n = getNode(node.children, value);
        if (n && n[props.valueKey]) {
          return n;
        }
      }
    }
    return {
      [props.labelKey]: "",
      [props.valueKey]: "",
      children: [],
    };
  };

  const options = computed(() => {
    return getNode(data.value, currentLevel.value).children || [];
  });

  const isLeafNode = (node) => {
    return node.isLeaf;
  };

  // 从树中获取节点
  const getNodesFromValues = (values) => {
    const nodes =
      values?.map((value) => {
        return getNode(allOptions.value, value);
      }) || [];
    return nodes;
  };

  const filterTree = (tree, keyword) => {
    return tree.reduce((filtered, node) => {
      // 如果节点名称包含关键字或者其子节点被保留，则保留该节点
      if (
        node[props.labelKey].includes(keyword) ||
        node.children?.some((child) => child[props.labelKey].includes(keyword))
      ) {
        const newNode = { ...node };
        // 递归过滤子节点
        newNode.children = filterTree(node.children || [], keyword);
        filtered.push(newNode);
      } else {
        // 递归过滤子节点，如果子节点被保留，则保留该节点
        const filteredChildren = filterTree(node.children || [], keyword);
        if (filteredChildren.length > 0) {
          const newNode = { ...node, children: filteredChildren };
          filtered.push(newNode);
        }
      }
      return filtered;
    }, []);
  };

  function markLeafNodes(tree) {
    tree.forEach((node) => {
      if (node.children && node.children.length > 0) {
        markLeafNodes(node.children);
      } else {
        node.isLeaf = true;
      }
    });
  }

  const keyword = ref("");

  const search = () => {
    data.value = filterTree(allOptions.value, keyword.value);
  };

  onBeforeUnmount(() => {
    clearLevelRecords();
  });

  return {
    // select,
    selectRecords,
    selectRecordsLabel,
    options,
    currentLevel,
    recordLevel,
    backLevel,
    clearLevelRecords,
    getNodesFromValues,
    keyword,
    search,
  };
};
