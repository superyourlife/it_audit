-- 机构风险详情页改造：11-17 口径调整，更新 9 项指标的计算方式说明（CALC_DESC）。
-- 对应《机构风险详情改造_开发注意事项》决策 AE、AF：
--   AE：年报类“近 N 个月”（12、13、14、26、38 号）的终点改为报送年度 12 月，与跑批月份无关；
--       13 号按“大类/子类”多选写法识别专项审计，覆盖率 = 近三年全部专项记录覆盖的核心类别（合并去重）÷ 4。
--   AF：日志留存（21、22、33、34 号）填 -1 表示永久留存，该系统不计入求和；全部系统都是 -1 时为空值、不计入样本。
-- 只改说明文字，取值方式（处理器、数据类型）不变，不重置 VERIFY_STATUS。处理器逻辑随代码一起生效。
-- 已发布的模型版本是快照，需重新保存并发布模型版本（或重跑 docs/sql/phase2_dev_quick_setup_xuyz.sql）后详情页才显示新说明。

-- 12 信息技术管理工作专项审计频率
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '专项审计频率（次/年）= 近12个月内（审计覆盖时间范围 2010503 的终止月在近12个月内，以报送年度12月为终点、含当月，例如 2026 年报为 2026-01～2026-12，决策 AE）专项审计记录数 ÷ 1。专项审计记录：审计范围（2010502）任一选项含“专项审计”（如“专项审计/应急管理”），或只填了信息技术治理、信息技术合规与风险管理、信息技术安全管理、应急管理中的任意一项',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'IT_AUDIT_SPECIAL_COUNT_1Y' AND M.METRIC_USAGE = 1;

-- 13 近三年信息技术管理工作专项审计覆盖率
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '近三年专项审计覆盖率 = 近36个月内（按 2010503 终止月，以报送年度12月为终点、含当月，决策 AE）全部专项审计记录覆盖的核心类别（合并去重）数 ÷ 4 × 100%，核心类别为信息技术治理、信息技术合规与风险管理、信息技术安全管理、应急管理，“其他”及 4 类以外的取值不计入（决策 Y）。例：近三年三条审计的范围分别为“全面审计”“专项审计/信息技术治理、专项审计/应急管理、专项审计/其他”“专项审计/信息技术安全管理”，覆盖 3 类，覆盖率 75%',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'IT_AUDIT_SPECIAL_COVERAGE_3Y' AND M.METRIC_USAGE = 1;

-- 14 近三年外部全面审计次数
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '近三年外部全面审计次数 = 审计类型（2010501）= 外部审计 且 审计范围（2010502）任一选项含“全面审计”，并且 2010503 终止月在近36个月内（以报送年度12月为终点、含当月，决策 AE）的记录数',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'IT_AUDIT_EXTERNAL_FULL_3Y' AND M.METRIC_USAGE = 1;

-- 21 业务日志留存时间
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '机构值 = 全部重要信息系统业务日志留存时间（1060501，单位月）之和（决策 C）；填 -1 表示永久留存，该系统不计入求和，全部系统均为 -1 时按空值处理、不计入样本（决策 AF）；单机构显示总和及其全行业百分位，多机构按当前筛选范围各机构总和的四分位数分 4 档（决策 M、N）',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'SYS_BIZ_LOG_RETENTION' AND M.METRIC_USAGE = 1;

-- 22 系统日志留存时间
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '机构值 = 全部重要信息系统系统日志留存时间（1060502，单位月）之和（决策 C）；填 -1 表示永久留存，该系统不计入求和，全部系统均为 -1 时按空值处理、不计入样本（决策 AF）；单机构显示总和及其全行业百分位，多机构按当前筛选范围各机构总和的四分位数分 4 档（决策 M、N）',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'SYS_SYSTEM_LOG_RETENTION' AND M.METRIC_USAGE = 1;

-- 26 近两年应急演练重要信息系统覆盖率
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '近两年应急演练覆盖率 = 近24个月内（以报送年度12月为终点，含当月，例如 2026 年报为 2025-01～2026-12，决策 AE）至少进行过一次应急演练的重要信息系统数量 ÷ 重要信息系统总数 × 100%；演练通过关联行归属到所属系统',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'SYS_DRILL_COVERAGE_2Y' AND M.METRIC_USAGE = 1;

-- 33 业务日志留存时间
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '机构值 = 全部重要信息系统业务日志留存时间（1060501，单位月）之和（决策 C）；填 -1 表示永久留存，该系统不计入求和，全部系统均为 -1 时按空值处理、不计入样本（决策 AF）；单机构显示总和及其全行业百分位，多机构按当前筛选范围各机构总和的四分位数分 4 档（决策 M、N）。只对关基机构计算，非关基机构按空值处理（决策 9）；关基机构的全部重要信息系统都算关基系统（决策 29）',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'CI_SYS_BIZ_LOG_RETENTION' AND M.METRIC_USAGE = 1;

-- 34 系统日志留存时间
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '机构值 = 全部重要信息系统系统日志留存时间（1060502，单位月）之和（决策 C）；填 -1 表示永久留存，该系统不计入求和，全部系统均为 -1 时按空值处理、不计入样本（决策 AF）；单机构显示总和及其全行业百分位，多机构按当前筛选范围各机构总和的四分位数分 4 档（决策 M、N）。只对关基机构计算，非关基机构按空值处理（决策 9）；关基机构的全部重要信息系统都算关基系统（决策 29）',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'CI_SYS_SYSTEM_LOG_RETENTION' AND M.METRIC_USAGE = 1;

-- 38 近两年应急演练关基重要信息系统覆盖率
UPDATE TB_M_TR_METRIC M
SET M.CALC_DESC = '近两年应急演练覆盖率 = 近24个月内（以报送年度12月为终点，含当月，例如 2026 年报为 2025-01～2026-12，决策 AE）至少进行过一次应急演练的关基重要信息系统数量 ÷ 关基重要信息系统总数 × 100%；演练通过关联行归属到所属系统。只对关基机构计算，非关基机构按空值处理（决策 9）；关基机构的全部重要信息系统都算关基系统（决策 29）',
    M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP,
    M.REVISION = M.REVISION + 1
WHERE M.METRIC_CODE = 'CI_SYS_DRILL_COVERAGE_2Y' AND M.METRIC_USAGE = 1;
