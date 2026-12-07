import metaAll from "./meta-all";

export const queryMetaAll = async () => {
  return metaAll;
};

export const queryInnerTmplTree = async () => {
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

export const queryDataModelList = () => {
  //TODO 数据源来写死
  return { data: [] };
};

export const queryModelDetail = (id) => {
  return { data: [] };
};
