/*
 * @Author: liubiao
 * @Description: 按钮权限
 * @Date: 2022-12-05 11:04:12
 * @LastEditors: Please set LastEditors
 */
"use strict";

/**
 * Button right define.
 * name: Recommended are capital letters with hyphens.
 * menuId: only numbers are allowed.
 * @type {{name: menuId}}
 */
const permission = {
  dataDriven: {
    reset: "13300101", // 重置
    save: "13300102", //保存
    del: "13300103", //删除
  },
  dataSourceMent: {
    add: "13300301", //新增
    del: "13300302", //删除
    test: "13300303", // 测试链接
    save: "13300304", //保存
  },
  application: {
    add: "13300201",
    edit: "13300202",
    del: "13300203",
    moveUp: "13300204",
    moveDown: "13300205",
  },
  sourceTagManege: {
    add: "13300401",
    edit: "13300402",
    del: "13300403",
  },
};

export default permission;
