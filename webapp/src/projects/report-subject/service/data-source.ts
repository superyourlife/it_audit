import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

// 数据源查询
const querySources = async () => {
  const { data } = await httpClient!.post(ApiList.datasourceTree, {});

  return data;
};

const queryTableList = async (dsId) => {
  const { data } = await httpClient!.post(ApiList.datasourceList, { id: dsId });

  return data;
};

const queryFieldList = async (tableId) => {
  const { data } = await httpClient!.post(ApiList.datasourceFieldList, {
    id: tableId,
  });
  return data;

  // return [
  //   {
  //     id: "字段id",
  //     fieldName: "字段名",
  //     fieldType: "字段类型",
  //     chineseName: "中文字段名",
  //     columnLength: "长度",
  //     columnPrecision: "精度",
  //     defaultValue: "默认值",
  //     allowNull: "是否允许空值",
  //     columnOrder: "字段排序",
  //   },
  //   {
  //     id: "字段idaa",
  //     fieldName: "字段名",
  //     fieldType: "字段类型",
  //     chineseName: "中文字段名",
  //     columnLength: "长度",
  //     columnPrecision: "精度",
  //     defaultValue: "默认值",
  //     allowNull: "是否允许空值",
  //     columnOrder: "字段排序",
  //   },
  // ];
};

export { querySources, queryTableList, queryFieldList };
