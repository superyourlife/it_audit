export enum INTERNAL_COMPONENT_TYPE {
  messageList = "messageList",
  modelSelector = "modelSelector",
  uploadFile = "uploadFile",
  deepThink = "deepThink",
  form = "form",
  history = "history",
}

export type ALL_COMPONENT_TYPES = INTERNAL_COMPONENT_TYPE | string;
