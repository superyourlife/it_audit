-- 按 1125 指标表及已确认的业务口径更新计算方式。保存模型草稿时随主档复制到新版本。

UPDATE TB_M_TR_METRIC M
JOIN TB_M_TR_DOMAIN D ON D.ID = M.DOMAIN_ID AND D.DOMAIN_CODE = 'SECURITY_ORG'
JOIN (
    SELECT 'IT_GOV_COMMITTEE_IT_RATIO' AS METRIC_CODE, '信息技术治理委员会信息技术相关人员占比=委员会中信息技术相关人员人数 ÷ 委员会总人数 × 100%' AS CALC_DESC
    UNION ALL SELECT '1020203', '信息技术治理委员会会议次数=委员会会议次数'
    UNION ALL SELECT 'SEC_DUTY_DEPT_DESIGNATED', '任一部门的职责类型为安全，即视为已指定安全责任部门。'
    UNION ALL SELECT 'DATA_DUTY_DEPT_DESIGNATED', '任一部门的职责类型为数据治理，即视为已指定数据管理责任部门。'
    UNION ALL SELECT 'IT_STAFF_RATIO', 'IT人员占比=IT人员总人数 ÷ 公司正式员工总人数 × 100%'
    UNION ALL SELECT 'SEC_STAFF_RATIO', '网络安全人员占比=网络安全人员人数 ÷ IT人员总人数 × 100%'
    UNION ALL SELECT '1020107', '取面向公司全体员工的信息安全培训次数。'
    UNION ALL SELECT 'IT_OUTSOURCE_RATIO', 'IT常驻外包人员比例=IT常驻外包人员 ÷ （IT人员总人数 + IT常驻外包人员） × 100%'
    UNION ALL SELECT 'IT_INVEST_PROFIT_RATIO', '信息技术投入占净利润比例=年度信息技术投入总金额 ÷ 年度净利润 × 100%'
    UNION ALL SELECT 'IT_INVEST_REVENUE_RATIO', '信息技术投入占营业收入比例=年度信息技术投入总金额 ÷ 年度营业收入 × 100%'
    UNION ALL SELECT 'SEC_INVEST_IT_RATIO', '网络安全投入占信息技术投入比例=年度网络安全投入 ÷ 年度信息技术投入总金额 × 100%'
    UNION ALL SELECT 'IT_AUDIT_SPECIAL_COUNT_1Y', '信息技术管理工作专项审计频率（次/年）=近一年内（信息技术审计范围=专项审计）的记录数 ÷ 1'
    UNION ALL SELECT 'IT_AUDIT_SPECIAL_COVERAGE_3Y', '近三年内已被专项审计覆盖的核心事项类别数 / 4 ×100%，
其中，近三年内已被专项审计覆盖的核心事项类别数计算方式：获取信息技术审计范围=专项审计的所有审计记录，统计这些记录覆盖了专项审计的信息技术治理、信息技术合规与风险管理、信息技术安全管理、应急管理中的几个类别。'
    UNION ALL SELECT 'IT_AUDIT_EXTERNAL_FULL_3Y', '1.获取近三年所有外部全面审计记录={(信息技术审计类型=外部审计) ∧ (信息技术审计范围=全面审计)}的记录；
2.按审计覆盖范围终止月排序，统计终止月在近三年内的记录数。'
    UNION ALL SELECT 'SYS_OUTSOURCED_RATIO', '外购的重要信息系统比例 = 外购的重要信息系统数量 ÷ 所有的重要信息系统数量 ×100%，
其中外购的重要信息系统，是指开发模式=外购的重要信息系统'
    UNION ALL SELECT 'SYS_EMERGENCY_CHANGE_RATIO', '重要信息系统紧急变更占比 = 重要信息系统紧急变更总数 ÷ 重要信息系统变更总数 ×100%'
    UNION ALL SELECT 'SYS_CHANGE_SUCCESS_RATIO', '重要信息系统生产环境变更成功率 = 重要信息系统生产环境变更成功次数 ÷ 重要信息系统变更总数 ×100%'
    UNION ALL SELECT 'SYS_DR_RATIO', '具备同城or异地灾备的重要信息系统比例 = 具备同城or异地灾备的重要信息系统数量 ÷ 重要信息系统总数 × 100%，
其中具备同城or异地灾备的重要信息系统，是指系统所在同城灾备机房名称或系统所在异地灾备机房名称非空的重要信息系统'
    UNION ALL SELECT 'SYS_BACKUP_FREQ', '单机构展示样本系统中最低的填报频次，多机构按各频次统计系统数量。'
    UNION ALL SELECT 'SYS_BACKUP_VERIFY_FREQ', '单机构展示样本系统中最低的填报频次，多机构按各频次统计系统数量。'
    UNION ALL SELECT 'SYS_BIZ_LOG_RETENTION', '单机构展示最短留存时间，全部为永久留存时显示“永久留存”。多机构按各机构有效留存月数合计计算分位数，永久留存不计入月数。'
    UNION ALL SELECT 'SYS_SYSTEM_LOG_RETENTION', '单机构展示最短留存时间，全部为永久留存时显示“永久留存”。多机构按各机构有效留存月数合计计算分位数，永久留存不计入月数。'
    UNION ALL SELECT 'SYS_STRESS_TEST_RATIO', '本年度开展过压力测试的重要信息系统比例 = 本年度开展过压力测试的重要信息系统数量 ÷ 重要信息系统总数 × 100%，
其中本年度开展过压力测试的重要信息系统，是指其本年度压力测试次数＞0的重要信息系统。'
    UNION ALL SELECT 'SYS_VULN_SCAN_FREQ', '等保三级及以上的重要信息系统漏洞扫描频率，取值判断'
    UNION ALL SELECT 'SYS_DRILL_THIS_YEAR', '本年度开展应急演练比例 = 本年度已开展应急演练的重要信息系统数量 ÷ 重要信息系统总数 × 100%'
    UNION ALL SELECT 'SYS_DRILL_COVERAGE_2Y', '近两年应急演练重要信息系统覆盖率 = 近两年开展应急演练的重要信息系统数量 ÷ 重要信息系统总数 × 100%，
其中近两年开展应急演练的重要信息系统，是指在近24个月内至少进行过一次应急演练的重要信息系统。'
    UNION ALL SELECT 'CI_SYS_OUTSOURCED_RATIO', '外购的关基重要信息系统比例 = 外购的关基重要信息系统数量 ÷ 所有的关基重要信息系统数量 ×100%，
其中外购的关基重要信息系统，是指开发模式=外购的关基重要信息系统 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_EMERGENCY_CHANGE_RATIO', '关基重要信息系统紧急变更占比 = 关基重要信息系统紧急变更总数 ÷ 关基重要信息系统变更总数 ×100% 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_CHANGE_SUCCESS_RATIO', '关基重要信息系统生产环境变更成功率 = 关基重要信息系统生产环境变更成功次数 ÷ 关基重要信息系统变更总数 ×100% 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_DR_RATIO', '筛选所有关基重要信息系统，若所有记录的（系统所在同城灾备机房名称不为空 ∧ 系统所在异地灾备机房名称不为空），结果是；否则，结果否。
其中具备同城和异地灾备的关基重要信息系统，是指系统所在同城灾备机房名称和系统所在异地灾备机房名称均非空的关基重要信息系统 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_BACKUP_FREQ', '单机构展示样本系统中最低的填报频次，多机构按各频次统计系统数量。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_BACKUP_VERIFY_FREQ', '单机构展示样本系统中最低的填报频次，多机构按各频次统计系统数量。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_BIZ_LOG_RETENTION', '单机构展示最短留存时间，全部为永久留存时显示“永久留存”。多机构按各机构有效留存月数合计计算分位数，永久留存不计入月数。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_SYSTEM_LOG_RETENTION', '单机构展示最短留存时间，全部为永久留存时显示“永久留存”。多机构按各机构有效留存月数合计计算分位数，永久留存不计入月数。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_STRESS_TEST_RATIO', '本年度开展过压力测试的关基重要信息系统比例 = 本年度开展过压力测试的关基重要信息系统数量 ÷ 关基重要信息系统总数 × 100%，
其中本年度开展过压力测试的关基重要信息系统，是指其本年度压力测试次数＞0的关基重要信息系统。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_VULN_SCAN_FREQ', '等保三级及以上的关基重要信息系统漏洞扫描频率，取值判断 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_SYS_DRILL_THIS_YEAR', '报送年度内至少开展过一次应急演练的关基重要信息系统数量 ÷ 关基重要信息系统总数 × 100%。 仅统计标记为关基的重要信息系统，无符合条件的系统时不计入统计。'
    UNION ALL SELECT 'CI_PROTECTION_ASSESSED_1Y', '按关基机构填报的保护评估时间，判断近12个月内是否开展过关基保护评估。'
    UNION ALL SELECT 'AI_HIGH_RISK_SCENE_RATIO', '高风险生成式人工智能模型数量 ÷ 生成式人工智能模型总数 × 100%。涉及交易执行或应用场景包含“交易执行”的模型计入分子，每个模型只计一次。'
    UNION ALL SELECT 'AI_SECURITY_ASSESSED_RATIO', '生成式人工智能开展安全评估的比例 = 生成式人工智能已开展安全评估的数量 ÷ 生成式人工智能总数 ×100%'
    UNION ALL SELECT '1090301_BA_IS_TRUE_COUNT_D_1090101_COUNT', '已向监管部门备案的生成式人工智能数量 ÷ 生成式人工智能总数 × 100%。备案情况全部填否时为 0%，未有效填报备案情况或模型总数为零时无结果。'
    UNION ALL SELECT 'MLPS_COVER_ALL_SYSTEMS', '是否覆盖公司所有信息系统，取值判断'
    UNION ALL SELECT 'IMPORTANT_SYS_MLPS_CLASSIFIED', '已填报名称的重要信息系统全部达到等保二级及以上且已填备案证书编号时为“是”，任一系统未满足时为“否”。无具名系统的机构不计入统计。'
    UNION ALL SELECT 'MLPS_L3_TESTED_THIS_YEAR', '在本年度内，等级保护定级级别=三级的信息系统中，
若等级保护测评报告日期=无，结果否；否则，结果是。'
    UNION ALL SELECT 'CRYPTO_ASSESSED_RATIO', '等保三级及以上的系统开展商用密码评估的比例 = 等保三级以上的系统开展商用密码评估的数量 ÷ 等保三级以上的系统数量 × 100%，
其中，等保三级及以上通过商用密码应用安全评估的系统，是指{等保三级及以上的系统∧（是否开展商用密码应用安全评估=是）}的系统'
    UNION ALL SELECT 'ATTACK_DEFENSE_DRILL_COUNT', '本年度（攻防演习活动起止时间在本年度内）参加的攻防演习活动的次数，取值判断'
    UNION ALL SELECT 'DATA_STORAGE_MLPS_LEVEL', '按等保级别统计存储重要及核心数据的系统数量。同一机构内同名同级系统只计一次，同名系统填报不同等级时不计入统计。'
    UNION ALL SELECT 'DATA_EXPORT_ASSESSED', '仅统计涉及数据出境的记录。每条记录均填有有效安全评估时间时为“是”，任一条未填或填“无”时为“否”。没有涉及数据出境的记录时不计入统计。'
    UNION ALL SELECT 'DATA_RISK_ASSESSED', '若存在“是否开展数据安全风险评估=否”的记录，结果否；
若不存在“是否开展数据安全风险评估=否”的记录，结果是。'
    UNION ALL SELECT 'SJK_GC_R', '数据库产品国产化率 = 国产数据库产品数量 ÷ 数据库产品总数 ×100%'
    UNION ALL SELECT 'ZJJ_GC_R', '中间件产品国产化率 = 国产中间件产品数量 ÷ 中间件产品总数 ×100%'
    UNION ALL SELECT 'CPU_GC_R', '中央处理器国产化率 = 国产中央处理器数量 ÷ 中央处理器总数 ×100%'
    UNION ALL SELECT 'FWQ_GC_R', '服务器国产化率 = 国产服务器数量 ÷ 服务器总数 ×100%'
    UNION ALL SELECT 'YPT_GC_R', '云平台国产化率 = 国产云平台数量 ÷ 云平台总数 ×100%'
    UNION ALL SELECT 'SEC_PRODUCT_GC_RATIO', '网络安全产品国产化率 = 国产网络安全产品数量 ÷ 网络安全产品总数 ×100%'
) B ON B.METRIC_CODE = M.METRIC_CODE
SET M.CALC_DESC = B.CALC_DESC, M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_USAGE = 1 AND NOT (M.CALC_DESC <=> B.CALC_DESC);

UPDATE TB_M_TR_METRIC M
JOIN TB_M_TR_DOMAIN D ON D.ID = M.DOMAIN_ID AND D.DOMAIN_CODE = 'SECURITY_ORG'
JOIN (
    SELECT 'OV_IT_STAFF_RATIO' AS METRIC_CODE, '行业IT人员比例=∑各机构IT人员总人数 ÷ ∑各机构公司正式员工总人数 ×100%' AS CALC_DESC
    UNION ALL SELECT 'OV_IT_INVEST_RATIO', '行业信息技术投入占比=∑各机构年度信息技术投入总金额 ÷ ∑各机构年度营业收入 ×100%'
    UNION ALL SELECT 'OV_IT_OUTSOURCE_RATIO', '行业信息科技外包人员比例=∑各机构IT常驻外包人员总数 ÷（∑各机构IT人员总人数＋∑各机构IT常驻外包人员总数）×100%'
    UNION ALL SELECT 'OV_CI_SEC_STAFF_RATIO', '关基机构网络安全人员比例=∑关基机构网络安全人员人数 ÷ ∑关基机构IT人员总人数 ×100%'
    UNION ALL SELECT 'OV_CI_SEC_INVEST_RATIO', '关基机构网络安全投入比例=∑关基机构年度网络安全投入 ÷ ∑关基机构年度信息技术投入总金额 ×100%'
    UNION ALL SELECT 'OV_CI_ASSESSED_ORG_RATIO', '近12个月内开展过关基保护评估的关基机构数量 ÷ 有有效评估样本的关基机构数量 × 100%。无评估日期或日期全部超出统计期的机构不计入分母。'
    UNION ALL SELECT 'OV_SYS_OUTSOURCED_RATIO', '外购的重要信息系统比例=∑各机构开发模式为外购的重要信息系统数量 ÷ ∑各机构重要信息系统总数 ×100%'
    UNION ALL SELECT 'OV_SYS_STRESS_TEST_RATIO', '开展过压力测试的重要信息系统比例=∑各机构本年度压力测试次数＞0的重要信息系统数量 ÷ ∑各机构重要信息系统总数 ×100%'
    UNION ALL SELECT 'OV_SYS_DR_RATIO', '具备同城or异地灾备的重要信息系统比例 = ∑各机构具备同城or异地灾备的重要信息系统数量 ÷ ∑各机构重要信息系统总数 × 100%'
    UNION ALL SELECT '1090108_IS_TRUE_SUM_N', '汇总涉及交易执行或应用场景包含“交易执行”的人工智能大模型数量，每个模型只计一次。'
    UNION ALL SELECT 'OV_AI_FILED_RATIO', '人工智能模型备案覆盖率=∑各机构已向监管部门备案的生成式人工智能数量 ÷ ∑各机构生成式人工智能总数 ×100%'
    UNION ALL SELECT 'OV_AI_DOMESTIC_RATIO', '人工智能模型国产厂商占比=∑各机构国产厂商提供的生成式人工智能数量 ÷ ∑各机构生成式人工智能总数 ×100%'
    UNION ALL SELECT 'AQSJ_SUM', '汇总各机构在跑批年度内发生、截至跑批时未删除的网络安全事件台账记录数。'
    UNION ALL SELECT '2010104_GTE3_SUM', '汇总各机构已填报系统名称且等级保护定级达到三级及以上的系统数量。'
    UNION ALL SELECT 'OV_DRILL_ORG_RATIO', '本年度攻防演练参与机构比例 = 本年度攻防演习活动参与机构数量 / 机构总数'
    UNION ALL SELECT 'OV_CORE_DATA_ORG_COUNT', '涉及重要及核心数据机构数量=∑存在数据分类为重要及核心数据的机构数量'
    UNION ALL SELECT 'OV_DATA_RISK_ASSESSED_ORG_COUNT', '统计已开展数据安全风险评估的机构数量，每家机构只计一次。'
    UNION ALL SELECT 'OV_DATA_EXPORT_ASSESSED_ORG_COUNT', '统计涉及数据出境且在同一条记录中填有有效安全评估时间的机构数量，每家机构只计一次。'
    UNION ALL SELECT '1060109_DISCOUNT_P', '按信息技术服务商统一社会信用代码跨机构去重统计开发商数量，缺少有效信用代码的记录不计入。'
    UNION ALL SELECT 'OV_DB_GC_RATIO', '数据库产品国产化率=国产数据库产品数量（按产品名称及版本去重）÷ 数据库产品总数 ×100%'
    UNION ALL SELECT 'OV_MW_GC_RATIO', '中间件产品国产化率=国产中间件产品数量（按产品名称及版本去重）÷ 中间件产品总数 ×100%'
    UNION ALL SELECT 'OV_CPU_GC_RATIO', '中央处理器国产化率=国产中央处理器数量（按产品名称及版本去重）÷ 中央处理器总数 ×100%'
    UNION ALL SELECT 'OV_SERVER_GC_RATIO', '服务器国产化率=国产服务器数量（按厂商去重）÷ 服务器总数 ×100%'
    UNION ALL SELECT 'OV_CLOUD_GC_RATIO', '云平台国产化率=国产厂商提供的云平台数量（按云平台名称去重）÷ 云平台总数 ×100%'
) B ON B.METRIC_CODE = M.METRIC_CODE
SET M.CALC_DESC = B.CALC_DESC, M.MODIFIED_USER_NO = 'SYSTEM',
    M.GMT_MODIFIED = CURRENT_TIMESTAMP, M.REVISION = M.REVISION + 1
WHERE M.METRIC_USAGE = 2 AND NOT (M.CALC_DESC <=> B.CALC_DESC);
