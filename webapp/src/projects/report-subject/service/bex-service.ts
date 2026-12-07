import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

const queryBexServiceList = async () => {
  const { data } = await httpClient!.post(ApiList.bexServiceList, {});

  if (Array.isArray(data)) {
    data.unshift({
      serviceName: "本地服务",
      serviceCode: "",
      isLocal: true,
    });
  }

  return data;
};

const createBexService = async (form) => {
  await httpClient!.post(ApiList.bexServiceCreate, form);
};

const updateBexService = async (form) => {
  await httpClient!.post(ApiList.bexServiceUpdate, form);
};

const deleteBexService = async (form) => {
  await httpClient!.post(ApiList.bexServiceDelete, form);
};

export {
  queryBexServiceList,
  createBexService,
  updateBexService,
  deleteBexService,
};
