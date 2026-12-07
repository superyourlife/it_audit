-- 已部署环境在发布前执行；仅扩容备案平台字段，不修改认证平台字段。
-- 不自动合并/删除历史记录；历史分平台名单按新规则重新导入后合并。
ALTER TABLE TSGZ_APP_FILING ALTER COLUMN PLATFORM TYPE VARCHAR(100);
COMMENT ON COLUMN TSGZ_APP_FILING.PLATFORM IS '适用移动平台类型，多项以/分隔';
