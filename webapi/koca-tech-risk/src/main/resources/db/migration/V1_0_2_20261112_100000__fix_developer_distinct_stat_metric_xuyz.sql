-- 机构风险详情页改造：§8 X，统计指标“行业重要信息系统开发商数量”改为按开发商名称跨机构去重。
-- 原配置是“引用评分指标 + DISTINCT_COUNT”：引用评分指标只允许 SUM / MAX / MIN / MEDIAN，
-- 已发布版本 1554804982950268975 复制出的草稿都过不了校验；而且 DISTINCT_COUNT 是“各机构去重数相加”，
-- 同一开发商服务多家机构会被重复计数。
-- 改为统计处理器 annualSystemDeveloperDistinctStatHandler（度量类型 DISTINCT_SET），模型里聚合方式选 UNION_DISTINCT。
-- 可重复执行：每条语句都按当前值判断。

-- 1. 指标主档：取值来源改为统计处理器，去掉对评分指标的引用；需要重新试算。
UPDATE TB_M_TR_METRIC
SET STAT_SOURCE_TYPE = 'STAT_HANDLER',
    STAT_HANDLER_CODE = 'annualSystemDeveloperDistinctStatHandler',
    REF_SCORE_METRIC_ID = NULL,
    VERIFY_STATUS = 'PENDING',
    MODIFIED_USER_NO = 'SYSTEM',
    GMT_MODIFIED = CURRENT_TIMESTAMP,
    REVISION = REVISION + 1
WHERE METRIC_CODE = '1060109_DISCOUNT_P'
  AND METRIC_USAGE = 2
  AND (STAT_HANDLER_CODE IS NULL OR STAT_HANDLER_CODE <> 'annualSystemDeveloperDistinctStatHandler');

-- 2. 草稿版本里如果还留着这条统计指标，聚合方式同步改为 UNION_DISTINCT。
--    取值来源和处理器在保存草稿时会从主档重新固化，这里只改聚合方式（它来自模型配置，不来自主档）。
--    已发布、启用、归档的版本是快照，不改。
UPDATE TB_M_TR_MODEL_METRIC MM
JOIN TB_M_TR_MODEL_VER V ON V.ID = MM.VERSION_ID AND V.VERSION_STATE = 'DRAFT'
JOIN TB_M_TR_METRIC M ON M.ID = MM.METRIC_ID AND M.METRIC_CODE = '1060109_DISCOUNT_P'
SET MM.STAT_AGG_TYPE = 'UNION_DISTINCT'
WHERE MM.METRIC_USAGE = 2
  AND (MM.STAT_AGG_TYPE IS NULL OR MM.STAT_AGG_TYPE <> 'UNION_DISTINCT');

-- 3. 结果表字段注释补上新的聚合方式（只改注释，不改长度：UNION_DISTINCT 为 14 个字符，列宽 20）。
ALTER TABLE TB_M_TR_RUN_STAT_RESULT
    MODIFY COLUMN AGGREGATION_TYPE VARCHAR(20) NOT NULL
    COMMENT '聚合方式：SUM-求和、MAX-最大值、MIN-最小值、MEDIAN-中位数、AVERAGE-数平均、WEIGHTED_AVERAGE-大基数平均、MATCH_COUNT-匹配计数、RATIO-比例、DISTINCT_COUNT-各机构去重数累加、UNION_DISTINCT-跨机构合并去重计数';
