/**
 * 操作类型
 */
import { useI18n } from "@szkingdom.koca/template/hooks";
const { t } = useI18n();

export enum ActionEnum {
  ADD = "A", // 增加
  UPDATE = "U", // 修改
  COPY = "C", // 复制
  DELETE = "D", // 删除
  REVIEW = "R", // 复核
  REVIEW_VIEW = "RV", // 复核查看
  REVIEW_EDIT = "RE", // 复核编辑
  VIEW = "V", // 查看
  PASS = "P", // 复核通过
  REFUSE = "N", // 复核不通过
  NUll = "", // 空值
}

export enum ActionMsg {
  A = t("datasourceMeta.common.actionCreate"), // 增加
  U = t("datasourceMeta.common.actionUpdate"), // 修改
  C = t("datasourceMeta.common.actionCopy"), // 复制
  D = t("datasourceMeta.common.actionDelete"), // 删除
  R = t("datasourceMeta.common.actionReview"), // 复核
  RV = t("datasourceMeta.common.actionReviewView"), // 复核查看
  RE = t("datasourceMeta.common.actionReviewEdit"), // 复核编辑
  V = t("datasourceMeta.common.actionView"), // 查看
  P = t("datasourceMeta.common.actionReviewPass"), // 复核通过
  N = t("datasourceMeta.common.actionReviewReject"), // 复核不通过
}
