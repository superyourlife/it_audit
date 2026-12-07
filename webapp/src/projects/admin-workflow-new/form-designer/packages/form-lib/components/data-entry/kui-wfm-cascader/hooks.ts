/*
 * @Author: luoguo
 * @Date: 2024-10-18 15:42:38
 * @LastEditTime: 2024-10-22 17:05:38
 * @LastEditors: luoguo
 * @Description: 
 */
import {ref, computed, onBeforeUnmount} from 'vue'

export const useTreeSelect = (instance, props) => {

  const allOptions = computed(() => {
    const options = [...(props.options||[])]
    markLeafNodes(options)
    return options
  })

  const data = ref<Record<string, any>[]>(allOptions.value)

  const model = computed(() => {
    return props.model[props.prop]
  })

  const selectRecord = ref<string>(model.value?.[model.value?.length-1]||'')

  const levelRecords = ref<any[]>(model.value?.length > 1 ? model.value?.slice(0, model.value?.length-1) : [])

  const selects = computed(() => {
    return [...levelRecords.value, selectRecord.value]
  })

  const selectRecordLabel = computed(() => {
    if (props.showAllLevels) {
      const nodes = getNodesFromValues(selects.value)
      return nodes.map((node) => node[props.labelKey]).join('/')
    } else {
      const node = getNode(allOptions.value, selectRecord.value)
      return node[props.labelKey]
    }
  })


  const recordLevel = (value) => {
    // 检测是否为叶子节点，如果是则不记录
    const node = getNode(data.value, value)
    if (!isLeafNode(node)) {
      levelRecords.value.push(value)
    }
  }

  const backLevel = () => {
    levelRecords.value.pop()
  }

  const currentLevel = computed(() => {
      if(levelRecords.value.length<1) return ''
      return levelRecords.value[levelRecords.value.length-1]
  })

  const clearLevelRecords = () => {
    levelRecords.value = []
  }

  const getNode = (tree, value) => {
    if (!value) {
        return {
            [props.labelKey]: '',
            [props.valueKey]: '',
            [props.childrenKey]: tree
        }
    }
    for (const node of tree) {
      if (node[props.valueKey] === value) {
          return node; // 找到节点，返回路径
      } else if (node[props.childrenKey]) {
          const n = getNode(node[props.childrenKey], value);
          if (n&&n[props.valueKey]) {
            return n
          }
      }
    }
    return {
      [props.labelKey]: '',
      [props.valueKey]: '',
      [props.childrenKey]: []
    }
  }

  const options = computed(() => {
    return getNode(data.value, currentLevel.value)[props.childrenKey] || []
  })

  const isLeafNode = (node) => {
    return node.isLeaf
  }

  // 从树中获取节点
  const getNodesFromValues = (values) => {
    const nodes = values?.map((value) => {
      return getNode(allOptions.value, value)
    }) || []
    return nodes
  }

  const filterTree = (tree, keyword) => {
    return tree.reduce((filtered, node) => {
        // 如果节点名称包含关键字或者其子节点被保留，则保留该节点
        if (node[props.labelKey].includes(keyword) || node[props.childrenKey]?.some(child => child[props.labelKey].includes(keyword))) {
            const newNode = { ...node };
            // 递归过滤子节点
            newNode[props.childrenKey] = filterTree(node[props.childrenKey] || [], keyword);
            filtered.push(newNode);
        } else {
            // 递归过滤子节点，如果子节点被保留，则保留该节点
            const filteredChildren = filterTree(node[props.childrenKey] || [], keyword);
            if (filteredChildren.length > 0) {
                const newNode = { ...node, children: filteredChildren };
                filtered.push(newNode);
            }
        }
        return filtered;
    }, []);
  }

  function markLeafNodes(tree) {
    tree.forEach(node => {
      if (node[props.childrenKey] && node[props.childrenKey].length > 0) {
        markLeafNodes(node[props.childrenKey]);
      } else {
        node.isLeaf = true;
      }
    });
  }

  const keyword = ref('')

  const search = () => {
    data.value = filterTree(allOptions.value, keyword.value)
  }

  onBeforeUnmount(() => {
    clearLevelRecords()
  })

  return {
    selectRecord,
    selectRecordLabel,
    options,
    currentLevel,
    recordLevel,
    backLevel,
    selects,
    clearLevelRecords,
    keyword,
    search
  }
}