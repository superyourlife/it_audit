/*
 * <p>文件名称: TechRiskScheduleFireVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * KOCA 任务调度到点回调入参，即注册任务时写入的 executeData。
 *
 * <p>回调不带登录态，租户与任务主键都以本参数为准，并在服务端与任务记录核对。</p>
 */
@Data @ApiModel("KOCA定时任务回调入参")
public class TechRiskScheduleFireVo {
    @ApiModelProperty("定时任务主键") private String scheduleId;
    @ApiModelProperty("租户主键，可为空") private String tenantId;
    @ApiModelProperty("回调签名，配置了回调密钥时必填") private String sign;
}
