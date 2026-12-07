import { RibbonPosition, RibbonStartGroup } from "@univerjs/ui";

/**
 * 扩展顶部标签区域类型
 */
export const ExtendRibbonPosition = {
  ...RibbonPosition,
  PAGE: "ribbon.page",
  PREVIEW: "ribbon.preview",
  SETTING: "ribbon.setting",
};

/**
 * 扩展顶部【开始】标签分组类型
 */
export const ExtendRibbonStartGroup = {
  ...RibbonStartGroup,
  COMMON_USED: "ribbon.extendStart.commonUsed",
  CELL: "ribbon.extendStart.cell",
  ROW_COL: "ribbon.extendStart.rc",
};
