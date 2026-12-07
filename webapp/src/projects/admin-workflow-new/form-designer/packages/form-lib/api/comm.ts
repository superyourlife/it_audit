import metaAll from "./meta-all";

export const useCommApi = () => {
  const queryMetaAll = async () => {
    return metaAll;
  };

  const queryInnerTmplTree = async () => {
    return new Promise((resolve) =>
      resolve({
        data: [
          {
            id: 1,
            name: "containers",
            modulePath: "/src/pages",
            type: "DIR",
            tmplList: [],
          },
        ],
      }),
    );
  };

  const queryDataModelList = () => {
    //TODO 数据源来写死
    return { data: [] };
  };

  const queryModelDetail = (id) => {
    return { data: [] };
  };

  return {
    queryMetaAll,
    queryInnerTmplTree,
    queryDataModelList,
    queryModelDetail,
  };
};
