// 页面发布状态映射
export const PUBLISH_STATUS_MAP = {
  NOT_DEPLOYED: "未发布",
  DEPLOYED: "已发布",
  MODIFIED: "已修改，待发布",
};

// 页面发布状态枚举
export enum PUBLISH_STATUS {
  "NOT_DEPLOYED" = "NOT_DEPLOYED",
  "DEPLOYED" = "DEPLOYED",
  "MODIFIED" = "MODIFIED",
}

export const DEPLOY_STATUS = {
  NOT_DEPLOYED: "NOT_DEPLOYED",
  DEPLOYED: "DEPLOYED",
  MODIFIED: "MODIFIED",
};

export const FORM_TYPE = {
  FROM: "FROM",
  // "FORM": "FROM",
  URL: "URL",
};

export const STATUS_LIST = {
  NOT_DEPLOYED: {
    text: "未发布",
    type: "primary",
  },
  DEPLOYED: {
    text: "已发布",
    type: "success",
  },
  MODIFIED: {
    text: "已修改，待发布",
    type: "primary",
  },
};

export const FORM_TYPE_OPTIONS = [
  {
    value: "FROM",
    label: "低码表单",
  },
  {
    value: "URL",
    label: "URL表单",
  },
];
