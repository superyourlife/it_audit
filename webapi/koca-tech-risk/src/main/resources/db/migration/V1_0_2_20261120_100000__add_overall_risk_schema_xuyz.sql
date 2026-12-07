-- 整体风险情况（行业关键指标）改造：方案 B 的结构变更
-- 对应《整体风险情况改造_开发注意事项》§4.1；决策 B1、B5、B18。

-- 1. 统计明细落机构内容集合（JSON 数组），供查询时按任意范围重算跨机构去重类指标（UNION_DISTINCT、DISTINCT_COUNT）。
--    其他聚合方式的指标不写，避免明细表膨胀。历史批次为空，去重类指标在历史批次上按 0 个内容重算。
ALTER TABLE TB_M_TR_RUN_STAT
    ADD DISTINCT_VALUES TEXT NULL COMMENT '机构内去重内容集合（JSON数组），仅UNION_DISTINCT/DISTINCT_COUNT指标写入';

ALTER TABLE TB_M_TR_RUN_STAT
    MODIFY RESULT_STATUS VARCHAR(20) NOT NULL COMMENT '统计明细状态：SUCCESS-成功、FAILED-失败、NO_REPORT-无最新有效报送、EMPTY-空值或不适用（后两种不计入样本也不算失败）';

ALTER TABLE TB_M_TR_RUN_STAT_RESULT
    MODIFY RESULT_STATUS VARCHAR(20) NOT NULL COMMENT '汇总结果状态：SUCCESS、PARTIAL_SUCCESS、FAILED、EMPTY-范围内全部为空值或不适用';

-- 2. 模型版本指标快照新增指标描述：统计页签用作整体风险情况页的“统计值说明”。
ALTER TABLE TB_M_TR_MODEL_METRIC
    ADD METRIC_DESC VARCHAR(1000) NULL COMMENT '指标描述快照；统计页签指标用作整体风险情况页的统计值说明';
