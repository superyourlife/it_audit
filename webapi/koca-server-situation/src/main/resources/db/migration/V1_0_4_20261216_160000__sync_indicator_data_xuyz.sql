-- 双网数据同步：指标明细 TSGZ_INDICATOR_DATA 加入同步（12-16 确认：监管角色会登录互联网查看，互联网落库加密）
-- 证联网、互联网两边都执行（人工执行），在 V1_0_3_20261215_160000__sync_tables_and_time_columns_xuyz.sql 之后。
-- 互联网加宽 INDICATOR_VALUE、REMARK 的语句在 docs/sql/双网同步_仅互联网执行_xuyz.sql，已有，不用另加。
--
-- 这张表只在审核通过时“先删后插”，没有原地修改的 SQL，插入时显式写了当前时间，所以不改成 ON UPDATE，
-- 只把历史空值补齐、加增量读取用的索引。

UPDATE TSGZ_INDICATOR_DATA SET UPDATED_AT = COALESCE(CREATED_AT, CURRENT_TIMESTAMP) WHERE UPDATED_AT IS NULL;

CREATE INDEX IDX_SYNC_TSGZ_INDICATOR_DATA ON TSGZ_INDICATOR_DATA (UPDATED_AT, ID);
