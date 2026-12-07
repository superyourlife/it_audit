import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

const querySubjectTree = async () => {
  const { data } = await httpClient!.post(ApiList.groupTree, {});

  return data;
};

const createGroup = async (form) => {
  await httpClient!.post(ApiList.groupCreate, form);
};

const updateGroup = async (form) => {
  await httpClient!.post(ApiList.groupUpdate, form);
};

const moveGroup = async (form) => {
  await httpClient!.post(ApiList.groupMove, form);
};

const deleteGroup = async (form) => {
  await httpClient!.post(ApiList.groupDelete, form);
};

export { querySubjectTree, createGroup, updateGroup, moveGroup, deleteGroup };
