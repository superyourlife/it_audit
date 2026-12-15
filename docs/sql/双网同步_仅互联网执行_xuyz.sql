-- 双网数据同步：只在互联网执行（人工执行，在 V1_0_3_20261215_160000__sync_tables_and_time_columns_xuyz.sql 之后、
-- 打开 crypto.storage.enabled 和 crypto.storage.migrate-existing 之前）。
--
-- 互联网的填报内容落库加密（SM4-GCM），密文格式 v1:Base64(IV):Base64(密文):Base64(校验值)，
-- 长度约为明文 UTF-8 字节数的 4/3 再加 45 个字符。
-- 年度、实时填报记录的内容字段是 mediumtext，不用改；指标明细的两个 varchar 字段按最坏情况（全中文）放大：
--   INDICATOR_VALUE 512 字符 → 1536 字节 → 密文约 2093 字符，改为 2200
--   REMARK          256 字符 →  768 字节 → 密文约 1069 字符，改为 1100
-- （设计文档早先写的“扩到 1024”不够，以这里为准。）

ALTER TABLE TSGZ_INDICATOR_DATA MODIFY COLUMN INDICATOR_VALUE VARCHAR(2200) COMMENT '指标值（互联网存密文）';
ALTER TABLE TSGZ_INDICATOR_DATA MODIFY COLUMN REMARK VARCHAR(1100) COMMENT '备注（互联网存密文）';
