/*
 * <p>文件名称: KocaJobKey.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** KOCA 任务调度的任务主键，对应 koca-admin-jobschedule 的 JobInfoKey。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KocaJobKey {
    /** 任务名称。 */
    private String jobName;
    /** 任务分组。 */
    private String jobGroup;
    /** 租户，空值时 KOCA 按其默认租户处理。 */
    private String tenantId;
}
