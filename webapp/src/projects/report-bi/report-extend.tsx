import { IRedirectStrategy } from "/@/projects/report-base/redirect";
import ApiList from "/@/projects/report-bi/api";

// 拓展表单设计器
export const extendFormDesigner = (formInstance) => {
  // // 注册组件
  // formInstance.registerComponent(
  //   "TestComp",
  //   defineComponent({
  //     props: {
  //       placeholder: {
  //         type: String,
  //         default: "",
  //       },
  //     },
  //     setup(props) {
  //       return () => {
  //         return <div>{props.placeholder}</div>;
  //       };
  //     },
  //   }),
  // );
  // // 注册物料
  // formInstance.registerMaterial("TestComp", {
  //   componentName: "TestComp",
  //   label: "测试组件",
  //   icon: "material-kui-input",
  //   groupCode: "sheetForm",
  //   priority: 1,
  //   configure: {
  //     supports: {
  //       "v-if": true,
  //       events: ["blur", "focus", "input", "clear", "change"],
  //       ref: true,
  //     },
  //     advanced: {
  //       callbacks: {
  //         onNodeInitBefore: dataEnteryOnNodeInitBefore,
  //         onDelete: dataEnteryOnNodeDelete,
  //       },
  //     },
  //   },
  //   props: [
  //     {
  //       prop: "placeholder",
  //       label: "占位符",
  //       setter: {
  //         element: "Input",
  //         defaultValue: "请输入",
  //       },
  //     },
  //   ],
  //   schema: {
  //     componentName: "TestComp",
  //     props: {
  //       placeholder: "测试占位符",
  //     },
  //   },
  // });
};

// 拓展跳转数据
export const redirectData = (http, t) => {
  const sheetMapper = (i, type) => ({
    ...i,
    value: `${type}_${i.id}`,
    label: i.sheetName,
    isLeaf: true,
  });

  const subGroupMapper = (i, http, type) => ({
    ...i,
    value: `${type}_${i.id}`,
    isLeaf: false,
    label: i.groupName,
    load: async (node) => {
      const { data } = await http!.post(ApiList.tableList, {
        biType: type === "pivot" ? "PIVOT_TABLE" : "AD_HOC",
        groupId: i.id,
        pageSize: 1000,
      });
      return [
        ...node.children.map((i) => subGroupMapper(i, http, type)),
        ...data.map((i) => sheetMapper(i, type)),
      ];
    },
  });
  return [
    {
      label: t("reportBi.settingsPane.common.pivotTable"),
      value: "pivot",
      children: [],
      load: async () => {
        const [{ data }, { data: listData }] = await Promise.all([
          http!.get(ApiList.groupTree, { biType: "PIVOT_TABLE" }),
          http!.post(ApiList.tableList, { biType: "PIVOT_TABLE", groupId: -1, pageSize: 1000 }),
        ]);
        return [
          ...data.children.map((i) => subGroupMapper(i, http, "pivot")),
          ...listData.map((i) => sheetMapper(i, "pivot")),
        ];
      },
    },
    {
      value: "adhoc",
      label: t("reportBi.settingsPane.common.adHocQuery"),
      children: [],
      load: async () => {
        const [{ data }, { data: listData }] = await Promise.all([
          http!.get(ApiList.groupTree, { biType: "AD_HOC" }),
          http!.post(ApiList.tableList, { biType: "AD_HOC", groupId: -1, pageSize: 1000 }),
        ]);
        return [
          ...data.children.map((i) => subGroupMapper(i, http, "adhoc")),
          ...listData.map((i) => sheetMapper(i, "adhoc")),
        ];
      },
    },
  ];
};

const queryParams = async (id, type, http) => {
  const { data } = await http!.get(ApiList.getMeta, {
    biType: type === "pivot" ? "PIVOT_TABLE" : "AD_HOC",
    id: id,
  });
  try {
    return JSON.parse(data.filterForm).children[0].children.map((i) => ({
      name: i.props.label,
      code: i.props.prop,
    }));
  } catch (e) {
    return [];
  }
};

// 拓展跳转参数
export const redirectParams = {
  adhoc: queryParams,
  pivot: queryParams,
};

// 拓展跳转策略
export const redirectStrategy: IRedirectStrategy = {
  adhoc: (id, type) => {
    return `/report-bi/views/renderer/index?id=${id}&type=${type}`;
  },
  pivot: (id, type) => {
    return `/report-bi/views/renderer/index?id=${id}&type=${type}`;
  },
};
