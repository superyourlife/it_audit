import { useBusinessApi } from "./business";
import { useCommApi } from "./comm";
import { useGlobalApi } from "./global";
import metaAll from "./meta-all";
import { usePageApi } from "./page";
import { useComponentApi } from "./useComponent";
import { useTemplateApi } from "./template";
import { useAPI as useCustomAPI } from "/@/projects/admin-workflow-new/config/form-designer-config/api";

enum FROM_ENUM {
  FORM = "form",
  TEMPLATE = "template",
  COMPONENT = "component",
}

export const useAPI = (from: FROM_ENUM = FROM_ENUM.FORM) => {
  const api = {
    ...useBusinessApi(),
    ...useCommApi(),
    ...useGlobalApi(),
    metaAll,
    ...usePageApi(),
    ...useCustomAPI(),
  };
  switch (from) {
    case FROM_ENUM.FORM:
      Object.assign(api, { ...usePageApi() });
      break;
    case FROM_ENUM.TEMPLATE:
      Object.assign(api, { ...useTemplateApi() });
      break;
    case FROM_ENUM.COMPONENT:
      Object.assign(api, { ...useComponentApi(), isComponent: true });
      break;
  }
  return api;
};
