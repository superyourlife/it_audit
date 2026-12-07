import { MockMethod } from "vite-plugin-mock";

import { resultSuccess } from "../_util";

const fakerRes = [
  {
    favoriteFlag: "0",
    children: [
      {
        favoriteFlag: "1",
        children: [],
        menuId: "101009",
        menuStatus: "0",
        menuType: "0",
        menuName: "机构信息管理",
        menuUrl: "/admin-basic/views/user/OrgInfoManager.vue",
        parentMenu: "101010",
        prevMenu: "101011",
        menuIcon: "",
        loadType: "0",
        rightFlag: "",
        remark: "机构信息管理",
        permissionAlias: "",
      },
    ],
    menuId: "101010",
    menuStatus: "0",
    menuType: "0",
    menuName: "人员管理",
    menuUrl: "",
    parentMenu: "",
    prevMenu: "",
    menuIcon: "kui-icon-member",
    loadType: "0",
    rightFlag: "",
    remark: "",
    permissionAlias: "",
  },
];

export default [
  {
    url: "/api/admin/favorite/query",
    timeout: 1000,
    method: "post",
    response: () => {
      return resultSuccess(fakerRes);
    },
  },
] as MockMethod[];
