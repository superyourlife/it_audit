package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

/** 单一底层年报指标支持的标准统计操作。 */
enum SecurityOrgAnnualStatOperation {
    /** 按去重后的有效明细计数。 */
    COUNT,

    /** 汇总所有合法数值。 */
    SUM,

    /** 按日期阈值过滤后计数。 */
    COUNT_DATES,
    /** 按所属实例（PARENT_ID，例如重要信息系统）计数：同一取值出现在多个实例算多个。 */
    COUNT_PARENTS
}
