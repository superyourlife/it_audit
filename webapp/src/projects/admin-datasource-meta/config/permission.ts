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
  catalogue: {
    getCatalogue: "13400101", //元数据采集
    manualInput: "13400102", //手工录入
    del: "13400103",
    import: "13400104", // 导入
    export: "13400105", // 导出
    edit: "13400106", //修改
  },
};

export default permission;
