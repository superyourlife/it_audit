import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

const queryBaseInfos = async () => {
  const { data } = await httpClient!.get(ApiList.subjectBaseinfo, {});

  return data;
};

const enableRowPermissions = async (form) => {
  const { data } = await httpClient!.post(ApiList.permEnable, form);

  return data;
};

const queryRowPermissions = async (id) => {
  const { data } = await httpClient!.get(ApiList.permQuery, {
    id,
  });

  return data;
};

const saveRowPermission = async (form) => {
  const { data } = await httpClient!.post(ApiList.permSave, form);

  return data;
};

const deleteRowPermission = async (id) => {
  const { data } = await httpClient!.post(ApiList.permDelete, {
    id,
  });

  return data;
};

const enableColumnPermissions = async (form) => {
  const { data } = await httpClient!.post(ApiList.colPermEnable, form);

  return data;
};

const queryColumnPermissions = async (id) => {
  const { data } = await httpClient!.get(ApiList.colPermQuery, {
    id,
  });

  return data;
};

const saveColumnPermission = async (form) => {
  const { data } = await httpClient!.post(ApiList.colPermSave, form);

  return data;
};

const deleteColumnPermission = async (id) => {
  const { data } = await httpClient!.post(ApiList.colPermDelete, {
    id,
  });

  return data;
};

export {
  queryBaseInfos,
  enableRowPermissions,
  queryRowPermissions,
  saveRowPermission,
  deleteRowPermission,
  enableColumnPermissions,
  queryColumnPermissions,
  saveColumnPermission,
  deleteColumnPermission,
};
