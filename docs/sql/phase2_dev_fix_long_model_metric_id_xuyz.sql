-- =====================================================================================
-- 开发库专用：修复 phase2_dev_quick_setup_xuyz.sql（11-16 版）复制出的超长模型指标 ID
-- 作者：xuyz（Claude 生成）  日期：2026-11-17
--
-- !!! 只在开发库执行，不要放进 db/migration !!!
-- 现象：v4.11 跑批后“整体风险情况”没有汇总策略；批次 STAT_STATUS = FAILED，
--       STAT_ERROR_SUMMARY = Data truncation: Data too long for column 'MODEL_METRIC_ID'。
-- 原因：脚本复制生效版本时把模型指标 ID 写成“版本ID_原ID”（39 位），而 TB_M_TR_RUN_STAT /
--       TB_M_TR_RUN_STAT_RESULT 的 MODEL_METRIC_ID 是 VARCHAR(32)。统计结果写不进去，汇总策略快照和统计结果
--       在同一个事务里，一起回滚。评分表的这一列更宽，所以评分和机构风险详情页不受影响。
-- 修复：把该版本里超过 32 位的模型指标 ID 改成 'P2M' + MD5(原ID) 前 29 位（和修正后的脚本生成规则一致），
--       同步改评分规则和已跑批次的评分结果（机构风险详情页按 MODEL_METRIC_ID 关联快照，不改会对不上）。
-- 执行后重新提交一次批次即可；失败的那次批次统计不会补算。
-- =====================================================================================

SET @ver := 'DEVP220261117114933';   -- v4.11 的版本 ID

START TRANSACTION;

-- 1. 评分规则（RAW_ONLY 指标没有规则，影响的只是复制来的评分指标）
UPDATE TB_M_TR_SCORE_RULE R
  JOIN TB_M_TR_MODEL_METRIC MM ON MM.ID = R.MODEL_METRIC_ID
   SET R.MODEL_METRIC_ID = CONCAT('P2M', LEFT(MD5(MM.ID), 29))
 WHERE MM.VERSION_ID = @ver AND CHAR_LENGTH(MM.ID) > 32;

-- 2. 已跑批次的评分结果（v4.11 的批次）
UPDATE TB_M_TR_RUN_SCORE S
  JOIN TB_M_TR_MODEL_METRIC MM ON MM.ID = S.MODEL_METRIC_ID
   SET S.MODEL_METRIC_ID = CONCAT('P2M', LEFT(MD5(MM.ID), 29))
 WHERE MM.VERSION_ID = @ver AND CHAR_LENGTH(MM.ID) > 32;

-- 3. 模型指标本身（最后改主键）
UPDATE TB_M_TR_MODEL_METRIC
   SET ID = CONCAT('P2M', LEFT(MD5(ID), 29))
 WHERE VERSION_ID = @ver AND CHAR_LENGTH(ID) > 32;

COMMIT;

-- 检查：应为 0
SELECT COUNT(*) AS TOO_LONG FROM TB_M_TR_MODEL_METRIC WHERE VERSION_ID = @ver AND CHAR_LENGTH(ID) > 32;
-- 检查：评分规则都能关联到模型指标（应为 0）
SELECT COUNT(*) AS ORPHAN_RULES FROM TB_M_TR_SCORE_RULE R
 WHERE R.MODEL_METRIC_ID LIKE 'P2M%' AND NOT EXISTS (SELECT 1 FROM TB_M_TR_MODEL_METRIC M WHERE M.ID = R.MODEL_METRIC_ID);
