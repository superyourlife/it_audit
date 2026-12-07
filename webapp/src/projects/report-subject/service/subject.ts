import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./urls";

const queryDicts = async () => {
  const { data } = await httpClient!.post(ApiList.subjectDict);

  return data;
};

const queryCalciteFuntions = async () => {
  const { data } = await httpClient!.get(ApiList.functionList);

  return data;
};

const querySubjectDetail = async (id) => {
  const { data } = await httpClient!.post(ApiList.subjectDetail, { id });
  return data;
};

const previewSubject = async (form) => {
  const { data } = await httpClient!.post(ApiList.subjectPreview, form);

  return data;
};

const previewSubjectById = async (form) => {
  const { data } = await httpClient!.post(ApiList.subjectPreviewById, form);

  return data || { fields: [], rows: [], total: 0 };
};

const saveSubject = async (form) => {
  const { data } = await httpClient!.post(ApiList.subjectSave, form);
  return data;
};

const previewSql = async (form) => {
  const { data } = await httpClient!.post(ApiList.sqlPreview, form);

  return data;
};

const previewTable = async (form) => {
  const { data } = await httpClient!.post(ApiList.tablePreview, form);

  return data;
};

const previewProcedure = async (form) => {
  const { data } = await httpClient!.post(ApiList.procedurePreview, form);

  return data;
};

const previewBex = async (form) => {
  const { data } = await httpClient!.post(ApiList.bexPreview, form);

  return data;
};

const renameSubject = async (form) => {
  await httpClient!.post(ApiList.subjectRename, form);
};

const moveSubject = async (form) => {
  await httpClient!.post(ApiList.subjectMove, form);
};

const deleteSubject = async (form) => {
  await httpClient!.post(ApiList.subjectDelete, form);
};

const copySubject = async (form) => {
  await httpClient!.post(ApiList.sbujectCopy, form);
};

const updateCache = async (form) => {
  await httpClient!.post(ApiList.subjectCacheUpdate, form);
};

const cleanCache = async (id) => {
  await httpClient!.post(ApiList.subjectCacheClean, { id });
};

const queryAllParams = async (id) => {
  const { data } = await httpClient!.post(ApiList.subjectParamList, { id });

  return data;
};

const nl2sql = async (params) => {
  const { data } = await httpClient!.post(ApiList.nl2sql, params, {
    timeout: 60 * 1000,
  });

  return data;
};

export {
  queryDicts,
  queryCalciteFuntions,
  querySubjectDetail,
  saveSubject,
  renameSubject,
  moveSubject,
  deleteSubject,
  copySubject,
  previewSql,
  previewBex,
  previewProcedure,
  previewTable,
  previewSubject,
  previewSubjectById,
  updateCache,
  cleanCache,
  queryAllParams,
  nl2sql,
};
