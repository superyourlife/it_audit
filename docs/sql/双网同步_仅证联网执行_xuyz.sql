-- 双网数据同步：只在证联网执行（人工执行，在 V1_0_3_20261215_160000__sync_tables_and_time_columns_xuyz.sql 之后）。
-- 填报记录两边都可能新建，主键都是自增 ID。互联网沿用原来的序列（从现有最大值往后），
-- 证联网从 1 亿开始，两边新建的记录不会撞号。互联网的记录同步到证联网时带原 ID 写入。

ALTER TABLE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD AUTO_INCREMENT = 100000000;
ALTER TABLE TSGZ_REALTIME_INDICATOR_REPORT_RECORD AUTO_INCREMENT = 100000000;

-- 金仓如果不支持上面的写法，改用序列（序列名取自库结构导出）：
-- SELECT setval('koca_zzjs_data."TSGZ_ANNUAL_INDICATOR_REPORT_RECORD_ID_seq"', 100000000, false);
-- SELECT setval('koca_zzjs_data."TSGZ_REALTIME_INDICATOR_REPORT_RECORD_ID_seq"', 100000000, false);

-- 执行后检查：新插入一条测试记录，ID 应不小于 100000000（检查完删掉）。
