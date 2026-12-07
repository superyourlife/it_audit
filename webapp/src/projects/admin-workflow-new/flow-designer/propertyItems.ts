/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-20 14:46:15
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-22 09:46:42
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/views/config/designer/propertyItems.ts
 */
import { propertyPackages, propertyPackagesMap } from "./propertyPackages";
import { propertyItems } from "./fields";
/**
 *  获取分组配置
 *  params initGroup groupKey属性对应propertyItems中的项的group属性
 *  不存在groupKey表示propertyItems中的项不配置group属性的项都归为这一类
 *
 */
const initGroup = [
  { groupKey: 1, title: "基本属性" },
  { groupKey: 2, title: "节点按钮" },
  { groupKey: 3, title: "全局属性" },
  { groupKey: 4, title: "设置别名" },
  { title: "扩展属性" },
];

/**
 * 生成表单的分组配置
 * @param type 选中的节点或者边的类型；默认选中空白画布，类型为CANVAS
 * @param group 分组title和groupKey（groupKey对应预置表单项propertyItems中的group值）
 * @returns 最终的分组配置fieldArr
 */
export const getFieldArr = (type = "GLOBAL", group = initGroup) => {
  // 获取表单items对应的字段list
  // const itemsFieldList = propertyPackages.filter((item) => item.type === type)[0].propertyPackages;
  const itemsFieldList = propertyPackagesMap.get(type)?.propertyPackages ?? [];

  // 过滤掉propertyItems中不需要的项
  const filterItems = propertyItems.filter((item) => itemsFieldList.indexOf(item.name) !== -1);

  const fieldArr: any[] = [];
  // 把每个存在分组的字段都存放到fieldArr中
  group.forEach((item) => {
    const filterItemsGroup = filterItems.filter((item1) =>
      item.groupKey ? item1.group === item.groupKey : item1.group === undefined,
    );
    if (filterItemsGroup.length > 0) {
      const itemObj = {
        title: item.title,
        propArr: filterItemsGroup.map((item1) => item1.item.prop),
      };
      fieldArr.push(itemObj);
    }
  });
  return fieldArr;
};

export const getItems = (type = "GLOBAL") => {
  // 获取表单items对应的字段list
  const itemsFieldList = propertyPackages.filter((item) => item.type === type || item.type === type.toLocaleUpperCase())[0].propertyPackages;
  // 获取响应的item项
  const items = itemsFieldList.map(
    (item) => propertyItems.filter((item1) => item1.name === item)[0].item,
  );
  return items;
};

// 获取每种类型节点的model字段
export const getFormModels = (type?: string) => {
  const modelsObj: any = {};
  propertyPackages.forEach((node) => {
    const fieldList = node.propertyPackages
      .map((item) => {
        return propertyItems.filter((item1) => item1.name === item)[0]?.item.prop;
      })
      .filter((item) => Boolean(item));
    const model: any = {};
    fieldList.forEach((item) => {
      model[item] = "";
    });
    modelsObj[node.type] = model;
  });
  if (type) {
    return modelsObj[type];
  }
  return modelsObj;
};
