import { roleIcon } from "/@/projects/admin-workflow-new/assets/icons";

export const PAGE_SIZE = 50;

export const TABS_CONFIG = {
  u: {
    icon: "kui-icon-group",
  },
  r: {
    icon: "kui-icon-people",
    itemIcon: roleIcon,
  },
  o: {
    icon: "kui-icon-office-building",
  },
};

export const LATEST_TAB_NAME = "__latest__";

export const LATEST_TAB = {
  name: "最近",
  id: LATEST_TAB_NAME,
  listType: "pageList",
  icon: "kui-icon-time",
};

export const DEFAULT_TABS = [
  {
    name: "最近",
    id: "latest",
    listType: "pageList",
  },
  {
    name: "用户",
    id: "u",
    listType: "pageList",
  },
  {
    name: "角色",
    id: "r",
    listType: "pageList",
    itemIcon: roleIcon,
  },
  {
    name: "组织机构",
    id: "o",
    listType: "tree",
  },
];

export const STORAGE_KEY = Symbol("userSelector");
