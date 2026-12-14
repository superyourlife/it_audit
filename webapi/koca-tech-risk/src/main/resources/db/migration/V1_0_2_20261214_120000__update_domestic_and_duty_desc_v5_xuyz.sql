-- 第 5 版填报结构（2026-12-09 交接文档）及 12-14 用户确认的口径：只更新计算方式说明，指标编码、公式、处理器不变。
-- 1. 是否指定数据管理责任部门：按填报字典的“数据管理”匹配（推翻决策 P 的“数据治理”）。
-- 2. 网络安全产品国产化率：供应商命中国产供应商名单即为国产，选“其他”时读“是否国产”（推翻决策 K）。
-- 3. 云平台国产化率（机构 YPT_GC_R、整体 OV_CLOUD_GC_RATIO）：1060415 已移除，改按云平台表 1120200 的服务商 1120203 判断，
--    选“其他”时读 1120205。
-- 4. 商用密码应用安全评估比例：2010202 改为进度字典，两个完成进度算已评估。
-- 幂等：只做 UPDATE，可重复执行。

UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '任一部门职责类型（1020402，多选按选项拆分）＝“数据管理”即为“是”，否则为“否”；没有填报职责类型时为空值。',
    M.MODIFIED_USER_NO = 'SYSTEM', M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'DATA_DUTY_DEPT_DESIGNATED' AND M.METRIC_USAGE = 1;

UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '8 类网络安全产品（1120501、1120504 … 1120522）中国产产品数 ÷ 填了产品类型的产品数 ×100%。供应商（1120502、1120505 … 1120523）在国产供应商名单内即为国产；供应商选“其他”时看同一产品的“是否国产”（1120525～1120532）。分母为 0 时为空值。',
    M.MODIFIED_USER_NO = 'SYSTEM', M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'SEC_PRODUCT_GC_RATIO' AND M.METRIC_USAGE = 1;

UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '国产云平台数 ÷ 云平台数 ×100%。云平台取云平台表（1120200）中名称（1120201）不为“无”的记录，同名只算一次；信息技术服务商（1120203）在国产云服务商名单内即为国产，选“其他”时看“是否国产”（1120205）。没有云平台时为空值。',
    M.MODIFIED_USER_NO = 'SYSTEM', M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'YPT_GC_R' AND M.METRIC_USAGE = 1;

UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '∑国产云平台数 ÷ ∑云平台数 ×100%。每家机构取云平台表（1120200）中名称（1120201）不为“无”的记录，机构内同名只算一次；信息技术服务商（1120203）在国产云服务商名单内即为国产，选“其他”时看“是否国产”（1120205）。',
    M.MODIFIED_USER_NO = 'SYSTEM', M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'OV_CLOUD_GC_RATIO' AND M.METRIC_USAGE = 2;

UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '已完成商用密码应用安全评估的等保三级及以上系统数 ÷ 等保三级及以上系统数（填了 2010201 的密评记录）×100%。开展情况（2010202）为“完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告”或“将评估报告报密码局备案”算已完成（旧数据“是”也算）。分母为 0 时为空值。',
    M.MODIFIED_USER_NO = 'SYSTEM', M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'CRYPTO_ASSESSED_RATIO' AND M.METRIC_USAGE = 1;
