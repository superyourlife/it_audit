/*
 * <p>文件名称: KocaJobResult.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** KOCA 任务调度接口的通用返回，只关心返回码和消息。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class KocaJobResult {
    /** KOCA 约定的成功返回码。 */
    public static final String SUCCESSFUL = "0";
    /** 返回码。 */
    private String code;
    /** 返回消息。 */
    private String msg;

    /** 是否成功。 @return 返回码为 0 时成功 */
    public boolean isSuccess() {
        return SUCCESSFUL.equals(code);
    }
}
