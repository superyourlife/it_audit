import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

const querySystemParamList = async () => {
  const { data } = await httpClient!.post(ApiList.paramList, {});

  return data;
};

const scanCustomParams = async (form) => {
  const { data } = await httpClient!.post(ApiList.paramScan, form);

  return data;
};

export { querySystemParamList, scanCustomParams };
