/*****************************************************************************
 * Copyright (C) 1998-至今, SHENZHEN KINGDOM Co., Ltd.
 *
 * 文 件 名：const.js
 * 模块名称：全局常量定义
 * 功能说明：
 * 作   者：
 * 创建日期：2018-08-07
 * 版 本 号：1.0
 * 修改历史：
 * 修改日期                      姓名                    内容
 * ---------------------------------------------------------------------------
 * ****************************************************************************/
import { usePageContext } from "@szkingdom.koca/template/hooks";
import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";

// 框架页面页边距 css变量 $content-margin
const FRAME_PADDING = 0;
const CONTAINER_PADDING = 0;

// 框架栏高度 css变量 $topbar-height + $tabnav-height
// const FRAME_BAR_HEIGHT = Number(style.topbarHeight.replace("px", "")) + Number(style.tabnavHeight.replace("px", ""));
const FRAME_BAR_HEIGHT = 0;
/**
 * 屏幕高度
 * @returns {number}
 */
export function SCREEN_HEIGHT(): number {
  // console.log(usePageContext());
  const contentHeight = usePageContext()?.contentHeight?.value;
  if (!contentHeight) {
    // console.error("screen height is undefined");
    return document.documentElement.clientHeight;
  } else {
    //兼容 额外padding
    const height = contentHeight - CONTAINER_PADDING;
    return height;
  }
}
/**
 * 判断是否是IE浏览器
 */
export function isIE() {
  const _window: any = window;
  return !!_window.ActiveXObject || "ActiveXObject" in _window;
}
/**
 * 页面内容高度
 * @returns {number}
 * @constructor
 */
export function CONTENT_HEIGHT(): number {
  const contentHeight = usePageContext()?.contentHeight?.value;
  // const { contentHeight } = usePageContext();
  const frameNavHeight = contentHeight ? 0 : FRAME_BAR_HEIGHT;
  return SCREEN_HEIGHT() - FRAME_PADDING * 2 - (isIE() ? 0 : frameNavHeight);
}

/**
 * 页面内容宽度
 * @returns {number}
 * @constructor
 */
export function CONTENT_WIDTH(): number {
  // 框架菜单展开时的宽度 css变量 $sidebar-width
  const FRAME_MENU_OPEN_WIDTH = 200;
  const contentWidth = usePageContext()?.contentWidth?.value;
  const { getMixSider } = useAppStoreWithOut();

  // 框架菜单折叠后的宽度 $sidebar-collapsed-width
  const FRAME_MENU_CLOSE_WIDTH = 60;
  let frameContentWidth = 0;
  if (!contentWidth) {
    // console.error("screen width is undefined");
    frameContentWidth =
      document.documentElement.clientWidth -
      (getMixSider.openMenu ? FRAME_MENU_OPEN_WIDTH : FRAME_MENU_CLOSE_WIDTH);
  } else {
    frameContentWidth = contentWidth;
  }
  return frameContentWidth - FRAME_PADDING * 2;
}

// 系统页面常量定义
export const SYS_PAGE_CONST = {
  // 常用样式定义
  STYLE: {
    // 常用按钮默认属性
    BTN_SIZE: "mini", // 按钮大小

    BTN_ADD_TEXT: "新增",
    BTN_ADD_TYPE: "primary",
    BTN_ADD_ICON: "el-icon-plus",

    BTN_UPD_TEXT: "修改",
    BTN_UPD_TYPE: "primary",
    BTN_UPD_ICON: "el-icon-edit",

    BTN_DEL_TEXT: "删除",
    BTN_DEL_TYPE: "danger",
    BTN_DEL_ICON: "el-icon-delete",

    BTN_ADD_CIRCLE_TEXT: "新建",
    BTN_ADD_CIRCLE_TYPE: "primary",
    BTN_ADD_CIRCLE_ICON: "el-icon-circle-plus-outline",

    BTN_UPD_CIRCLE_TEXT: "修改",
    BTN_UPD_CIRCLE_TYPE: "primary",
    BTN_UPD_CIRCLE_ICON: "sale-icon-editcircle",

    BTN_DEL_CIRCLE_TEXT: "删除",
    BTN_DEL_CIRCLE_TYPE: "danger",
    BTN_DEL_CIRCLE_ICON: "kui-icon-delete",

    BTN_REFRESH_TEXT: "刷新",
    BTN_REFRESH_TYPE: "primary",
    BTN_REFRESH_ICON: "el-icon-refresh",

    BTN_BROW_TEXT: "浏览",
    BTN_BROW_TYPE: "primary",
    BTN_BROW_ICON: "preview",

    BTN_COPY_TEXT: "复制",
    BTN_COPY_TYPE: "primary",
    BTN_COPY_ICON: "copy",

    BTN_RELEASE_TEXT: "发布",
    BTN_RELEASE_TYPE: "primary",
    BTN_RELEASE_ICON: "el-icon-position",

    BTN_ADVANCEQRY_TEXT: "更多",
    BTN_ADVANCEQRY_TYPE: "primary",
    BTN_ADVANCEQRY_ICON: "more",

    BTN_IMP_TEXT: "导入",
    BTN_IMP_TYPE: "primary",
    BTN_IMP_ICON: "el-icon-download",

    BTN_EXP_TEXT: "导出",
    BTN_EXP_TYPE: "primary",
    BTN_EXP_ICON: "export",

    BTN_QRY_TEXT: "查询",
    BTN_QRY_TYPE: "primary",
    BTN_QRY_ICON: "el-icon-search",

    BTN_PRT_TEXT: "打印",
    BTN_PRT_TYPE: "primary",
    BTN_PRT_ICON: "print",

    BTN_BACK_TEXT: "返回",
    BTN_BACK_TYPE: null,
    BTN_BACK_ICON: "el-icon-back",

    BTN_CANCEL_TEXT: "取消",
    BTN_CANCEL_TYPE: null,
    BTN_CANCEL_ICON: "el-icon-refresh-left",

    BTN_RESET_TEXT: "重置",
    BTN_RESET_TYPE: null,
    BTN_RESET_ICON: "el-icon-refresh-left",

    BTN_SUBMIT_TEXT: "提交",
    BTN_SUBMIT_TYPE: "primary",
    BTN_SUBMIT_ICON: "el-icon-check",

    BTN_CONFIRM_TEXT: "确定",
    BTN_CONFIRM_TYPE: "primary",
    BTN_CONFIRM_ICON: "el-icon-check",

    BTN_SAVE_TEXT: "保存",
    BTN_SAVE_TYPE: "primary",
    BTN_SAVE_ICON: "el-icon-check",

    BTN_RIGHT_TEXT: "权限",
    BTN_RIGHT_TYPE: "primary",
    BTN_RIGHT_ICON: "right",

    BTN_VIEW_TEXT: "查看",
    BTN_VIEW_TYPE: "primary",
    BTN_VIEW_ICON: "el-icon-tickets",

    // BTN_RELEASE_TEXT: "发布",
    // BTN_RELEASE_TYPE: "primary",
    // BTN_RELEASE_ICON: "el-icon-position",

    BTN_TURN_TEXT: "切换",
    BTN_TURN_TYPE: "primary",
    BTN_TURN_ICON: "el-icon-sort",

    BTN_QUESTION_TEXT: "说明",
    BTN_QUESTION_TYPE: "primary",
    BTN_QUESTION_ICON: "el-icon-question",

    BTN_PASS_TEXT: "复核通过",
    BTN_PASS_TYPE: "primary",
    BTN_PASS_ICON: "el-icon-check",

    BTN_NOPASS_TEXT: "复核驳回", // 复核不通过
    BTN_NOPASS_TYPE: "primary",
    BTN_NOPASS_ICON: "el-icon-close",

    BTN_UPLOAD_TEXT: "上传",
    BTN_UPLOAD_TYPE: "primary",
    BTN_UPLOAD_ICON: "el-icon-upload",

    // 搜索条件控件大小
    SEARCH_FIELD_SIZE: "mini",
    // 表格大小样式 large、small 默认default
    TABLE_SIZE: "mini",
    // 分页工具条大小样式
    PAGE_TOOLBAR_SIZE: "default",
  },
  // 常用数据
  DATA: {
    // 页面容器container内边距
    PAGE_CONTAINER_PADDING: 24,

    // 分页工具条默认值
    PAGE_TOOLBAR_DEFAULT_SIZE: 20,
    PAGE_TOOLBAR_SIZE_OPTS: [10, 20, 50, 100],

    // 栅格统一宽度
    ROW_GUTTER: 20,

    // 左侧树统一宽度
    LEFT_TREE_WIDTH: 300,
    //表单项统一长度
    FORM_ITEM_WIDTH: 600,
    //表单文本框长度
    TEXT_AREA_WIDTH: 1000,

    // ETL 弹窗KaceDialog内容padding
    DIALOG_CONTENT_PADDING: 10,
    // 任务管理-文件批次号
    BATCHNUMBER: "batchNumber",
    // 任务管理-业务日期列
    BUSINESSDATE: "businessDate",
  },
  // 表格操作列按钮图标
  TABLE: {
    // 新增
    ADD_TEXT: "新增",
    ADD_TYPE: "text",
    ADD_ICON: "kui-icon-plus",

    // 新增
    UPD_TEXT: "datasourceMeta.common.actionUpdate",
    UPD_TYPE: "text",
    UPD_ICON: "kui-icon-edit",

    // 删除
    DEL_TEXT: "删除",
    DEL_TYPE: "text",
    DEL_ICON: "kui-icon-delete",

    // 日志
    LOG_TEXT: "日志",
    LOG_TYPE: "text",
    LOG_ICON: "kui-icon-task",

    // 表格操作栏位置:"left/right"
    FIXED: "left",
  },
};

/**
 * @description: 按钮通用属性key
 */
export enum BtnPropsEnum {
  TEXT = "label",
  TYPE = "type",
  ICON = "icon",
}

/**
 * @description: 常用按钮属性的对应key值
 */
export enum PropsKeyEnum {
  CONFIG = "config",
  DEFAULT = "*",
  ADD = "add",
  UPD = "upd",
  DEL = "dle",
  ADD_ICON = "add_icon",
  UPD_ICON = "UPD",
  DEL_ICON = "DEL",

  IMP = "imp",
  QRY = "qry",
  RELEASE = "release",
  BACK = "back",
  CANCEL = "cancel",
  RESET = "reset",
  SUBMIT = "submit",
  CONFIRM = "confirm",
  SAVE = "save",
  PASS = "pass",
  NOPASS = "nopass",
  UPLOAD = "upload",
}

//按钮常用属性
const CONST_PROPS: Map<
  PropsKeyEnum,
  Record<BtnPropsEnum | string, any>
> = new Map([
  [
    PropsKeyEnum.CONFIG,
    {
      BTN_SIZE: "mini", // 按钮大小
      // 搜索条件控件大小
      SEARCH_FIELD_SIZE: "mini",
      // 表格大小样式 large、small 默认default
      TABLE_SIZE: "mini",
      // 分页工具条大小样式
      PAGE_TOOLBAR_SIZE: "default",
      // 分页工具条默认值
      PAGE_TOOLBAR_DEFAULT_SIZE: 20,
      // 分页选项列表默认值
      PAGE_TOOLBAR_SIZE_OPTS: [10, 20, 50, 100],
    },
  ],
  [
    PropsKeyEnum.DEFAULT,
    {
      [BtnPropsEnum.TEXT]: "",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "",
    },
  ],
  [
    PropsKeyEnum.ADD,
    {
      [BtnPropsEnum.TEXT]: "新建",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-plus",
    },
  ],
  [
    PropsKeyEnum.UPD,
    {
      [BtnPropsEnum.TEXT]: "修改",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-edit",
    },
  ],
  [
    PropsKeyEnum.DEL,
    {
      [BtnPropsEnum.TEXT]: "删除",
      [BtnPropsEnum.TYPE]: "danger",
      [BtnPropsEnum.ICON]: "el-icon-delete",
    },
  ],
  [
    PropsKeyEnum.ADD_ICON,
    {
      [BtnPropsEnum.TEXT]: "图标新建",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-circle-plus-outline",
    },
  ],
  [
    PropsKeyEnum.UPD_ICON,
    {
      [BtnPropsEnum.TEXT]: "图标修改",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-edit",
    },
  ],
  [
    PropsKeyEnum.DEL_ICON,
    {
      [BtnPropsEnum.TEXT]: "图标删除",
      [BtnPropsEnum.TYPE]: "danger",
      [BtnPropsEnum.ICON]: "kui-icon-circle-minus",
    },
  ],
  [
    PropsKeyEnum.IMP,
    {
      [BtnPropsEnum.TEXT]: "导入",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "kui-icon-download",
    },
  ],
  [
    PropsKeyEnum.QRY,
    {
      [BtnPropsEnum.TEXT]: "查询",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "kui-icon-search",
    },
  ],
  [
    PropsKeyEnum.RELEASE,
    {
      [BtnPropsEnum.TEXT]: "发布",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-position",
    },
  ],
  [
    PropsKeyEnum.BACK,
    {
      [BtnPropsEnum.TEXT]: "返回",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-back",
    },
  ],
  [
    PropsKeyEnum.CANCEL,
    {
      [BtnPropsEnum.TEXT]: "取消",
      [BtnPropsEnum.TYPE]: null,
      [BtnPropsEnum.ICON]: "el-icon-refresh-left",
    },
  ],
  [
    PropsKeyEnum.RESET,
    {
      [BtnPropsEnum.TEXT]: "重置",
      [BtnPropsEnum.TYPE]: null,
      [BtnPropsEnum.ICON]: "el-icon-refresh-left",
    },
  ],
  [
    PropsKeyEnum.SUBMIT,
    {
      [BtnPropsEnum.TEXT]: "提交",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-check",
    },
  ],
  [
    PropsKeyEnum.CONFIRM,
    {
      [BtnPropsEnum.TEXT]: "确定",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-check",
    },
  ],
  [
    PropsKeyEnum.SAVE,
    {
      [BtnPropsEnum.TEXT]: "保存",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-check",
    },
  ],
  [
    PropsKeyEnum.PASS,
    {
      [BtnPropsEnum.TEXT]: "复核通过",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-check",
    },
  ],
  [
    PropsKeyEnum.NOPASS,
    {
      [BtnPropsEnum.TEXT]: "复核不通过",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-close",
    },
  ],
  [
    PropsKeyEnum.UPLOAD,
    {
      [BtnPropsEnum.TEXT]: "上传",
      [BtnPropsEnum.TYPE]: "primary",
      [BtnPropsEnum.ICON]: "el-icon-upload",
    },
  ],
]);

/**
 * @description: 获取常量属性
 * @param {PropsKeyEnum} key
 * @param {*} extProps 扩展属性，可覆盖之前存在属性
 * @returns {*}
 */
export const GET_CONST_PROPS = (key: PropsKeyEnum, extProps = {}) => {
  if (CONST_PROPS.has(key)) {
    return { ...CONST_PROPS.get(key), ...extProps };
  } else {
    console.warn("未找到关键词【%s】，请检查入参！", key);
    return CONST_PROPS.get(PropsKeyEnum.DEFAULT);
  }
};
