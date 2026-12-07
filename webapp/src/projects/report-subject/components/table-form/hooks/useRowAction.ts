import { nextTick } from "vue";
import { initData } from "../const";

export function useRowAction(props, { __internal_id, __processNewData, tableRef }) {
  const __getParentAndIndex = (root, tar) => {
    if (!root.length || !tar)
      return {
        parent: root,
        index: 0,
      };

    let result: any = null;

    root.forEach((item, index) => {
      if (item[__internal_id] === tar[__internal_id]) {
        result = {
          index,
          parent: root,
        };
      }

      if (!result) {
        if (item[props.childrenKey]?.length) {
          result = __getParentAndIndex(item[props.childrenKey], tar);
        }
      }
    });

    return result;
  };

  const insertRow = (parent, newData: any[] = [], i?: number) => {
    const newCols = initData(newData, props.childrenKey);

    const insertIndex = i != null ? i + 1 : parent?.length;
    parent.splice(insertIndex, 0, ...newCols);
  };

  /**
   * 添加同级行
   * @param row
   * @param dataFactory
   */
  const addRow = (row, data) => {
    const { parent, index } = __getParentAndIndex(props.data, row);

    if (parent) {
      insertRow(parent, [data], index);
    }
  };

  /**
   * 添加子级行
   * @param row
   * @param dataFactory
   */
  const addChild = (row, data) => {
    if (!row[props.childrenKey]) {
      row[props.childrenKey] = [];
    }

    insertRow(row[props.childrenKey], [data]);

    nextTick(() => {
      tableRef.value?.toggleRowExpansion?.(row, true);
    });
  };

  /**
   * 删除行
   * @param row
   * @param dataFactory
   */
  const delRow = (row) => {
    const { parent, index } = __getParentAndIndex(props.data, row);

    if (parent) {
      parent.splice(index, 1);
    }
  };

  return {
    addRow,
    addChild,
    delRow,
  };
}
