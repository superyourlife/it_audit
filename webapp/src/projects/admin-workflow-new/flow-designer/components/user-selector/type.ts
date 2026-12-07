export type LIST_TYPE = "pageList" | "tree";

export type Tab = {
  label: string;
  name: string;
  listType: LIST_TYPE;
  itemIcon?: any;
  remote?: boolean;
};

export type UserSelectorValueItem = {
  id: string;
  name: string;
  groupType: string;
};
